/* =========================================================
   Messagerie privée (T4) : envoi instantané + rafraîchissement automatique.
   ========================================================= */
'use strict';

document.addEventListener('DOMContentLoaded', () => {
    const zone = document.getElementById('zone-messages');
    const form = document.getElementById('form-message');
    if (!zone || !form) {
        return;
    }
    const champ = document.getElementById('message-contenu');
    const interlocuteurId = Number(zone.dataset.interlocuteur);
    let dernierId = Number(zone.dataset.dernierId || 0);
    const affiches = new Set([...zone.querySelectorAll('.message')].map(m => Number(m.dataset.id)));

    const defilerEnBas = () => { zone.scrollTop = zone.scrollHeight; };

    /** Ajoute un message dans le fil (sans doublon). */
    function ajouterMessage(m) {
        if (affiches.has(m.id)) {
            return;
        }
        affiches.add(m.id);
        dernierId = Math.max(dernierId, m.id);

        const vide = zone.querySelector('.js-conversation-vide');
        if (vide) {
            vide.remove();
        }
        zone.insertAdjacentHTML('beforeend', `
            <div class="message ${m.deMoi ? 'message-moi' : 'message-autre'}" data-id="${m.id}">
                <div class="bulle-message">${UGA.echapper(m.contenu)}</div>
                <small class="heure-message">${UGA.echapper(m.heure)}</small>
            </div>`);
        defilerEnBas();

        // Aperçu dans la colonne des conversations
        const apercu = document.querySelector(`.conversation[data-interlocuteur="${interlocuteurId}"] .js-apercu`);
        if (apercu) {
            apercu.textContent = m.contenu.length > 60 ? m.contenu.substring(0, 60) + '…' : m.contenu;
        }
    }

    async function envoyer() {
        const contenu = champ.value.trim();
        if (!contenu) {
            champ.focus();
            return;
        }
        const bouton = form.querySelector('button');
        bouton.disabled = true;
        try {
            const m = await UGA.api('/api/messages', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ recepteurId: interlocuteurId, contenu })
            });
            ajouterMessage(m);
            champ.value = '';
            ajusterHauteur();
            UGA.rafraichirCompteurs(); // les messages reçus sont maintenant lus
        } catch (e) {
            UGA.toast(e.message, 'erreur');
        } finally {
            bouton.disabled = false;
            champ.focus();
        }
    }

    /** Vérifie toutes les 4 secondes si l'interlocuteur a répondu. */
    async function verifierNouveauxMessages() {
        try {
            const nouveaux = await UGA.api(`/api/messages/${interlocuteurId}?apresId=${dernierId}`);
            if (nouveaux.length > 0) {
                nouveaux.forEach(ajouterMessage);
                UGA.rafraichirCompteurs();
            }
        } catch (e) {
            /* silencieux */
        }
    }

    /** La zone de saisie grandit avec le texte (jusqu'à une limite). */
    function ajusterHauteur() {
        champ.style.height = 'auto';
        champ.style.height = Math.min(champ.scrollHeight, 140) + 'px';
    }

    form.addEventListener('submit', e => {
        e.preventDefault();
        envoyer();
    });

    // Entrée = envoyer ; Maj + Entrée = retour à la ligne
    champ.addEventListener('keydown', e => {
        if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
            e.preventDefault();
            envoyer();
        }
    });
    champ.addEventListener('input', ajusterHauteur);

    defilerEnBas();
    champ.focus();
    setInterval(verifierNouveauxMessages, 4000);
});
