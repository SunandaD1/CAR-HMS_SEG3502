# CAR-HMS – Club de randonnée du Cairn

Application de gestion des randonnées, des inscriptions et des membres. Livrable 3, SEG3502.

## Prérequis et démarrage

Installer Git et Docker Desktop (Docker Compose v2). Démarrer Docker Desktop, puis :

```sh
git clone -b livrable3 https://github.com/SunandaD1/CAR-HMS_SEG3502.git
cd CAR-HMS_SEG3502
docker compose up --build -d
docker compose ps
docker compose logs --tail=80 backend
```

- Application : http://localhost:8090
- Mailpit (courriels de test) : http://localhost:8025
- Backend Spring Boot : port interne 8080
- PostgreSQL : port interne 5432, volume persistant `postgres_data`.

## Comptes de démonstration

| Rôle | Courriel | Mot de passe |
|---|---|---|
| Administrateur | admin@example.com | DevAdmin123! |
| Organisateur | organizer@example.com | Demo1234! |
| Randonneur | hiker@example.com | Demo1234! |

Les comptes sont initialisés dans les profils dev/docker uniquement. Ces identifiants ne sont pas destinés à la production. Codes d’invitation à usage unique : `DEV-INVITE-001` à `DEV-INVITE-005` (selon disponibilité).

## Compilation et tests

Avec Java 17 et Node.js 22 :

```sh
./gradlew test
./gradlew bootJar
cd frontend
npm ci
npm run build
```

Sous Windows, remplacer `./gradlew` par `.\gradlew.bat`. Docker Compose construit également le backend et le frontend.

## Démonstration

- Visiteur : consulter les randonnées et les filtres.
- Randonneur : créer un compte avec un code disponible, se connecter, modifier son profil, gérer ses inscriptions.
- Organisateur : créer et annuler une randonnée.
- Administrateur : gérer les membres et certifications, déclencher les rappels, consulter le rapport d’utilisation des sentiers.
- Créer une randonnée prévue le lendemain, inscrire un randonneur, déclencher les rappels depuis le compte administrateur et consulter Mailpit. Un deuxième déclenchement ne devrait pas renvoyer un rappel déjà enregistré.
- La fermeture des inscriptions est vérifiée périodiquement par le scheduler (60 secondes). Pour la tester, créer une randonnée avec une date limite proche et attendre son expiration.
- Les rappels sont planifiés à 9 h, heure de Toronto, et peuvent aussi être déclenchés manuellement.

## Simulation d’une panne météo

PowerShell :

```powershell
$env:APP_WEATHER_ENABLED = "false"
docker compose up -d --force-recreate backend
```

Créer une autre randonnée pour le lendemain avec un participant confirmé, puis déclencher les rappels. Le courriel doit être envoyé même sans prévision météo. Utiliser une nouvelle randonnée pour éviter la déduplication.

Rétablir le service :

```powershell
Remove-Item Env:APP_WEATHER_ENABLED
docker compose up -d --force-recreate backend
```

## Arrêt et limites

`docker compose down` arrête les services en conservant les données. Ne pas utiliser `down -v` sauf pour une réinitialisation volontaire.

Les données de sentiers TEST et DEMO sont fictives ; elles ne constituent pas une réplication officielle des données NCC. Le verrouillage des comptes est conservé en mémoire et réinitialisé au redémarrage. La déduplication des rappels est conçue pour une instance backend ; une panne entre l’envoi SMTP et la sauvegarde peut entraîner un doublon. Les identifiants et la configuration Docker par défaut sont réservés à la démonstration locale.

Rapport : [docs/livrable-3.md](docs/livrable-3.md).

## Données des sentiers de la CCN

Le fichier `src/main/resources/ncc-trails.csv` contient 330 segments officiels de la CCN et quatre entrées fictives de démonstration.

Les données sont importées automatiquement dans PostgreSQL au démarrage du backend. Le fichier source `Paths_and_Trails.csv` est conservé pour assurer la traçabilité.

Les secteurs servent de zones de départ approximatives. Seuls les segments admissibles à la randonnée toute l'année et disposant des informations nécessaires ont été retenus.

Source : https://ncc-hub-ncc-ccn.hub.arcgis.com/datasets/c0b7abc0c9a74a0285807ea257ae4e00_1/about

## Données des sentiers de la CCN

Le fichier `src/main/resources/ncc-trails.csv` contient 330 segments officiels de la CCN et quatre entrées fictives de démonstration.

Les données sont importées automatiquement dans PostgreSQL au démarrage du backend. Le fichier source `Paths_and_Trails.csv` est conservé pour assurer la traçabilité.

Les secteurs servent de zones de départ approximatives. Seuls les segments admissibles à la randonnée toute l'année et disposant des informations nécessaires ont été retenus.

Source : https://ncc-hub-ncc-ccn.hub.arcgis.com/datasets/c0b7abc0c9a74a0285807ea257ae4e00_1/about
