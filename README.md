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
- **Frontend** : Angular 20
- **Base de données** : PostgreSQL 15
- **Administration BDD** : pgAdmin 4
- **Déploiement** : Docker & Docker Compose

---

## 🚀 Installation & Démarrage

### Lancement

Pour démarrer l'ensemble de la stack (Backend, Frontend, Base de données, pgAdmin), exécutez simplement :

docker-compose up --build -d

````

### Développement Local

Si vous souhaitez lancer l'application sans utiliser Docker pour le Backend et le Frontend (recommandé pour le développement) :

1. **Lancer uniquement la Base de Données :**
   ```bash
   docker-compose up -d db pgadmin
````

2. **Lancer le Backend :**

   ```bash
   cd backend
   ```

   **Sur macOS / Linux :**

   ```bash
   ./run.sh
   ```

   **Sur Windows :**
   Double-cliquez sur `run.bat` ou lancez :

   ```cmd
   run.bat
   ```

   > **Note importante** : Ces scripts sont fournis pour s'assurer que vous utilisez **Java 21**. Si vous utilisez `mvnw` directement avec une autre version de Java (ex: Java 24), vous aurez des erreurs de compilation (Lombok).

   _Les fichiers exportés (groups_ids.txt, etc.) apparaîtront dans `backend/src/main/resources`._

3. **Lancer le Frontend :**
   ```bash
   cd frontend
   npm install
   npm start
   ```

---

## 🌐 Accès aux Services

| Service             | URL                                            | Description                      |
| ------------------- | ---------------------------------------------- | -------------------------------- |
| **Application Web** | [http://localhost:80](http://localhost:80)     | Interface utilisateur (Frontend) |
| **Backend API**     | [http://localhost:8080](http://localhost:8080) | API REST Spring Boot             |
| **pgAdmin**         | [http://localhost:5050](http://localhost:5050) | Interface d'administration BDD   |

---

## 🗄️ Accès Base de Données (pgAdmin)

Pour visualiser et gérer la base de données via pgAdmin :

1. Accédez à [http://localhost:5050](http://localhost:5050).
2. Connectez-vous avec les identifiants par défaut :
   - **Email** : `admin@admin.com`
   - **Mot de passe** : `admin`
3. Ajoutez un nouveau serveur (**Add New Server**) :
   - **Onglet General** :
     - `Name` : `Mon Projet`
   - **Onglet Connection** :
     - `Host name/address` : `db`
     - `Username` : `admin`
     - `Password` : `admin`
4. Cliquez sur **Save**.

---
