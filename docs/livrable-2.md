# Livrable 2 : Domaine

## CAR-HMS : Système de gestion des événements de randonnée du Cairn

**Groupe 3 | SEG3502 | Automne 2026**

**Professeur :** Kalonji Kalala

**Membres :**
- Mariella Azar — 300388875 (GitHub : MariellaAzar)
- Sunanda Datta — 300371606 (GitHub : SunandaD1)

**Date :** 2 décembre 2026

## 1. Sommaire exécutif

Ce document présente la conception détaillée et l'implémentation du domaine du système CAR-HMS. Il décrit les modèles du domaine, les réalisations des cas d'utilisation et leur validation à l'aide des contrats Cucumber.

## 2. Description de l'équipe et des rôles

| Membre | Responsabilités | Contribution |
|---|---|---|
| Mariella Azar | Modélisation des sous-domaines de gestion des randonneurs et de communication. Réalisation des diagrammes de classes et de séquence des CU07, CU08 et CU11. Implémentation des classes du domaine, des cas d'utilisation, des stubs et des définitions d'étapes Cucumber associés. Configuration initiale de Cucumber. | 50% |
| Sunanda Datta | Modélisation des sous-domaines de gestion des randonnées, des inscriptions et des sentiers. Réalisation des diagrammes de classes et de séquence des CU01 à CU06. Implémentation des classes du domaine, des cas d'utilisation, des stubs et des définitions d'étapes Cucumber associés. Configuration du workflow GitHub Actions. | 50% |
|Travail collaboratif|Intégration des sous-domaines, vérification des contrats Cucumber, correction des erreurs, révision de la documentation et préparation de la remise finale.|-|

## 3. Hypothèses et décisions de conception

- Le randonneur est une entité et une racine d'agrégat. Son identifiant est `hikerId` et son adresse courriel est unique et non modifiable.
- Les coordonnées d'urgence, la certification et la décharge de responsabilité sont des objets-valeurs appartenant à l'agrégat du randonneur.
- La certification est facultative et permet au randonneur de devenir organisateur.
- Le code d'invitation constitue un agrégat distinct permettant de contrôler son utilisation unique.
- Les statuts d'adhésion et les niveaux d'habileté sont représentés par des énumérations.
- Lors d'une mise à jour du profil, les champs non renseignés conservent leur valeur actuelle.
- Les références entre agrégats distincts utilisent leurs identifiants.
- Les fabriques et les dépôts sont définis par des interfaces et leurs implémentations temporaires sont fournies dans les sources de test.
- Les rappels sont construits sous forme d'objets-valeurs contenant les informations nécessaires à l'envoi du courriel.
- Seuls les randonneurs ayant une inscription confirmée reçoivent un rappel.
- L'indisponibilité du service météorologique n'empêche pas l'envoi des rappels.
- L'échec d'un envoi est journalisé et n'interrompt pas les autres envois.
- Les services externes de courriel et de météo sont représentés par des interfaces dans la couche application.
- La randonnée (`Hike`), l'inscription (`Registration`) et le sentier (`Trail`) sont des racines d'agrégats distinctes.
- L'horaire et les détails d'annulation d'une randonnée sont représentés par des objets-valeurs.
- Les statuts des randonnées et des inscriptions ainsi que les niveaux de difficulté des sentiers sont représentés par des énumérations.
- La liste d'attente est gérée selon l'ordre chronologique des inscriptions, sans entité distincte.
- La période d'ouverture annuelle d'un sentier est représentée par un objet-valeur `OpeningSeason`.
- Le nombre de places occupées est calculé à partir des inscriptions confirmées.

## 4. Modèles du domaine

### 4.1 Gestion des randonnées

```mermaid

classDiagram
    class Hike {
        <<AggregateRoot>>
        +String hikeId
        +String organizerId
        +String trailId
        +String title
        +String description
        +Int capacity
        +HikeStatus status
        +cancel(cancelledBy, reason)
        +close()
        +reopen()
        +checkRegistrationDeadline(currentTime) Boolean
    }

    class HikeSchedule {
        <<ValueObject>>
        +LocalDateTime startDateTime
        +Int durationMinutes
        +LocalDateTime registrationDeadline
    }

    class CancellationDetails {
        <<ValueObject>>
        +String cancelledBy
        +String reason
    }

    class HikeStatus {
        <<enumeration>>
        OPEN
        FULL
        CLOSED
        CANCELLED
    }

    Hike "1" o-- "1" HikeSchedule
    Hike "1" o-- "0..1" CancellationDetails
    Hike --> HikeStatus
```


