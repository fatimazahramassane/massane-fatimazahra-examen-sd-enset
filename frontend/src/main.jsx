import { StrictMode, useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

const endpoints = { beneficiaries: '/api/beneficiaries', transfers: '/api/transfers' };
const blankBeneficiary = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
const blankTransfer = { beneficiaryId: '', ribSource: '', montant: '', description: '', type: 'NORMAL' };
const statusLabels = { PENDING: 'En attente', EXECUTED: 'Exécuté', REJECTED: 'Rejeté', CANCELED: 'Annulé' };
const currency = new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' });

async function request(path, method = 'GET', body) {
  const response = await fetch(path, {
    method,
    ...(body && { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) }),
  });
  const result = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(result?.message || (response.status === 503
      ? 'Le service est indisponible.' : 'La demande a échoué.'));
  }
  return result;
}

async function waitForProjection(path, expected) {
  for (let attempt = 0; attempt < 12; attempt++) {
    const list = await request(path);
    if (expected(list)) return list;
    await new Promise((resolve) => setTimeout(resolve, 250));
  }
  throw new Error('Commande reçue. Actualisez pour voir la projection.');
}

function Field({ label, children, ...props }) {
  return <label>{label}{children ?? <input required {...props} />}</label>;
}

function BeneficiaryForm({ value, setValue, submit, busy, cancel }) {
  const field = (name) => ({
    name, value: value[name], onChange: (event) => setValue({ ...value, [name]: event.target.value }),
  });
  return (
    <form onSubmit={submit} className="card editor">
      <h2>{value.id ? 'Modifier le bénéficiaire' : 'Nouveau bénéficiaire'}</h2>
      <Field label="Prénom" maxLength={100} {...field('prenom')} />
      <Field label="Nom" maxLength={100} {...field('nom')} />
      <Field label="RIB" inputMode="numeric" pattern="[0-9]{24}" maxLength={24} placeholder="24 chiffres" {...field('rib')} />
      <Field label="Type">
        <select {...field('type')}><option value="PHYSIQUE">Physique</option><option value="MORALE">Morale</option></select>
      </Field>
      <button disabled={busy}>{value.id ? 'Enregistrer' : 'Ajouter le bénéficiaire'}</button>
      {value.id && <button type="button" className="secondary" onClick={cancel}>Annuler</button>}
    </form>
  );
}

function TransferForm({ value, setValue, submit, busy, beneficiaries }) {
  const field = (name) => ({
    name, value: value[name], onChange: (event) => setValue({ ...value, [name]: event.target.value }),
  });
  return (
    <form onSubmit={submit} className="card editor">
      <h2>Nouveau virement</h2>
      <Field label="Bénéficiaire">
        <select required {...field('beneficiaryId')}>
          <option value="">Sélectionner</option>
          {beneficiaries.map((item) => <option key={item.id} value={item.id}>{item.prenom} {item.nom}</option>)}
        </select>
      </Field>
      <Field label="RIB source" inputMode="numeric" pattern="[0-9]{24}" maxLength={24} placeholder="24 chiffres" {...field('ribSource')} />
      <Field label="Montant (DH)" type="number" min="100.01" step="0.01" {...field('montant')} />
      <Field label="Description" maxLength={500} {...field('description')} />
      <Field label="Type">
        <select {...field('type')}><option value="NORMAL">Normal</option><option value="INSTANTANE">Instantané</option></select>
      </Field>
      <button disabled={busy || beneficiaries.length === 0}>Créer le virement</button>
    </form>
  );
}

function Chat() {
  const [message, setMessage] = useState('');
  const [answer, setAnswer] = useState('');
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);

  async function ask(event) {
    event.preventDefault();
    if (pending || !message.trim()) return;
    setPending(true);
    setAnswer('');
    setError('');
    try {
      const result = await request('/api/chat', 'POST', { message: message.trim() });
      setAnswer(result.answer);
    } catch {
      setError('Le chatbot est indisponible.');
    } finally {
      setPending(false);
    }
  }

  return (
    <section className="card chat">
      <form onSubmit={ask}>
        <Field label="Votre question sur les bénéficiaires ou les virements">
          <textarea value={message} maxLength={1000} required rows={4}
            onChange={(event) => setMessage(event.target.value)} />
        </Field>
        <button disabled={pending || !message.trim()}>Envoyer</button>
      </form>
      <div className="answer" role="status">{pending ? 'Réponse en cours…' : answer}</div>
      {error && <p className="error" role="alert">{error}</p>}
    </section>
  );
}

