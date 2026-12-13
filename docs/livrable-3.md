# CAR-HMS - Livrable 3

## 1. Page de couverture

**Projet :** Cairn Hiking Event Management System (CAR-HMS)

**Livrable 3 :** Infrastructure et système complet

**Équipe :** Groupe 3

**Cours :** SEG3502 – Architecture logicielle

**Professeur :** Kalonji Kalala

**Université :** Université d'Ottawa

**Date de remise :** 13 décembre 2026



### Membres de l'équipe

| Nom | Numéro étudiant | Nom d'utilisateur GitHub |
|---|---|---|
| Sunanda Datta | 300371606 | SunandaD1 |
| Mariella Azar | 300388875 | MariellaAzar |

---

## 2. Résumé

Ce document présente l'infrastructure et l'intégration du système CAR-HMS, développé pour faciliter la gestion des randonnées, des inscriptions et des membres du club du Cairn. Destiné aux évaluateurs et aux développeurs du projet, il décrit les hypothèses, les décisions architecturales, les mécanismes de satisfaction des attributs de qualité, la conception de l'expérience utilisateur et la démonstration du système.

---

## 3. Description de l'équipe et des rôles

| Membre | Contributions |
|---|---|
| Sunanda Datta | Implémentation des CU01 à CU06, développement des interfaces utilisateur associées, persistance des randonnées, des sentiers et des inscriptions, développement des adaptateurs Web, intégration de l'authentification, planification de la fermeture automatique des randonnées, tests, rédaction du rapport et préparation du script de démonstration. |
| Mariella Azar | Implémentation des CU07 à CU12, développement des interfaces Angular associées, authentification et autorisation, gestion des profils et des certifications, persistance des randonneurs, intégration des services météorologiques et de courriel, planification et déduplication des rappels, génération des rapports, verrouillage temporaire des comptes, configuration Docker Compose avec PostgreSQL et Mailpit, tests fonctionnels, rédaction du README et préparation de la vidéo de démonstration. |

---
## 4. Hypothèses et modifications

### 4.1 Hypothèses de conception

Les hypothèses et décisions suivantes ont été retenues lors de la mise en œuvre de l'infrastructure du système CAR-HMS :

- Une base de données H2 en mémoire est utilisée dans l'environnement de développement afin de faciliter les tests locaux. Le déploiement Docker utilise PostgreSQL avec un volume persistant pour conserver les données.
- La vérification automatique des dates limites d'inscription est effectuée avec un délai de 60 secondes entre les traitements.
- Les rappels de randonnée sont planifiés quotidiennement à 9 h par défaut, selon le fuseau horaire America/Toronto. Un administrateur peut également déclencher leur envoi manuellement afin de faciliter la démonstration.
- Mailpit est utilisé pour tester l'envoi et la réception des courriels dans l'environnement local.
- Les comptes de démonstration et les codes d'invitation préconfigurés sont réservés aux environnements de développement et de démonstration.
- Les données des sentiers sont importées dans PostgreSQL au démarrage de l'application. Le fichier ncc-trails.csv contient 330 segments issus du jeu de données officiel Paths and Trails de la CCN, ainsi que quatre entrées fictives TEST et DEMO. Seuls les segments autorisant la randonnée pédestre toute l'année, avec un nom, un secteur renseigné et une difficulté reconnue, ont été retenus. Le secteur représente une zone de départ approximative et non un point de rencontre précis. Les niveaux de difficulté sont adaptés aux catégories du domaine. La couverture des sentiers saisonniers et les fermetures temporaires demeurent des limites de cette version.

### 4.2 Modifications apportées aux couches domaine et application

À la suite du livrable 2, certaines modifications ont été apportées aux couches domaine et application afin de permettre leur intégration avec l'infrastructure, de répondre aux besoins de l'interface utilisateur et de satisfaire les nouvelles exigences du livrable 3.

| Modification | Couche | Justification |
|---|---|---|
| Ajout de `ListTrails` et de `TrailDto` | Application | Permettre la consultation et la sélection des sentiers sur lesquels la randonnée est autorisée. |
| Ajout de `ListMyRegistrations` | Application | Permettre au randonneur de consulter ses inscriptions confirmées ou en liste d'attente. |
| Extension de `RegistrationRepository` avec la méthode `findByHikerId` | Domaine | Permettre la récupération des inscriptions associées à un randonneur. |
| Ajout de `GetHikerProfile` et de `HikerProfileDto` | Application | Permettre la consultation du profil d'un randonneur ainsi que la récupération de la liste des membres pour l'administration. |
| Ajout de `CredentialService` | Application | Définir une interface pour la création des identifiants de connexion sans dépendre directement de l'infrastructure de sécurité. |
| Ajout de `GenerateTrailUsageReport`, de `GenerateTrailUsageReportRequest` et de `TrailUsageReportDto` | Application | Répondre à l'exigence de production d'un rapport présentant les statistiques d'utilisation d'un sentier pendant une période donnée. |
| Ajout de `ReminderHistory` et modification de `SendHikeReminderImpl` | Application | Vérifier et enregistrer les rappels déjà envoyés afin de limiter les envois en double. |