### 4.2 Gestion des inscriptions

```mermaid

classDiagram
    class Registration {
        <<AggregateRoot>>
        +String registrationId
        +String hikerId
        +String hikeId
        +LocalDateTime registeredAt
        +RegistrationStatus status
        +cancel()
        +confirm()
        +getStatus() RegistrationStatus
    }

    class RegistrationStatus {
        <<enumeration>>
        CONFIRMED
        WAITLISTED
        CANCELLED
    }

    Registration --> RegistrationStatus


```


### 4.3 Gestion des randonneurs

```mermaid
classDiagram
    class Hiker {
        <<AggregateRoot>>
        +String email
        +String firstName
        +String lastName
        +String phone
        +String address
        +LocalDate birthDate
        +updateProfile()
        +updateMembership()
        +assignCertification()
    }

    class EmergencyContact {
        <<ValueObject>>
        +String name
        +String phone
    }

    class Certification {
        <<ValueObject>>
        +String certificateNumber
        +LocalDate issueDate
        +LocalDate expiryDate
        +SkillLevel organizerLevel
    }

    class MembershipStatus {
        <<enumeration>>
        ACTIVE
        EXPIRED
        SUSPENDED
    }

    class SkillLevel {
        <<enumeration>>
        BEGINNER
        INTERMEDIATE
        ADVANCED
        EXPERT
    }

    class LiabilityWaiver {
        <<ValueObject>>
        +Boolean accepted
        +String guardianName
    }

    Hiker "1" o-- "1" EmergencyContact
    Hiker "1" o-- "0..1" Certification
    Hiker "1" o-- "1" LiabilityWaiver
    Hiker --> MembershipStatus
    Hiker --> SkillLevel
```

### 4.4 Gestion des sentiers

```mermaid

classDiagram
    class Trail {
        <<AggregateRoot>>
        +String trailId
        +String name
        +String startingPoint
        +TrailDifficulty difficulty
        +Boolean hikingAllowed
        +isHikingAllowed() Boolean
        +isOpenOn(date) Boolean
    }

    class OpeningSeason {
        <<ValueObject>>
        +MonthDay openingDate
        +MonthDay closingDate
        +contains(date) Boolean
    }

    class TrailDifficulty {
        <<enumeration>>
        BEGINNER
        INTERMEDIATE
        ADVANCED
        EXPERT
    }

    Trail "1" o-- "1" OpeningSeason
    Trail --> TrailDifficulty

```


### 4.5 Communication et accès


```mermaid
classDiagram
    class ReminderMessage {
        <<ValueObject>>
        +String recipientEmail
        +LocalDate date
        +LocalTime startTime
        +String trailName
        +String startingPoint
        +String weatherWarning
    }

    class WeatherForecast {
        <<ValueObject>>
        +Boolean rainExpected
        +Boolean snowExpected
        +hasWeatherWarning() Boolean
    }

    class UserRole {
        <<enumeration>>
        HIKER
        ORGANIZER
        ADMINISTRATOR
    }

    class UserIdentity {
        <<ValueObject>>
        +String userId
        +UserRole role
    }

    UserIdentity --> UserRole
```


## 5. Réalisations des cas d'utilisation

### 5.1 CU-01 : Browse Hikes

#### Niveau 1

```mermaid

sequenceDiagram
    actor V as Visitor
    participant UC as BrowseHikes
    participant F as HikeManagementFacade

    V->>UC: browseOpenHikes()
    UC->>F: findOpenHikes()
    F-->>UC: hikes
    UC-->>V: List of HikeDto
```
#### Niveau 2

```mermaid

sequenceDiagram
    participant F as HikeManagementFacade
    participant R as HikeRepository

    F->>R: findOpenHikes()
    R-->>F: hikes

    alt Open hikes exist
        Note over F: Return open hikes
    else No open hikes
        Note over F: Return empty list
    end

```


