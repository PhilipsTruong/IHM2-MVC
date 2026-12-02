/* =========================================================
   Réseau UGA (T3) : recherche multicritères sans rechargement complet.
   Le serveur renvoie le fragment HTML des résultats (même template que la page).
   ========================================================= */
'use strict';

document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('form-recherche');
    const zone = document.getElementById('zone-resultats');
    if (!form || !zone) {
        return;
    }

    /** Construit la chaîne de paramètres en ignorant les critères vides. */
    function parametres() {
        const params = new URLSearchParams();
        new FormData(form).forEach((valeur, cle) => {
            if (String(valeur).trim() !== '') {
                params.append(cle, String(valeur).trim());
            }
        });
        return params.toString();
    }

    async function rechercher() {
        const qs = parametres();
        zone.classList.add('chargement');
        try {
            const reponse = await fetch('/reseau/resultats' + (qs ? '?' + qs : ''));
            if (reponse.status === 401 || reponse.redirected) {
                window.location.href = '/login';
                return;
            }
            if (!reponse.ok) {
                throw new Error();
            }
            zone.innerHTML = await reponse.text();
            // L'URL reflète la recherche : on peut la partager ou revenir en arrière
            history.replaceState(null, '', '/reseau' + (qs ? '?' + qs : ''));
        } catch (e) {
            UGA.toast('La recherche n’a pas pu aboutir. Vérifiez votre connexion puis réessayez.', 'erreur');
        } finally {
            zone.classList.remove('chargement');
        }
    }

    function reinitialiser() {
        form.querySelectorAll('input[type="search"], input[type="text"]').forEach(c => { c.value = ''; });
        form.querySelectorAll('select').forEach(s => { s.value = ''; });
        document.getElementById('f-statut-tous').checked = true;
        rechercher();
    }

    // Bouton "Rechercher" ou touche Entrée
    form.addEventListener('submit', e => {
        e.preventDefault();
        rechercher();
    });

    // "Réinitialiser les filtres" (panneau ou encart "aucun résultat")
    document.addEventListener('click', e => {
        const lien = e.target.closest('.js-reinitialiser');
        if (lien) {
            e.preventDefault();
            reinitialiser();
        }
    });
});
