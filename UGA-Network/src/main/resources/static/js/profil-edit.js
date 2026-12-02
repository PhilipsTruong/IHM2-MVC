/* =========================================================
   Édition du profil (T1.2) : compétences sous forme d'étiquettes
   et vérification de la photo avant l'envoi.
   ========================================================= */
'use strict';

document.addEventListener('DOMContentLoaded', () => {

    /* ---------- Compétences ---------- */
    const champCache = document.getElementById('competences');
    const liste = document.getElementById('liste-competences');
    const saisie = document.getElementById('nouvelle-competence');
    const boutonAjouter = document.getElementById('btn-ajouter-competence');

    let competences = (champCache.value || '')
        .split(',').map(c => c.trim()).filter(c => c.length > 0);

    function afficher() {
        liste.innerHTML = competences.map((c, i) => `
            <span class="badge badge-competence puce-competence">
                ${UGA.echapper(c)}
                <button type="button" data-index="${i}" aria-label="Retirer la compétence ${UGA.echapper(c)}">
                    <i class="bi bi-x-lg" aria-hidden="true"></i>
                </button>
            </span>`).join('');
        if (competences.length === 0) {
            liste.innerHTML = '<span class="small text-muted fst-italic">Aucune compétence pour le moment.</span>';
        }
        champCache.value = competences.join(', ');
    }

    function ajouter() {
        const valeur = saisie.value.trim().replace(/,/g, ' ');
        if (!valeur) {
            saisie.focus();
            return;
        }
        const existe = competences.some(c => c.toLowerCase() === valeur.toLowerCase());
        if (existe) {
            UGA.toast(`« ${valeur} » fait déjà partie de vos compétences.`, 'erreur');
        } else {
            competences.push(valeur);
            afficher();
        }
        saisie.value = '';
        saisie.focus();
    }

    boutonAjouter.addEventListener('click', ajouter);
    // Entrée ajoute la compétence au lieu d'envoyer tout le formulaire
    saisie.addEventListener('keydown', e => {
        if (e.key === 'Enter') {
            e.preventDefault();
            ajouter();
        }
    });
    liste.addEventListener('click', e => {
        const bouton = e.target.closest('button[data-index]');
        if (bouton) {
            competences.splice(Number(bouton.dataset.index), 1);
            afficher();
        }
    });
    afficher();

    // Une compétence tapée mais pas encore ajoutée est prise en compte à l'enregistrement
    document.getElementById('form-profil').addEventListener('submit', () => {
        if (saisie.value.trim()) {
            ajouter();
        }
    });

    /* ---------- Photo de profil ---------- */
    const champAvatar = document.getElementById('avatar');
    const apercu = document.getElementById('avatar-apercu');
    const actuel = document.getElementById('avatar-actuel');
    const erreur = document.getElementById('erreur-avatar');

    champAvatar.addEventListener('change', () => {
        erreur.textContent = '';
        const fichier = champAvatar.files[0];
        if (!fichier) {
            return;
        }
        const message = UGA.validerImage(fichier);
        if (message) {
            champAvatar.value = ''; // envoi bloqué
            erreur.textContent = message;
            apercu.classList.add('d-none');
            actuel.classList.remove('d-none');
            return;
        }
        apercu.src = URL.createObjectURL(fichier);
        apercu.classList.remove('d-none');
        actuel.classList.add('d-none');
    });
});