### 5.2 CU-02 : Create Hike

#### Niveau 1

```mermaid

sequenceDiagram
    actor O as Organizer
    participant UC as CreateHike
    participant UF as HikerManagementFacade
    participant TF as TrailManagementFacade
    participant HF as HikeManagementFacade

    O->>UC: createHike(request)
    UC->>UF: findOrganizer(organizerId)
    UF-->>UC: organizer
    UC->>TF: findTrail(trailId)
    TF-->>UC: trail
    UC->>HF: createHike(request, organizer, trail)
    HF-->>UC: hike
    UC-->>O: HikeDto
```

#### Niveau 2

```mermaid

sequenceDiagram
    participant F as HikeManagementFacade
    participant HF as HikeFactory
    participant H as Hike
    participant R as HikeRepository
    participant E as DomainEventPublisher

    F->>F: validateRequest()
    F->>F: validateOrganizerCertification()
    F->>F: validateOrganizerLevel()
    F->>F: validateTrailRestrictions()
    F->>F: validateRegistrationDeadline()

    alt Invalid information or constraints
        Note over F: Reject creation
    else Valid request
        F->>HF: create(request)
        HF->>H: initialize unique ID and OPEN status
        HF-->>F: hike
        F->>R: save(hike)
        F->>E: publish(HikeCreated)
        Note over F: Return created hike
    end
```

### 5.3 CU-03 : Cancel Hike

#### Niveau 1

```mermaid

sequenceDiagram
    actor O as Organizer or Administrator
    participant UC as CancelHike
    participant HF as HikeManagementFacade
    participant RF as RegistrationFacade
    participant CF as CommunicationFacade

    O->>UC: cancelHike(request)
    UC->>HF: cancelHike(request)

    alt Cancellation rejected
        HF-->>UC: error
        UC-->>O: rejection
    else Cancellation accepted
        HF-->>UC: cancelledHike
        UC->>RF: cancelAllRegistrations(hikeId)
        RF-->>UC: cancelledRegistrations

        loop Each affected registration
            UC->>CF: notifyCancellation(hikerId, reason)
            CF-->>UC: notificationResult
        end

        UC-->>O: cancellation completed
    end
```

#### Niveau 2

```mermaid

sequenceDiagram
    participant HF as HikeManagementFacade
    participant HR as HikeRepository
    participant H as Hike
    participant RF as RegistrationFacade
    participant RR as RegistrationRepository
    participant R as Registration
    participant E as DomainEventPublisher

    HF->>HR: findById(hikeId)
    HR-->>HF: hike
    HF->>HF: validateAuthorizationAndReason()

    alt Unauthorized, missing reason, started or cancelled
        Note over HF: Reject cancellation
    else Valid cancellation
        HF->>H: cancel(cancelledBy, reason)
        HF->>HR: save(hike)
        HF->>E: publish(HikeCancelled)
    end

    Note over RF: Registration cancellation operation

    RF->>RR: findActiveRegistrations(hikeId)
    RR-->>RF: registrations

    loop Each confirmed or waitlisted registration
        RF->>R: cancel()
        RF->>RR: save(registration)
        RF->>E: publish(RegistrationCancelled)
    end
```

### 5.4 CU-04 : Close Hike

#### Niveau 1

```mermaid

sequenceDiagram
    actor S as System
    participant UC as CloseHike
    participant F as HikeManagementFacade

    S->>UC: closeExpiredRegistrations(currentTime)
    UC->>F: closeExpiredHikes(currentTime)
    F-->>UC: numberOfClosedHikes
    UC-->>S: Int
```

#### Niveau 2

```mermaid

sequenceDiagram
    participant F as HikeManagementFacade
    participant R as HikeRepository
    participant H as Hike
    participant E as DomainEventPublisher

    F->>R: findActiveHikes()
    R-->>F: hikes

    loop Each hike
        F->>H: checkRegistrationDeadline(currentTime)
        H-->>F: deadlineReached

        alt Deadline reached and hike not closed or cancelled
            F->>H: close()
            F->>R: save(hike)
            F->>E: publish(HikeClosed)
            F->>F: incrementClosedCount()
        else Not eligible for closure
            Note over F: Preserve current status
        end
    end

    Note over F: Return number of closed hikes
```