Les interfaces introduites permettent de conserver la séparation entre les couches métier et les mécanismes techniques de l'infrastructure. Les principales entités et règles métier du domaine définies dans le livrable 2 ont été conservées.

---

## 5. Justification architecturale

### 5.1 Attributs de qualité

L'architecture du système CAR-HMS vise à satisfaire les trois attributs de qualité définis dans la section 2.2 du document des exigences initiales (CAR-Req-01).

#### 5.1.1 Authentification et autorisation

L'authentification et l'autorisation sont assurées par Spring Security. L'utilisateur se connecte à l'aide de son adresse courriel et de son mot de passe. Une session HTTP permet de maintenir son identité pendant l'utilisation du système.

La classe `SecurityConfiguration` définit les règles d'accès aux points d'entrée de l'API REST :

- La consultation des randonnées, la connexion et la création d'un compte sont accessibles sans authentification préalable.
- Les fonctionnalités administratives sont réservées au rôle ADMIN.
- Les fonctionnalités de gestion des randonnées sont protégées selon le rôle ORGANIZER.
- L'accès au profil du randonneur exige le rôle HIKER.

Les requêtes non authentifiées ou non autorisées sont rejetées avec les codes HTTP 401 ou 403, selon le cas.

Lors de la déconnexion, la session HTTP est invalidée et le cookie JSESSIONID est supprimé. Un mécanisme de limitation des tentatives de connexion contribue également à protéger les comptes.

Ces mécanismes permettent de contrôler l'accès aux fonctionnalités du système au niveau du backend, indépendamment de l'interface utilisateur.

#### 5.1.2 Confidentialité des informations des randonneurs

Les mots de passe sont hachés à l'aide de BCrypt avant leur enregistrement. La classe `CredentialServiceImpl` utilise un `PasswordEncoder` afin d'éviter le stockage des mots de passe en clair.

L'accès aux informations personnelles est contrôlé par les mécanismes d'authentification et d'autorisation. Une protection CSRF est également configurée afin de limiter les requêtes non autorisées effectuées au nom d'un utilisateur authentifié.

Dans le déploiement Docker, PostgreSQL utilise des identifiants de connexion et communique avec le backend à travers le réseau interne de Docker. Le port de la base de données n'est pas directement exposé à l'extérieur.

Le chiffrement des données personnelles au repos et l'utilisation de HTTPS ne sont toutefois pas configurés explicitement dans cette version locale de démonstration.

#### 5.1.3 Résilience face à l'indisponibilité des services externes

Le service météorologique est intégré à l'aide de l'API Open-Meteo. Son implémentation est isolée dans la couche infrastructure par l'intermédiaire de l'interface `WeatherService`.

La classe `WeatherServiceImpl` définit des délais d'attente de trois secondes pour la connexion et la lecture des réponses. Lorsqu'une erreur survient ou que les prévisions ne sont pas disponibles, le service retourne une valeur nulle.

Le cas d'utilisation `SendHikeReminderImpl` transmet les prévisions disponibles au service de communication. En l'absence de prévisions, le rappel peut être envoyé sans avertissement météorologique.

La variable de configuration `APP_WEATHER_ENABLED` permet de simuler l'indisponibilité du service météorologique. Ce scénario est présenté dans la vidéo de démonstration.

Cette séparation permet de maintenir la fonctionnalité principale d'envoi des rappels malgré l'indisponibilité du service météorologique.

### 5.2 Concurrence et déploiement

#### 5.2.1 Style architectural

CAR-HMS repose sur une architecture client-serveur. Le frontend est une application Web monopage (SPA) développée avec Angular et TypeScript. Il communique avec le backend, développé en Kotlin avec Spring Boot, par l'intermédiaire d'une API REST.

Le backend respecte les principes de l'architecture propre (Clean Architecture) en séparant les responsabilités suivantes :

