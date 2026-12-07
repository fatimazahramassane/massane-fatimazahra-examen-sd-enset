import json
from pathlib import Path
import time
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen
from uuid import uuid4

GATEWAY = "http://127.0.0.1:8080"
RESULTS = []


def http(url, method="GET", body=None, headers=None):
    data = json.dumps(body).encode() if body is not None else None
    request = Request(url, data, headers or {"Content-Type": "application/json"}, method=method)
    try:
        response = urlopen(request, timeout=12)
    except HTTPError as error:
        response = error
    with response:
        text = response.read().decode()
        if text and "application/json" in response.headers.get("Content-Type", ""):
            text = json.loads(text)
        return response.status, response.headers, text


def check(label, expected, response):
    status, _, body = response
    assert status == expected, (label, expected, status, body)
    RESULTS.append({"test": label, "résultat": f"HTTP {status}"})
    print(f"{label}: HTTP {status}", flush=True)
    return body


def eventually(request, predicate, label, timeout=30):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        try:
            result = request()
            if predicate(result):
                return result
        except (OSError, URLError):
            pass
        time.sleep(0.4)
    raise AssertionError(f"Délai dépassé pour {label}")


def call_tool(port, tool, identifier, expected):
    url = f"http://127.0.0.1:{port}/mcp"
    headers = {"Accept": "application/json, text/event-stream", "Content-Type": "application/json"}

    def send(message, status=200):
        actual, response_headers, data = http(url, "POST", {"jsonrpc": "2.0", **message}, headers)
        assert actual == status, (message["method"], actual, data)
        if isinstance(data, str) and data:
            payload = next(line[5:].strip() for line in data.splitlines() if line.startswith("data:"))
            data = json.loads(payload)
        return response_headers, data

    meta, init = send({"id": 1, "method": "initialize", "params": {
        "protocolVersion": "2025-03-26", "capabilities": {},
        "clientInfo": {"name": "exam-integration", "version": "1"}}})
    headers["Mcp-Session-Id"] = meta["Mcp-Session-Id"]
    headers["MCP-Protocol-Version"] = init["result"]["protocolVersion"]
    send({"method": "notifications/initialized"}, 202)
    _, listing = send({"id": 2, "method": "tools/list"})
    tools = {definition["name"] for definition in listing["result"]["tools"]}
    assert tools == {tool, "list_beneficiaries" if tool == "find_beneficiary" else "list_transfers"}, tools
    _, answer = send({"id": 3, "method": "tools/call", "params": {
        "name": tool, "arguments": {"id": identifier}}})
    assert expected in answer["result"]["content"][0]["text"], answer
    RESULTS.append({"test": f"MCP {tool}", "résultat": "Outil découvert, projection consultée"})
    print(f"MCP {tool}: projection consultée", flush=True)


def main():
    config = check("Config Server", 200, http("http://127.0.0.1:8888/transfer-service/default"))
    assert any("bank.beneficiary-url" in source["source"] for source in config["propertySources"])
    status, _, registry = http("http://127.0.0.1:8761/eureka/apps", headers={"Accept": "application/json"})
    assert status == 200 and registry
    for path in ("beneficiaries", "transfers"):
        eventually(lambda: http(f"{GATEWAY}/api/{path}"), lambda r: r[0] == 200,
                   f"Découverte Eureka et Gateway {path}", 90)
    RESULTS.append({"test": "Eureka et routage Gateway", "résultat": "Les deux routes métier répondent"})
    health = check("Axon Server", 200, http("http://127.0.0.1:8024/actuator/health"))
    assert health["status"] == "UP"

    beneficiaries = GATEWAY + "/api/beneficiaries"
    transfers = GATEWAY + "/api/transfers"
    person = {"nom": "Bennani", "prenom": "Salma", "rib": "123456789012345678901234", "type": "PHYSIQUE"}
    check("RIB invalide", 400, http(beneficiaries, "POST", dict(person, rib="123")))
    identifier = check("Création du bénéficiaire", 201, http(beneficiaries, "POST", person))["id"]
    person_url = beneficiaries + "/" + identifier
    eventually(lambda: http(person_url), lambda r: r[0] == 200, "projection bénéficiaire")
    check("Modification du bénéficiaire", 204, http(person_url, "PUT", dict(person, nom="Bennani Démo")))
    eventually(lambda: http(person_url), lambda r: r[0] == 200 and r[2]["nom"] == "Bennani Démo", "modification projetée")
    temporary = check("Création avant suppression", 201, http(beneficiaries, "POST", dict(person, nom="Temporaire")))["id"]
    temporary_url = beneficiaries + "/" + temporary
    eventually(lambda: http(temporary_url), lambda r: r[0] == 200, "bénéficiaire à supprimer")
    check("Suppression du bénéficiaire", 204, http(temporary_url, "DELETE"))
    check("Bénéficiaire supprimé", 404, eventually(lambda: http(temporary_url), lambda r: r[0] == 404, "suppression projetée"))

    payment = {"beneficiaryId": identifier, "ribSource": "987654321098765432109876",
               "montant": "350.50", "description": "Facture de démonstration", "type": "NORMAL"}
    check("Montant à 100 DH refusé", 400, http(transfers, "POST", dict(payment, montant="100")))
    check("Bénéficiaire inconnu refusé", 400, http(transfers, "POST", dict(payment, beneficiaryId=str(uuid4()))))
    first_id = None
    for target, resulting, changes in [
        ("EXECUTED", "EXECUTED", {}),
        ("CANCELED", "CANCELED", {"description": "Annulation", "type": "INSTANTANE"}),
        ("REJECTED", "REJECTED", {"description": "Rejet manuel"}),
        ("EXECUTED", "REJECTED", {"montant": "10000.01", "description": "Solde insuffisant"}),
    ]:
        transfer_id = check(f"Création du virement ({changes.get('description', 'exécution')})",
                            201, http(transfers, "POST", dict(payment, **changes)))["id"]
        first_id = first_id or transfer_id
        url = transfers + "/" + transfer_id
        eventually(lambda: http(url), lambda r: r[0] == 200 and r[2]["statut"] == "PENDING", "statut initial")
        check(f"PENDING → {resulting}", 204, http(url + "/status", "PATCH", {"statut": target}))
        eventually(lambda: http(url), lambda r: r[0] == 200 and r[2]["statut"] == resulting, "statut final")
        check("Statut final irréversible", 409, http(url + "/status", "PATCH", {"statut": "PENDING"}))

    call_tool(8081, "find_beneficiary", identifier, identifier)
    call_tool(8082, "find_transfer", first_id, first_id)
    Path("target/integration-fixture.json").write_text(
        json.dumps({"beneficiaryId": identifier, "transferId": first_id}), encoding="utf-8")
    output = Path("target/integration-results.json")
    output.write_text(json.dumps(RESULTS, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"{len(RESULTS)} contrôles consignés dans {output}", flush=True)


if __name__ == "__main__":
    main()