### 5.5 CU-05 : Sign Up for Hike

#### Niveau 1

```mermaid

sequenceDiagram
    actor H as Hiker
    participant UC as SignUpForHike
    participant HF as HikeManagementFacade
    participant UF as HikerManagementFacade
    participant RF as RegistrationFacade
    participant CF as CommunicationFacade

    H->>UC: signUp(request)
    UC->>HF: findHike(hikeId)
    HF-->>UC: hike
    UC->>UF: findHiker(hikerId)
    UF-->>UC: hiker
    UC->>RF: register(hiker, hike)

    alt Registration rejected
        RF-->>UC: error
        UC-->>H: rejection
    else Registration accepted
        RF-->>UC: registration

        alt Confirmed registration
            UC->>CF: sendConfirmation(registration)
        else Waitlisted registration
            UC->>CF: sendWaitingListPosition(registration)
        end

        UC-->>H: RegistrationDto
    end
```

#### Niveau 2

```mermaid

sequenceDiagram
    participant F as RegistrationFacade
    participant R as RegistrationRepository
    participant RF as RegistrationFactory
    participant E as DomainEventPublisher

    F->>R: findActiveRegistration(hikerId, hikeId)
    R-->>F: existingRegistration
    F->>F: validateMembership()
    F->>F: validateSkillLevel()
    F->>F: validateHikeStatusAndDeadline()

    alt Ineligible hiker or duplicate registration
        Note over F: Reject registration
    else Eligible hiker
        F->>R: countConfirmed(hikeId)
        R-->>F: confirmedCount

        alt Places available
            F->>RF: createConfirmed(request)
            RF-->>F: registration
            F->>R: save(registration)
            F->>E: publish(RegistrationConfirmed)
        else Hike full
            F->>RF: createWaitlisted(request)
            RF-->>F: registration
            F->>R: save(registration)
            F->>R: findWaitingListPosition(registrationId)
            R-->>F: position
            F->>E: publish(RegistrationWaitlisted)
        end

        Note over F: Return registration result
    end
```

### 5.6 CU-06 : Cancel Sign-Up

#### Niveau 1

```mermaid

sequenceDiagram
    actor H as Hiker
    participant UC as CancelSignUp
    participant RF as RegistrationFacade
    participant HF as HikeManagementFacade
    participant CF as CommunicationFacade

    H->>UC: cancelSignUp(request)
    UC->>RF: findRegistration(registrationId)
    RF-->>UC: registration
    UC->>HF: findHike(hikeId)
    HF-->>UC: hike
    UC->>RF: cancelRegistration(request, hike)

    alt Cancellation rejected
        RF-->>UC: error
        UC-->>H: rejection
    else Cancellation accepted
        RF-->>UC: cancellationResult

        alt Waitlisted hiker promoted
            UC->>CF: notifyPromotedHiker(hikerId)
            CF-->>UC: notificationResult
        else Confirmed place becomes available
            UC->>HF: reopenHike(hikeId)
            HF-->>UC: updatedHike
        else Waitlisted registration cancelled
            Note over UC: Confirmed count unchanged
        end

        UC-->>H: cancellation completed
    end
```

#### Niveau 2

```mermaid

sequenceDiagram
    participant F as RegistrationFacade
    participant R as RegistrationRepository
    participant RG as Registration
    participant W as WaitlistedRegistration
    participant E as DomainEventPublisher

    F->>R: findById(registrationId)
    R-->>F: registration
    F->>F: validateOwnership()
    F->>F: validateRegistrationDeadline()

    alt Invalid, already cancelled or deadline reached
        Note over F: Reject cancellation
    else Valid cancellation
        F->>RG: getStatus()
        RG-->>F: previousStatus
        F->>RG: cancel()
        F->>R: save(registration)
        F->>E: publish(RegistrationCancelled)

        alt Previously confirmed
            F->>R: findFirstWaitlisted(hikeId)
            R-->>F: waitlistedRegistration

            alt Waiting list not empty
                F->>W: confirm()
                F->>R: save(waitlistedRegistration)
                F->>E: publish(RegistrationPromoted)
                Note over F: Return promoted hiker
            else Waiting list empty
                Note over F: Return available place
            end
        else Previously waitlisted
            Note over F: Confirmed count unchanged
        end
    end
```

