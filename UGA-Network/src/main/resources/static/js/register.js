/* =========================================================
   Inscription adaptative (T1.1) : les champs affichés dépendent du statut choisi.
   ========================================================= */
'use strict';

document.addEventListener('DOMContentLoaded', () => {
    const radios = document.querySelectorAll('input[name="statut"]');
    const blocEtudiant = document.getElementById('champs-etudiant');
    const blocAncien = document.getElementById('champs-ancien');
    const aide = document.getElementById('aide-statut');
    const labelAnnee = document.getElementById('label-annee');
    const aideAnnee = document.getElementById('aide-annee');

    /** Affiche ou masque un bloc ; les champs masqués sont désactivés (donc non envoyés). */
    function basculer(bloc, visible) {
        bloc.classList.toggle('d-none', !visible);
        bloc.querySelectorAll('input, select').forEach(champ => { champ.disabled = !visible; });
    }

    function mettreAJour() {
        const choisi = document.querySelector('input[name="statut"]:checked');
        const statut = choisi ? choisi.value : null;

        basculer(blocEtudiant, statut === 'ETUDIANT');
        basculer(blocAncien, statut === 'ANCIEN_DIPLOME');
        aide.classList.toggle('d-none', statut !== null);

        // Le libellé de l'année s'adapte au statut (Guidage)
        if (statut === 'ANCIEN_DIPLOME') {
            labelAnnee.textContent = 'Année d’obtention du diplôme';
            aideAnnee.textContent = 'Année où vous avez été diplômé(e) de l’UGA.';
        } else if (statut === 'ETUDIANT') {
            labelAnnee.textContent = 'Année de promotion';
            aideAnnee.textContent = 'Année de fin d’études prévue (ex : 2026 pour un M2 en 2025-2026).';
        } else {
            labelAnnee.textContent = 'Année de promotion';
            aideAnnee.textContent = 'Année de fin d’études (prévue ou obtenue).';
        }
    }

    radios.forEach(r => r.addEventListener('change', mettreAJour));

    mettreAJour(); // état initial (utile quand le formulaire est réaffiché avec des erreurs)
});