| Couche | Responsabilité |
|---|---|
| Domaine | Entités, règles métier et interfaces des dépôts. |
| Application | Réalisation des cas d'utilisation, DTO et interfaces des services. |
| Infrastructure | Persistance JPA, sécurité, contrôleurs REST, tâches planifiées et intégration des services externes. |
| Présentation | Composants Angular, formulaires, navigation et communication avec l'API REST. |

L'injection de dépendances permet de relier les cas d'utilisation aux implémentations concrètes de l'infrastructure sans introduire de dépendances directes du domaine envers les technologies utilisées.

Cette organisation facilite la maintenance, les tests et le remplacement des mécanismes techniques.

#### 5.2.2 Gestion de la concurrence

Le backend Spring Boot peut traiter les requêtes HTTP provenant de plusieurs utilisateurs. Les tâches planifiées permettent également d'exécuter certaines opérations sans intervention humaine, notamment la fermeture des inscriptions et l'envoi des rappels.

Les mécanismes suivants contribuent à la gestion de la concurrence :

- Des transactions sont utilisées pour certaines opérations de création et de mise à jour des comptes.
- Un verrouillage pessimiste est utilisé lors de la récupération des codes d'invitation afin de limiter leur utilisation simultanée.
- La méthode d'envoi des rappels dans `SendHikeReminderImpl` est synchronisée à l'aide de l'annotation `@Synchronized`.
- Un historique des rappels permet de vérifier si un rappel a déjà été envoyé avant de procéder à un nouvel envoi.

Lors d'une inscription à une randonnée, le système vérifie le nombre de places occupées afin de déterminer si l'inscription doit être confirmée ou placée sur la liste d'attente.

Toutefois, aucun mécanisme explicite de verrouillage de cette opération n'a été identifié dans cette version. Deux inscriptions simultanées pour la dernière place disponible constituent donc un risque de concurrence à traiter dans une version ultérieure.

#### 5.2.3 Déploiement

Le déploiement du système est réalisé avec Docker Compose. Il comprend quatre conteneurs :

| Conteneur | Responsabilité |
|---|---|
| frontend | Hébergement de l'application Angular et redirection des requêtes API par Nginx. |
| backend | Exécution de Spring Boot, des cas d'utilisation et des tâches planifiées. |
| postgres | Stockage persistant des données du système. |
| mailpit | Réception et consultation des courriels dans l'environnement de démonstration. |

L'application est accessible à l'adresse http://localhost:8090. Nginx transmet les requêtes API au backend sur le port 8080.

Le backend communique avec PostgreSQL par JDBC sur le port 5432 et avec Mailpit par SMTP sur le port 1025. L'interface de consultation des courriels est accessible sur le port 8025.

Les données PostgreSQL sont conservées dans le volume Docker `postgres_data`. Le backend communique également avec l'API externe Open-Meteo par HTTPS.

Le diagramme suivant présente les conteneurs et leurs communications.

```mermaid
flowchart TD
    U["Navigateur Web"]

    subgraph Docker["Docker Compose"]
        F["Frontend Angular / Nginx :80"]
        B["Backend Kotlin / Spring Boot :8080"]
        P[("PostgreSQL :5432")]
        M["Mailpit :1025 / :8025"]
        V[("Volume postgres_data")]

        F -->|"API REST / HTTP"| B
        B -->|"JDBC"| P
        B -->|"SMTP"| M
        P --- V
    end

    W["API externe Open-Meteo"]

    U -->|"HTTP :8090"| F
    U -->|"HTTP :8025"| M
    B -->|"HTTPS"| W
```

*Figure 1 — Diagramme de déploiement du système CAR-HMS.*

---

## 6. Conception de l'expérience utilisateur

L'interface utilisateur de CAR-HMS est conçue pour faciliter la navigation et l'accès aux fonctionnalités selon le rôle de l'utilisateur.

### 6.1 Maquette filaire

La maquette filaire suivante présente la disposition des principaux composants de l'interface de consultation des randonnées : la barre de navigation, les filtres de recherche, les fiches de randonnée, les informations relatives aux inscriptions et les boutons d'action.

![Maquette filaire des randonnées](maquette-randonnees.PNG)

*Figure 2 — Maquette filaire de l'interface de consultation des randonnées.*

### 6.2 Storyboards

Les storyboards suivants illustrent le flux des vues pour les quatre cas d'utilisation demandés. Ils sont réalisés à partir de captures d'écran de la vidéo de démonstration du système.

#### 6.2.1 Connexion

L'utilisateur saisit son courriel et son mot de passe. Si les identifiants sont incorrects, un message d'erreur est affiché. Lorsque l'authentification réussit, l'utilisateur accède aux fonctionnalités correspondant à son rôle.