### 5.7 CU-07 : Register Hiker

#### Niveau 1

```mermaid
sequenceDiagram
    actor V as Visitor
    participant UC as RegisterHiker
    participant F as HikerManagementFacade

    V->>UC: registerHiker(request)
    UC->>F: registerHiker(request)
    F-->>UC: hiker
    UC-->>V: HikerDto
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant F as HikerManagementFacade
    participant IR as InvitationCodeRepository
    participant I as InvitationCode
    participant HR as HikerRepository
    participant HF as HikerFactory
    participant H as Hiker
    participant E as DomainEventPublisher

    F->>IR: findByCode(invitationCode)
    IR-->>F: invitation
    F->>HR: findByEmail(email)
    HR-->>F: existingHiker

    alt Invalid code, duplicate email or invalid information
        F-->>F: Reject registration
    else Valid registration
        F->>HF: create(request)
        HF->>H: create with ACTIVE membership
        HF-->>F: hiker
        F->>HR: save(hiker)
        F->>I: markAsUsed()
        F->>IR: save(invitation)
        F->>E: publish(HikerRegistered)
        F->>E: publish(InvitationCodeUsed)
        F-->>F: Return hiker
    end
```

### 5.8 CU-08 : Update Hiker

#### Update Hiker Profile - Niveau 1

```mermaid
sequenceDiagram
    actor H as Hiker
    participant UC as UpdateHiker
    participant F as HikerManagementFacade

    H->>UC: updateHikerProfile(request)
    UC->>F: updateProfile(request)
    F-->>UC: updatedHiker
    UC-->>H: HikerDto
```

#### Update Hiker Profile - Niveau 2

```mermaid
sequenceDiagram
    participant F as HikerManagementFacade
    participant R as HikerRepository
    participant H as Hiker
    participant E as DomainEventPublisher

    F->>R: findById(hikerId)
    R-->>F: hiker

    alt Unauthenticated, unauthorized or invalid request
        F-->>F: Reject update
    else Valid request
        F->>H: updateProfile(request)
        F->>R: save(hiker)
        F->>E: publish(HikerProfileUpdated)
        F-->>F: Return updated hiker
    end
```

#### Administrator Update - Niveau 1

```mermaid
sequenceDiagram
    actor A as Administrator
    participant UC as UpdateHiker
    participant F as HikerManagementFacade

    A->>UC: updateHikerByAdministrator(request)
    UC->>F: updateByAdministrator(request)
    F-->>UC: updatedHiker
    UC-->>A: HikerDto
```

#### Administrator Update - Niveau 2

```mermaid
sequenceDiagram
    participant F as HikerManagementFacade
    participant R as HikerRepository
    participant H as Hiker
    participant E as DomainEventPublisher

    F->>R: findById(hikerId)
    R-->>F: hiker

    alt Unauthorized, unknown hiker or invalid certification
        F-->>F: Reject update
    else Valid request
        opt Membership status provided
            F->>H: updateMembership(status)
            F->>E: publish(MembershipStatusChanged)
        end
        opt Certification provided
            F->>H: assignCertification(certification)
            F->>E: publish(CertificationAssigned)
        end
        F->>R: save(hiker)
        F-->>F: Return updated hiker
    end
```

### 5.9 CU-11 : Send Hike Reminder

#### Niveau 1

