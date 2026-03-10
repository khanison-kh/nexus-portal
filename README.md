# 📅 Gestion de l'Emploi du Temps

Bienvenue sur le dépôt du module **Emploi du temps** de la SAÉ 2025-2026. Ce projet est une application web complète permettant la gestion et la consultation centralisée des emplois du temps universitaires.

---

## 👥 Participants

- **EL HABACHI Ilyas**
- **TROTOBAS Quentin**
- **BENCHERIF Yacine**
- **KHEEREESANTIKUL Khanison**

---

## 🛠️ Stack Technique

- **Backend** : Spring Boot 3.4 (Java 21)
- **Frontend** : Angular 21
- **Base de données** : PostgreSQL 15
- **Administration BDD** : pgAdmin 4
- **Déploiement** : Docker & Docker Compose

---

## 🚀 Installation & Démarrage

### Installation

Cloner le projet :

- avec SSH : `git clone git@forge.univ-lyon1.fr:but3-sae/but3-sae-edt.git`
- avec HHTPS : `git clone https://forge.univ-lyon1.fr/but3-sae/but3-sae-edt.git`

### Lancement

Pour démarrer l'ensemble du projet (Backend, Frontend, Base de données, pgAdmin), exécuter :

`docker compose up --build -d`

### Développement Local

Pour démarrer l'application sans utiliser Docker pour le Backend et le Frontend (recommandé pour le développement) :

1. Lancer uniquement la **Base de Données** :
   `docker compose up -d db pgadmin`

2. Lancer le **Backend** :

   ```bash
   cd backend
   ./run.sh
   ```

   > **Note importante** : Le script `./run.sh` permet de forcer l'utilisation de Java 21 et éviter les incompatibilités avec Lombok.
   > Les fichiers exportés (groups_ids.txt, etc.) apparaîtront dans `backend/src/main/resources`.

3. Lancer le **Frontend** :
   ```bash
   cd frontend
   npm install
   npm run start
   ```

## 🌐 Accès aux Services

| Service             | URL                                            | Description                      |
| ------------------- | ---------------------------------------------- | -------------------------------- |
| **Application Web** | [http://localhost:80](http://localhost:80)     | Interface utilisateur (Frontend) |
| **Backend API**     | [http://localhost:8080](http://localhost:8080) | API REST Spring Boot             |
| **pgAdmin**         | [http://localhost:5050](http://localhost:5050) | Interface d'administration BDD   |

---

## 🗄️ Accès Base de Données (pgAdmin)

Pour visualiser et gérer la base de données via pgAdmin :

1. Accéder à [http://localhost:5050](http://localhost:5050).
2. Connectez-vous avec les identifiants par défaut :
   - **Email** : `admin@admin.com`
   - **Mot de passe** : `admin`
3. Ajouter un nouveau serveur :
   - Dans la section **Object Explorer** : clic droit sur **Servers > Register > Server...**
   - Onglet **General** :
     - `Name` : donner un nom, par exemple : `edt`
   - Onglet **Connection** :
     - `Host name/address` : `db`
     - `Username` : `admin`
     - `Password` : `admin`
4. Cliquer sur **Save**.
5. Pour visualiser les tables :
   - Dans la section **Object Explorer** : déplier **Servers > edt > Databases > edt > Schemas > public > Tables**
   - Visualiser les données : clic droit sur une table puis **View/Edit data > All Rows**

---