![Storyboard de connexion](storyboard-connexion.jpg)

*Figure 3 — Flux des vues pour la connexion.*

#### 6.2.2 Déconnexion

L'utilisateur sélectionne le bouton de déconnexion dans la barre de navigation. Le système met fin à sa session et le redirige vers l'interface publique.

![Storyboard de déconnexion](storyboard-deconnexion.jpg)

*Figure 4 — Flux des vues pour la déconnexion.*

#### 6.2.3 Créer une randonnée (CU02)

L'organisateur accède au formulaire de création, sélectionne un sentier et renseigne les informations nécessaires. Après validation, la randonnée créée apparaît dans la liste des randonnées.

![Storyboard de création d'une randonnée](storyboard-creation.jpg)

*Figure 5 — Flux des vues pour la création d'une randonnée.*

#### 6.2.4 S'inscrire à une randonnée (CU05)

Le randonneur authentifié consulte les randonnées disponibles et sélectionne celle à laquelle il souhaite participer. Le système confirme son inscription ou le place sur la liste d'attente selon la capacité disponible.

![Storyboard d'inscription à une randonnée](storyboard-inscription.jpg)

*Figure 6 — Flux des vues pour l'inscription à une randonnée.*

---

## 7. Déclaration relative à l'IA générative

ChatGPT (OpenAI, GPT-6.2) a été utilisé pour :

- Assister l'implémentation du backend Kotlin/Spring Boot et du frontend Angular/TypeScript, notamment les contrôleurs REST, la persistance, les composants et les services.
- Identifier et corriger les erreurs de compilation et d'intégration.
- Générer la maquette filaire 
  

Les résultats ont été vérifiés par la révision du code, la compilation du backend et du frontend, l'exécution des tests automatisés et la vérification manuelle des fonctionnalités de l'application.

---


## 8. Démonstration

La vidéo de démonstration présente le fonctionnement du système CAR-HMS dans son environnement Docker Compose, les interactions avec l'interface utilisateur, les fonctionnalités associées aux différents rôles ainsi que les principaux cas d'utilisation.

Elle présente également les mécanismes de fermeture des randonnées, d'envoi des rappels et de gestion de l'indisponibilité du service météorologique externe.

**Lien vers la vidéo de démonstration :** [Visionner la vidéo de démonstration](https://drive.google.com/file/d/19mObxBfpRTY78gU6HeuZRJKWznlN6aj4/view?usp=sharing)

---

## 9. Références

### Documents du cours

- Kalala, K. (2026). *CAR-Req-01 — Document d'exigences du système CAR-HMS*. Université d'Ottawa.
- Kalala, K. (2026). *SEG3502 — Projet d'automne 2026 : Livrable 3*. Université d'Ottawa.

### Documentation technique

- Kotlin — [Documentation officielle](https://kotlinlang.org/docs/home.html)
- Spring Boot — [Documentation officielle](https://docs.spring.io/spring-boot/)
- Spring Security — [Documentation officielle](https://docs.spring.io/spring-security/reference/)
- Spring Data JPA — [Documentation officielle](https://docs.spring.io/spring-data/jpa/reference/)
- Angular — [Documentation officielle](https://angular.dev/)
- TypeScript — [Documentation officielle](https://www.typescriptlang.org/docs/)
- PostgreSQL — [Documentation officielle](https://www.postgresql.org/docs/)
- H2 Database — [Documentation officielle](https://www.h2database.com/)
- Docker Compose — [Documentation officielle](https://docs.docker.com/compose/)
- Nginx — [Documentation officielle](https://nginx.org/en/docs/)
- Cucumber — [Documentation officielle](https://cucumber.io/docs/)
- Mailpit — [Documentation officielle](https://mailpit.axllent.org/)
- Open-Meteo — [Documentation de l'API météorologique](https://open-meteo.com/en/docs)
- Mermaid — [Documentation officielle](https://mermaid.js.org/)

### Intelligence artificielle générative

- OpenAI — [ChatGPT](https://chatgpt.com/)
- LLM Guidelines — [Declare Usage](https://llm-guidelines.org/guidelines/declare-usage/)

### Dépôt du projet

- [CAR-HMS — Dépôt GitHub, branche livrable3](https://github.com/SunandaD1/CAR-HMS_SEG3502/tree/livrable3)


- Commission de la capitale nationale (CCN) - [Paths and Trails, données ouvertes](https://ncc-hub-ncc-ccn.hub.arcgis.com/datasets/c0b7abc0c9a74a0285807ea257ae4e00_1/about). Données téléchargées le 13 décembre 2026.