```mermaid
sequenceDiagram
    actor S as System
    participant UC as SendHikeReminder
    participant HF as HikeManagementFacade
    participant RF as RegistrationFacade
    participant UF as HikerManagementFacade
    participant CF as CommunicationFacade

    S->>UC: sendHikeReminders(request)
    UC->>HF: findHikesForTomorrow(currentTime)
    HF-->>UC: nonCancelledHikes

    loop Each hike
        UC->>RF: findConfirmedRegistrations(hikeId)
        RF-->>UC: confirmedRegistrations
        UC->>CF: getWeatherForecast(trailhead, date)
        CF-->>UC: forecast or unavailable

        loop Each confirmed registration
            UC->>UF: findHiker(hikerId)
            UF-->>UC: hiker
            UC->>CF: sendReminder(hiker, hike, forecast)
            CF-->>UC: success or failure
        end
    end

    UC-->>S: numberOfEmailsSent
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant F as CommunicationFacade
    participant W as WeatherService
    participant M as ReminderMessage
    participant E as EmailService
    participant L as Logger

    F->>W: getForecast(trailhead, date)

    alt Weather service available
        W-->>F: forecast
    else Weather service unavailable
        W-->>F: unavailable
    end

    F->>F: return forecast or unavailable

    loop Each sendReminder call
        F->>M: create(hiker, hike)

        opt Rain or snow predicted
            F->>M: addWeatherWarning()
        end

        F->>E: send(email, message)

        alt Email sent successfully
            E-->>F: success
        else Email delivery fails
            E-->>F: failure
            F->>L: logFailure()
        end
    end
```


## 6. Déclaration d'utilisation de l'IA générative

ChatGPT a été utilisé pour faciliter l'écriture de la logique du code Kotlin, la préparation des tests Cucumber ainsi que l'identification et la correction des erreurs. L'outil a également été utilisé pour faciliter la configuration du workflow GitHub Actions dans le cadre du bonus d'intégration continue.

Les résultats obtenus ont été vérifiés par les membres de l'équipe à l'aide de la compilation du projet et de l'exécution des tests. Les 59 tests ont réussi localement, et l'exécution finale du workflow GitHub Actions a également été couronnée de succès.

## 7. Intégration continue

### Exécution initiale (avant implémentation)

Une première exécution manuelle du workflow GitHub Actions a été réalisée avant l'implémentation de la logique métier des cas d'utilisation.

- Branche : livrable2
- Commit : efd5b45
- Résultat : Échec attendu
- Nombre de tests : 59
- Tests réussis : 1
- Tests échoués : 58
- Lien vers l'exécution : [Exécution initiale](https://github.com/SunandaD1/CAR-HMS_SEG3502/actions/runs/47277880397)

Les six scénarios du CU01 échouent avec une erreur NotImplementedError, puisque la logique métier n'est pas encore implémentée. Les autres scénarios échouent en raison de définitions d'étapes Cucumber manquantes.

### Deuxième exécution (phase RED)

Une deuxième exécution manuelle du workflow GitHub Actions
a été réalisée après avoir complété les définitions des
étapes Cucumber et corrigé les conflits, mais avant
l'implémentation de la logique métier.

- Branche : livrable2
- Commit : 5bc11b6
- Résultat : Échec attendu
- Nombre de tests : 59
- Tests réussis : 1
- Tests échoués : 58
- Lien vers l'exécution : [Exécution RED](https://github.com/SunandaD1/CAR-HMS_SEG3502/actions/runs/47482131676/job/145555288302#step:5:226)

Les 58 scénarios Cucumber échouent avec une erreur
`NotImplementedError`, puisque la logique métier des
cas d'utilisation n'est pas encore implémentée.
Aucune erreur de compilation ni de définition des
étapes Cucumber n'est signalée.

### Exécution finale (après implémentation, phase GREEN)

- Branche : livrable2
- Commit : e163037
- Résultat : Succès
- Nombre de tests : 59
- Tests réussis : 59
- Tests échoués : 0
- Lien vers l'exécution : [Exécution GREEN](https://github.com/SunandaD1/CAR-HMS_SEG3502/actions/runs/47554331057)

Après l'implémentation des neuf cas d'utilisation, le workflow a été exécuté de nouveau avec succès. Les 58 scénarios Cucumber ainsi que le test Spring Boot réussissent lors de l'exécution locale, pour un total de 59 tests réussis, sans échec ni test ignoré.

Les exécutions RED et GREEN démontrent la progression des tests avant et après l'implémentation des cas d'utilisation.

## 8. Références

- CAR-Req-01 : Document des exigences initiales.
- Livrable 1 : Domaine initial, Groupe 3.
- SEG3502 : Consignes du livrable 2.
