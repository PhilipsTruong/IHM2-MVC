/* =========================================================
   Fil d'actualité : J'aime, commentaires, publication et suppression
   sans rechargement de la page (Fetch API).
   Utilisé sur /feed et sur /profil/{id}.
   ========================================================= */
'use strict';

document.addEventListener('DOMContentLoaded', () => {
    const liste = document.getElementById('liste-publications');
    if (!liste) {
        return;
    }

    /* ---------- T2.2 : J'aime (bascule instantanée) ---------- */
    async function basculerLike(bouton) {
        const carte = bouton.closest('.carte-post');
        bouton.disabled = true;
        try {
            const r = await UGA.api(`/api/publications/${bouton.dataset.id}/like`, { method: 'POST' });
            bouton.classList.toggle('actif', r.aime);
            bouton.setAttribute('aria-pressed', r.aime);
            bouton.querySelector('i').className = 'bi ' + (r.aime ? 'bi-heart-fill' : 'bi-heart');
            carte.querySelector('.js-nb-likes').textContent = r.nbLikes;
        } catch (e) {
            UGA.toast(e.message, 'erreur');
        } finally {
            bouton.disabled = false;
        }
    }

    /* ---------- T2.3 : Commentaires en temps réel ---------- */
    function commentaireHtml(c) {
        return `
            <li class="commentaire">
                <a href="/profil/${c.auteurId}" tabindex="-1" aria-hidden="true">${UGA.avatarHtml(c.auteurAvatarUrl, c.auteurInitiales, c.auteurAncien, 'sm')}</a>
                <div class="bulle-commentaire">
                    <div class="d-flex justify-content-between gap-2">
                        <a class="lien-nom small" href="/profil/${c.auteurId}">${UGA.echapper(c.auteurNom)}</a>
                        <span class="small text-muted">${UGA.echapper(c.date)}</span>
                    </div>
                    <div class="small">${UGA.echapper(c.contenu)}</div>
                </div>
            </li>`;
    }

    async function envoyerCommentaire(form) {
        const champ = form.querySelector('input[name="contenu"]');
        const contenu = champ.value.trim();
        if (!contenu) {
            champ.classList.add('is-invalid');
            champ.placeholder = 'Écrivez quelques mots avant de publier votre commentaire';
            champ.focus();
            return;
        }
        champ.classList.remove('is-invalid');
        const bouton = form.querySelector('button');
        bouton.disabled = true;
        try {
            const c = await UGA.api(`/api/publications/${form.dataset.id}/commentaires`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ contenu })
            });
            const carte = form.closest('.carte-post');
            carte.querySelector('.js-liste-commentaires').insertAdjacentHTML('beforeend', commentaireHtml(c));
            carte.querySelector('.js-nb-commentaires').textContent = c.nbCommentaires;
            champ.value = '';
            champ.focus();
        } catch (e) {
            UGA.toast(e.message, 'erreur');
        } finally {
            bouton.disabled = false;
        }
    }

    /* ---------- T5.2 : Suppression avec modale de confirmation ---------- */
    const modaleEl = document.getElementById('modale-suppression');
    const modale = modaleEl ? new bootstrap.Modal(modaleEl) : null;
    let idASupprimer = null;

    function demanderSuppression(bouton) {
        idASupprimer = bouton.dataset.id;
        modale.show();
    }

    // Par sécurité, le focus initial va sur "Annuler" (l'action non destructive)
    if (modaleEl) {
        modaleEl.addEventListener('shown.bs.modal', () => modaleEl.querySelector('[data-bs-dismiss="modal"].btn').focus());
        document.getElementById('btn-confirmer-suppression').addEventListener('click', async () => {
            if (!idASupprimer) {
                return;
            }
            try {
                await UGA.api(`/api/publications/${idASupprimer}`, { method: 'DELETE' });
                modale.hide();
                const carte = document.getElementById('post-' + idASupprimer);
                if (carte) {
                    carte.classList.add('disparition');
                    setTimeout(() => carte.remove(), 300);
                }
                UGA.toast('La publication a été supprimée.');
            } catch (e) {
                modale.hide();
                UGA.toast(e.message, 'erreur');
            } finally {
                idASupprimer = null;
            }
        });
    }

    /* ---------- Délégation d'événements sur la liste ---------- */
    liste.addEventListener('click', e => {
        const like = e.target.closest('.js-like');
        if (like) {
            basculerLike(like);
            return;
        }
        const commenter = e.target.closest('.js-commenter');
        if (commenter) {
            commenter.closest('.carte-post').querySelector('.js-form-commentaire input').focus();
            return;
        }
        const supprimer = e.target.closest('.js-supprimer');
        if (supprimer && modale) {
            demanderSuppression(supprimer);
        }
    });

    liste.addEventListener('submit', e => {
        const form = e.target.closest('.js-form-commentaire');
        if (form) {
            e.preventDefault(); // la touche Entrée envoie le commentaire
            envoyerCommentaire(form);
        }
    });

    /* ---------- T5.1 : Créer un post ---------- */
    const formPub = document.getElementById('form-publication');
    if (!formPub) {
        return; // page profil : pas de zone de création
    }
    const champTexte = document.getElementById('pub-contenu');
    const champTag = document.getElementById('pub-tag');
    const champImage = document.getElementById('pub-image');
    const zoneErreur = document.getElementById('pub-erreur');
    const apercu = document.getElementById('pub-apercu');
    const boutonPublier = document.getElementById('pub-bouton');

    function afficherErreur(message) {
        zoneErreur.innerHTML = `<i class="bi bi-exclamation-triangle-fill me-1" aria-hidden="true"></i>${UGA.echapper(message)}`;
        zoneErreur.classList.remove('d-none');
    }

    function masquerErreur() {
        zoneErreur.classList.add('d-none');
        champTexte.classList.remove('is-invalid');
        champTag.classList.remove('is-invalid');
    }

    function retirerImage() {
        champImage.value = '';
        apercu.classList.add('d-none');
        const img = apercu.querySelector('img');
        if (img.src.startsWith('blob:')) {
            URL.revokeObjectURL(img.src);
        }
        img.removeAttribute('src');
    }

    // Vérification immédiate de l'image dès sa sélection
    champImage.addEventListener('change', () => {
        masquerErreur();
        const fichier = champImage.files[0];
        if (!fichier) {
            retirerImage();
            return;
        }
        const erreur = UGA.validerImage(fichier);
        if (erreur) {
            retirerImage();
            afficherErreur(erreur);
            return;
        }
        apercu.querySelector('img').src = URL.createObjectURL(fichier);
        apercu.classList.remove('d-none');
    });
    document.getElementById('pub-retirer-image').addEventListener('click', retirerImage);

    formPub.addEventListener('submit', async e => {
        e.preventDefault();
        masquerErreur();

        if (!champTexte.value.trim()) {
            champTexte.classList.add('is-invalid');
            champTexte.focus();
            afficherErreur('Rédigez le texte de votre publication avant de publier.');
            return;
        }
        if (!champTag.value) {
            champTag.classList.add('is-invalid');
            champTag.focus();
            afficherErreur('Choisissez un tag (#Stage, #Événement…) pour aider les autres membres à trouver votre publication.');
            return;
        }
        const fichier = champImage.files[0];
        if (fichier) {
            const erreur = UGA.validerImage(fichier);
            if (erreur) {
                afficherErreur(erreur);
                return;
            }
        }

        const donnees = new FormData();
        donnees.append('contenu', champTexte.value);
        donnees.append('tag', champTag.value);
        if (fichier) {
            donnees.append('image', fichier);
        }

        boutonPublier.disabled = true;
        boutonPublier.innerHTML = '<span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>Publication…';
        try {
            const r = await UGA.api('/api/publications', { method: 'POST', body: donnees });
            // On récupère la carte générée par le même template Thymeleaf que le reste du fil
            const html = await fetch(`/feed/publications/${r.id}/carte`).then(rep => rep.text());
            const vide = liste.querySelector('.js-etat-vide');
            if (vide) {
                vide.remove();
            }
            liste.insertAdjacentHTML('afterbegin', html);
            const nouvelle = liste.firstElementChild;
            nouvelle.classList.add('nouveau');
            setTimeout(() => nouvelle.classList.remove('nouveau'), 2500);

            formPub.reset();
            retirerImage();
            champTexte.dispatchEvent(new Event('input')); // remet le compteur à 0
            UGA.toast('Votre publication est en ligne !');
        } catch (err) {
            afficherErreur(err.message);
        } finally {
            boutonPublier.disabled = false;
            boutonPublier.innerHTML = '<i class="bi bi-send" aria-hidden="true"></i> Publier';
        }
    });
});