function App() {
  const [page, setPage] = useState('beneficiaries');
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [beneficiary, setBeneficiary] = useState(blankBeneficiary);
  const [transfer, setTransfer] = useState(blankTransfer);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');

  async function refresh() {
    const [people, payments] = await Promise.all([request(endpoints.beneficiaries), request(endpoints.transfers)]);
    setBeneficiaries(people);
    setTransfers(payments);
  }

  useEffect(() => {
    refresh().catch((failure) => setError(failure.message));
  }, []);

  async function run(action, success) {
    setBusy(true);
    setNotice('');
    setError('');
    try {
      await action();
      setNotice(success);
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  function saveBeneficiary(event) {
    event.preventDefault();
    const { id, ...details } = beneficiary;
    const path = endpoints.beneficiaries;
    run(async () => {
      const result = await request(id ? path + '/' + id : path, id ? 'PUT' : 'POST', details);
      setBeneficiaries(await waitForProjection(path, (list) => list.some((item) =>
        item.id === (id || result.id) && item.nom === details.nom.trim() &&
        item.prenom === details.prenom.trim() && item.rib === details.rib && item.type === details.type)));
      setBeneficiary(blankBeneficiary);
    }, id ? 'Bénéficiaire modifié.' : 'Bénéficiaire ajouté.');
  }

  function deleteBeneficiary(id) {
    if (!window.confirm('Supprimer ce bénéficiaire ?')) return;
    const path = endpoints.beneficiaries;
    run(async () => {
      await request(path + '/' + id, 'DELETE');
      setBeneficiaries(await waitForProjection(path, (list) => list.every((item) => item.id !== id)));
      if (beneficiary.id === id) setBeneficiary(blankBeneficiary);
    }, 'Bénéficiaire supprimé.');
  }

  function saveTransfer(event) {
    event.preventDefault();
    const path = endpoints.transfers;
    run(async () => {
      const result = await request(path, 'POST', transfer);
      setTransfers(await waitForProjection(path, (list) => list.some((item) => item.id === result.id)));
      setTransfer(blankTransfer);
    }, 'Virement créé.');
  }

  function changeStatus(id, statut) {
    if (!statut) return;
    const path = endpoints.transfers;
    run(async () => {
      await request(path + '/' + id + '/status', 'PATCH', { statut });
      setTransfers(await waitForProjection(path, (list) => list.some((item) => item.id === id && item.statut !== 'PENDING')));
    }, 'Statut mis à jour.');
  }

  const pages = { beneficiaries: 'Bénéficiaires', transfers: 'Virements', chat: 'Assistant' };
  return (
    <>
      <header>
        <div className="brand">Gestion bancaire</div>
        <nav aria-label="Navigation principale">
          {Object.entries(pages).map(([key, label]) => (
            <button key={key} className={page === key ? 'active' : ''} aria-current={page === key ? 'page' : undefined}
              onClick={() => { setPage(key); setNotice(''); setError(''); }}>{label}</button>
          ))}
        </nav>
      </header>
      <main>
        <div className="heading">
          <h1>{pages[page]}</h1>
          {page !== 'chat' && <button className="secondary" disabled={busy} onClick={() => run(refresh, 'Listes actualisées.')}>Actualiser</button>}
        </div>
        {notice && <p className="notice" role="status">{notice}</p>}
        {error && <p className="error" role="alert">{error}</p>}
        {page === 'beneficiaries' && (
          <div className="workspace">
            <BeneficiaryForm value={beneficiary} setValue={setBeneficiary} submit={saveBeneficiary}
              busy={busy} cancel={() => setBeneficiary(blankBeneficiary)} />
            <section className="card listing">
              <h2>Bénéficiaires enregistrés <span className="count">{beneficiaries.length}</span></h2>
              {beneficiaries.length === 0 ? <p>Aucun bénéficiaire enregistré.</p> : (
                <table>
                  <thead><tr><th>Nom</th><th>RIB</th><th>Type</th><th>Actions</th></tr></thead>
                  <tbody>{beneficiaries.map((item) => (
                    <tr key={item.id}><td>{item.prenom} {item.nom}</td><td className="number">{item.rib}</td>
                      <td>{item.type === 'PHYSIQUE' ? 'Physique' : 'Morale'}</td>
                      <td className="actions"><button className="text" disabled={busy} onClick={() => setBeneficiary(item)}>Modifier</button>
                        <button className="text danger" disabled={busy} onClick={() => deleteBeneficiary(item.id)}>Supprimer</button></td></tr>
                  ))}</tbody>
                </table>
              )}
            </section>
          </div>
        )}
        {page === 'transfers' && (
          <div className="workspace">
            <TransferForm value={transfer} setValue={setTransfer} submit={saveTransfer} busy={busy} beneficiaries={beneficiaries} />
            <section className="card listing">
              <h2>Historique des virements <span className="count">{transfers.length}</span></h2>
              {transfers.length === 0 ? <p>Aucun virement enregistré.</p> : (
                <table>
                  <thead><tr><th>Virement</th><th>Montant</th><th>Statut</th><th>Action</th></tr></thead>
                  <tbody>{transfers.map((item) => {
                    const recipient = beneficiaries.find((person) => person.id === item.beneficiaryId);
                    return <tr key={item.id}>
                      <td><strong>{item.description}</strong><small>{recipient ? recipient.prenom + ' ' + recipient.nom : item.beneficiaryId}</small>
                        <small>{new Date(item.date).toLocaleString('fr-MA')} · {item.type === 'NORMAL' ? 'Normal' : 'Instantané'}</small>
                        <details><summary>RIB source</summary><small className="number">{item.ribSource}</small></details></td>
                      <td className="number">{currency.format(item.montant)}</td>
                      <td><span className={'badge ' + item.statut.toLowerCase()}>{statusLabels[item.statut]}</span></td>
                      <td>{item.statut === 'PENDING' && (
                        <select aria-label={'Action pour ' + item.description} value="" disabled={busy}
                          onChange={(event) => changeStatus(item.id, event.target.value)}>
                          <option value="">Choisir</option><option value="EXECUTED">Exécuter</option>
                          <option value="REJECTED">Rejeter</option><option value="CANCELED">Annuler</option>
                        </select>
                      )}</td>
                    </tr>;
                  })}</tbody>
                </table>
              )}
            </section>
          </div>
        )}
        {page === 'chat' && <Chat />}
      </main>
    </>
  );
}

createRoot(document.getElementById('root')).render(<StrictMode><App /></StrictMode>);
