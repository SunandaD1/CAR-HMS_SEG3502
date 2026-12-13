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

- Une base de données H2 en mémoire est utilisée dans l'environnement de développement afin de faciliter les tests locaux.
- La vérification automatique des dates limites d'inscription est effectuée avec un délai de 60 secondes entre les traitements.
- Les rappels de randonnée sont planifiés quotidiennement à 9 h par défaut, selon le fuseau horaire America/Toronto. Cette planification est configurable.
- Les rappels sont destinés aux participants ayant une inscription confirmée à une randonnée non annulée prévue le lendemain.
- Les données des sentiers sont importées à partir d'un fichier CSV afin de permettre leur consultation locale.

[À compléter : source définitive des données de la CCN et configuration de la base de données pour le déploiement.]

### 4.2 Modifications apportées aux couches domaine et application

Certaines modifications ont été apportées aux couches domaine et application du livrable 2 afin de faciliter leur intégration avec l'infrastructure et de répondre aux nouvelles exigences du livrable 3.

| Modification | Couche | Justification |
|---|---|---|
| Ajout de `ListTrails` | Application | Permettre à l'organisateur de consulter et de sélectionner les sentiers disponibles lors de la création d'une randonnée. |
| Ajout de `ListMyRegistrations` | Application | Permettre au randonneur de retrouver ses inscriptions existantes après une actualisation de la page ou une nouvelle connexion. |
| Extension de `RegistrationRepository` avec la méthode `findByHikerId` | Domaine | Permettre la récupération des inscriptions associées à un randonneur. |
| Ajout de `TrailDto` | Application | Faciliter le transfert des informations relatives aux sentiers vers l'interface utilisateur sans exposer directement les entités du domaine. |
| Ajout de `GenerateTrailUsageReport` | Application | Répondre à la nouvelle exigence concernant la génération d'un rapport d'utilisation des sentiers. |

Ces modifications permettent de répondre aux besoins de l'interface utilisateur et aux nouvelles exigences fonctionnelles, tout en maintenant la séparation des responsabilités entre les couches du système.

[À compléter : autres modifications apportées par Mariella aux couches domaine et application.]

---

## 5. Justification architecturale

### 5.1 Attributs de qualité

### 5.2 Concurrence et déploiement

## 6. Conception de l'expérience utilisateur

### 6.1 Maquettes filaires

### 6.2 Storyboards

## 7. Déclaration relative à l'IA générative

## 8. Démonstration

**Lien vers la vidéo de démonstration :** [À compléter]

## 9. Références
