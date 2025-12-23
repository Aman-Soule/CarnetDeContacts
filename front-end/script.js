// Configuration
const API_BASE_URL = 'http://localhost:8080'; // Spark Java utilise le port 4567
let currentUser = null;

// Fonction de connexion
async function login() {
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    if (!email || !password) {
        alert('Veuillez remplir tous les champs');
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/api/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                email: email,
                mot_de_passe: password
            })
        });

        const data = await response.json();

        if (data.success) {
            currentUser = data.data; // data.user devient data.data avec notre structure Response
            updateAuthUI();
            alert(`Bienvenue ${currentUser.nom} !`);
            loadContacts();
        } else {
            alert(data.message || 'Identifiants incorrects');
        }
    } catch (error) {
        console.error('Erreur de connexion:', error);
        alert('Erreur de connexion au serveur. Vérifie que le serveur est démarré.');
    }
}

// Charger les contacts de l'utilisateur
async function loadContacts() {
    if (!currentUser) return;

    try {
        const response = await fetch(`${API_BASE_URL}/api/contacts/user/${currentUser.id}`);
        const data = await response.json();

        if (data.success) {
            displayContacts(data.data);
        } else {
            console.error('Erreur:', data.message);
            document.getElementById('contacts-container').innerHTML =
                '<p style="color: red;">Erreur de chargement des contacts</p>';
        }
    } catch (error) {
        console.error('Erreur de chargement:', error);
        document.getElementById('contacts-container').innerHTML =
            '<p style="color: red;">Impossible de charger les contacts</p>';
    }
}

// Afficher les contacts
function displayContacts(contacts) {
    const container = document.getElementById('contacts-container');
    container.innerHTML = '';

    if (!contacts || contacts.length === 0) {
        container.innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #666;">Aucun contact trouvé</p>';
        return;
    }

    contacts.forEach(contact => {
        const contactCard = document.createElement('div');
        contactCard.className = 'contact-card';
        contactCard.innerHTML = `
            <h3>${contact.nom}</h3>
            <p><i class="fas fa-envelope"></i> ${contact.email}</p>
            <p><i class="fas fa-phone"></i> ${contact.telephone || 'Non renseigné'}</p>
            <p><i class="fas fa-map-marker-alt"></i> ${contact.adresse || 'Non renseignée'}</p>
            <div class="contact-actions">
                <button class="edit-btn" onclick="editContact(${contact.id}, '${contact.nom}', '${contact.email}', '${contact.telephone}', '${contact.adresse}')">
                    <i class="fas fa-edit"></i> Modifier
                </button>
                <button class="delete-btn" onclick="deleteContact(${contact.id})">
                    <i class="fas fa-trash"></i> Supprimer
                </button>
            </div>
        `;
        container.appendChild(contactCard);
    });
}

// Fonction de déconnexion
function logout() {
    currentUser = null;
    updateAuthUI();
    document.getElementById('contacts-container').innerHTML = '';
    alert('Déconnexion réussie');
}

// Mettre à jour l'interface
function updateAuthUI() {
    const loginForm = document.getElementById('login-form');
    const userInfo = document.getElementById('user-info');
    const welcomeMsg = document.getElementById('welcome-message');
    const contactForm = document.querySelector('.contact-form');

    if (currentUser) {
        loginForm.style.display = 'none';
        userInfo.style.display = 'block';
        welcomeMsg.textContent = `Bonjour, ${currentUser.nom}`;
        if (contactForm) contactForm.style.display = 'block';
    } else {
        loginForm.style.display = 'block';
        userInfo.style.display = 'none';
        if (contactForm) contactForm.style.display = 'none';
    }
}

// Au chargement de la page
document.addEventListener('DOMContentLoaded', function() {
    updateAuthUI();
});

// ===== FONCTIONS CRUD POUR LES CONTACTS =====

async function saveContact() {
    if (!currentUser) {
        alert('Veuillez vous connecter');
        return;
    }

    const contactId = document.getElementById('contact-id').value;
    const contact = {
        nom: document.getElementById('nom').value,
        email: document.getElementById('email-contact').value,
        telephone: document.getElementById('telephone').value,
        adresse: document.getElementById('adresse').value,
        utilisateur_id: currentUser.id
    };

    if (!contact.nom || !contact.email) {
        alert('Le nom et l\'email sont obligatoires');
        return;
    }

    try {
        const url = contactId
            ? `${API_BASE_URL}/api/contacts/${contactId}`
            : `${API_BASE_URL}/api/contacts`;

        const method = contactId ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(contact)
        });

        const data = await response.json();

        if (data.success) {
            resetForm();
            loadContacts();
            alert(contactId ? 'Contact modifié !' : 'Contact ajouté !');
        } else {
            alert('Erreur: ' + data.message);
        }
    } catch (error) {
        console.error('Erreur:', error);
        alert('Erreur de connexion au serveur');
    }
}

function editContact(id, nom, email, telephone, adresse) {
    document.getElementById('contact-id').value = id;
    document.getElementById('nom').value = nom;
    document.getElementById('email-contact').value = email;
    document.getElementById('telephone').value = telephone || '';
    document.getElementById('adresse').value = adresse || '';

    document.getElementById('form-title').textContent = 'Modifier le contact';
    document.getElementById('save-btn').textContent = 'Modifier';
    document.getElementById('cancel-btn').style.display = 'inline-block';

    // Scroll vers le formulaire
    document.querySelector('.contact-form').scrollIntoView({ behavior: 'smooth' });
}

async function deleteContact(id) {
    if (!confirm('Voulez-vous vraiment supprimer ce contact ?')) return;

    try {
        const response = await fetch(`${API_BASE_URL}/api/contacts/${id}`, {
            method: 'DELETE'
        });

        const data = await response.json();

        if (data.success) {
            loadContacts();
            alert('Contact supprimé !');
        } else {
            alert('Erreur: ' + data.message);
        }
    } catch (error) {
        console.error('Erreur:', error);
    }
}

function resetForm() {
    document.getElementById('contact-id').value = '';
    document.getElementById('nom').value = '';
    document.getElementById('email-contact').value = '';
    document.getElementById('telephone').value = '';
    document.getElementById('adresse').value = '';

    document.getElementById('form-title').textContent = 'Ajouter un contact';
    document.getElementById('save-btn').textContent = 'Ajouter';
    document.getElementById('cancel-btn').style.display = 'none';
}

function cancelEdit() {
    resetForm();
}