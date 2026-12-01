/* =========================================================
   UGA Network - Fonctions JavaScript communes à toutes les pages
   (JavaScript "Vanilla" + Fetch API, sans bibliothèque)
   ========================================================= */
'use strict';

const UGA = {

    TAILLE_MAX_IMAGE: 5 * 1024 * 1024, // 5 Mo
    TYPES_IMAGE: ['image/jpeg', 'image/png', 'image/webp'],

    /**
     * Appel JSON vers le serveur. Renvoie les données, ou lève une Error
     * contenant le message (non culpabilisant) fourni par le serveur.
     */
    async api(url, options = {}) {
        const entetes = Object.assign({ 'Accept': 'application/json' }, options.headers || {});
        const reponse = await fetch(url, Object.assign({}, options, { headers: entetes }));

        if (reponse.status === 401) {
            window.location.href = '/login';
            throw new Error('Votre session a expiré. Reconnectez-vous pour continuer.');
        }
        let donnees = null;
        const type = reponse.headers.get('Content-Type') || '';
        if (type.includes('application/json')) {
            donnees = await reponse.json();
        }
        if (!reponse.ok) {
            throw new Error((donnees && donnees.erreur) || 'Une erreur est survenue. Réessayez dans un instant.');
        }
        return donnees;
    },

    /** Échappe le texte saisi par les utilisateurs avant de l'insérer dans du HTML (protection XSS). */
    echapper(texte) {
        const div = document.createElement('div');
        div.textContent = texte == null ? '' : String(texte);
        return div.innerHTML;
    },

    /** Même rendu que le fragment Thymeleaf "avatar". */
    avatarHtml(url, initiales, estAncien, taille) {
        if (url) {
            return `<img src="${UGA.echapper(url)}" class="avatar avatar-${taille}" alt="">`;
        }
        const couleur = estAncien ? 'avatar-ancien' : 'avatar-etudiant';
        return `<span class="avatar avatar-initiales avatar-${taille} ${couleur}" aria-hidden="true">${UGA.echapper(initiales)}</span>`;
    },

    /** Petit message éphémère en haut à droite (non intrusif, disparaît seul). */
    toast(message, type = 'succes') {
        const zone = document.getElementById('zone-toasts');
        if (!zone || !window.bootstrap) {
            return;
        }
        const erreur = type === 'erreur';
        const el = document.createElement('div');
        el.className = 'toast align-items-center border-0 text-white ' + (erreur ? 'bg-danger' : 'bg-success');
        el.setAttribute('role', erreur ? 'alert' : 'status');
        el.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">
                    <i class="bi ${erreur ? 'bi-exclamation-circle-fill' : 'bi-check-circle-fill'} me-2" aria-hidden="true"></i>${UGA.echapper(message)}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Fermer"></button>
            </div>`;
        zone.appendChild(el);
        const toast = new bootstrap.Toast(el, { delay: 4000 });
        el.addEventListener('hidden.bs.toast', () => el.remove());
        toast.show();
    },

    /**
     * Vérifie une image AVANT l'upload (validation préventive).
     * Renvoie null si l'image est valide, sinon un message expliquant comment corriger.
     */
    validerImage(fichier) {
        if (!UGA.TYPES_IMAGE.includes(fichier.type)) {
            return `Format de fichier non supporté (« ${fichier.name} »). Choisissez une image JPG, PNG ou WEBP.`;
        }
        if (fichier.size > UGA.TAILLE_MAX_IMAGE) {
            const mo = (fichier.size / (1024 * 1024)).toFixed(1).replace('.', ',');
            return `Image trop volumineuse (${mo} Mo). La taille maximale est de 5 Mo : compressez-la ou choisissez-en une autre.`;
        }
        return null;
    },

    /** Met à jour une pastille rouge (masquée si le nombre vaut 0). */
    majPastille(id, nombre) {
        const pastille = document.getElementById(id);
        if (!pastille) {
            return;
        }
        pastille.textContent = nombre;
        pastille.classList.toggle('d-none', !nombre);
    },

    async rafraichirCompteurs() {
        if (!document.getElementById('badge-messages')) {
            return; // visiteur non connecté
        }
        try {
            const c = await UGA.api('/api/notifications/compteurs');
            UGA.majPastille('badge-messages', c.messagesNonLus);
            UGA.majPastille('badge-notifications', c.notificationsNonLues);
        } catch (e) {
            /* silencieux : on réessaiera au prochain intervalle */
        }
    }
};

/* ---------------- Notifications (cloche de la barre de navigation) ---------------- */
function initialiserNotifications() {
    const bouton = document.getElementById('btn-notifications');
    const liste = document.getElementById('liste-notifications');
    if (!bouton || !liste) {
        return;
    }
    bouton.addEventListener('show.bs.dropdown', async () => {
        try {
            const notifications = await UGA.api('/api/notifications');
            if (notifications.length === 0) {
                liste.innerHTML = '<div class="px-3 py-2 text-muted small">Aucune notification pour le moment.</div>';
            } else {
                liste.innerHTML = notifications.map(n => `
                    <a class="dropdown-item notification-item ${n.lue ? '' : 'non-lue'}" href="${UGA.echapper(n.lien || '#')}">
                        <div>${UGA.echapper(n.texte)}</div>
                        <small class="text-muted">${UGA.echapper(n.date)}</small>
                    </a>`).join('');
            }
            // Ouvrir le menu = notifications lues
            await UGA.api('/api/notifications/lues', { method: 'POST' });
            UGA.majPastille('badge-notifications', 0);
        } catch (e) {
            liste.innerHTML = `<div class="px-3 py-2 text-danger small">${UGA.echapper(e.message)}</div>`;
        }
    });
}

/* ---------------- Afficher / masquer un mot de passe ---------------- */
function initialiserAffichageMotDePasse() {
    document.querySelectorAll('[data-afficher-mdp]').forEach(bouton => {
        bouton.addEventListener('click', () => {
            const champ = document.getElementById(bouton.dataset.afficherMdp);
            const visible = champ.type === 'text';
            champ.type = visible ? 'password' : 'text';
            bouton.querySelector('i').className = visible ? 'bi bi-eye' : 'bi bi-eye-slash';
            bouton.setAttribute('aria-label', visible ? 'Afficher le mot de passe' : 'Masquer le mot de passe');
        });
    });
}

/* ---------------- Compteurs de caractères (data-compteur="idDuCompteur") ---------------- */
function initialiserCompteursCaracteres() {
    document.querySelectorAll('[data-compteur]').forEach(champ => {
        const compteur = document.getElementById(champ.dataset.compteur);
        const maj = () => { if (compteur) compteur.textContent = champ.value.length; };
        champ.addEventListener('input', maj);
        maj();
    });
}

document.addEventListener('DOMContentLoaded', () => {
    // Toast envoyé par le serveur après une redirection (ex : "Enregistrement fait avec succès")
    document.querySelectorAll('[data-toast-initial]').forEach(el => UGA.toast(el.dataset.message));

    initialiserNotifications();
    initialiserAffichageMotDePasse();
    initialiserCompteursCaracteres();

    // Les pastilles se mettent à jour toutes les 15 secondes (nouveau message reçu...)
    setInterval(UGA.rafraichirCompteurs, 15000);
});
