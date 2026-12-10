# CAR-HMS : Livrable 2

Groupe 5

SEG 3502, automne 2026

Professeur : Kalonji Kalala

Date : 9 décembre 2026

- Clark Blagnon Jean-Kelyan Tahe (Tahe-clark), 300431528
- Mathys Bertin (MrFlamesJr), 300450417

## Sommaire exécutif

Ce rapport est pour le professeur et les correcteurs. Il contient le modèle du domaine et les diagrammes de séquence de CAR-HMS pour le livrable 2.

## Description de l'équipe et des rôles

| Membre | Tâches                                                                                                                           |
| ------ | -------------------------------------------------------------------------------------------------------------------------------- |
| Mathys | Diagrammes de classes, diagrammes de séquence des randonnées, code de gestion des randonnées et des inscriptions, steps Cucumber |
| Clark  | Diagrammes de séquence des randonneurs et des inscriptions, code des randonneurs et de l'identité                                |

## Hypothèses et décisions de conception

- Quand c'est le système qui change le statut d'une randonnée, on n'enregistre pas d'utilisateur.
- Le code d'invitation garde seulement s'il a été utilisé. On ne garde pas le randonneur qui l'a utilisé.
- Les sentiers de la CCN sont lus avec TrailRepository.
- Les exigences ne donnent pas les mois des saisons. On a pris décembre à mars pour l'hiver et avril à novembre pour l'été.
- Pour comparer le niveau d'un randonneur avec la difficulté d'une randonnée, on associe débutant à facile, intermédiaire à modéré, avancé à difficile et expert à très difficile.
- La date limite d'inscription est atteinte le jour même. Ce jour-là, on ne peut plus s'inscrire ni annuler, et la randonnée peut être fermée.
- L'utilisateur connecté vient de la session, sauf pour créer une randonnée, annuler une randonnée et consulter les randonnées pour son niveau, qui utilisent l'id déjà dans leur DTO du livrable 1.
- Une façade peut lire le dépôt d'un autre sous-domaine, par exemple l'inscription lit HikeRepository.
- Fermer une randonnée et envoyer le rappel sont lancés par une minuterie du système.
- On a changé BrowseHikes pour qu'il retourne des HikeDto, parce qu'il faut afficher les places restantes.
- Le courriel de confirmation de liste d'attente confirme l'inscription; la position n'est pas incluse, car le contrat Cucumber ne la spécifie pas.

# Modèle du domaine

## Randonneurs (hikers)

```mermaid
classDiagram
  direction LR
  namespace Agrégat_Hiker {
    class Hiker {
      <<entité racine>>
      id: String
      userId: String
      email: String
      name: String
      phoneNumber: String
      homeAddress: String
      birthDate: LocalDate
      liabilityWaiverAccepted: Boolean
      guardianName: String [0..1]
      organizerLevel: Difficulty [0..1]
    }
    class EmergencyContact {
      <<objet-valeur>>
      name: String
      phoneNumber: String
    }
    class OrganizerCertification {
      <<objet-valeur>>
      certificateNumber: String
      issueDate: LocalDate
      expirationDate: LocalDate
    }
    class SkillLevel {
      <<objet-valeur>>
      BEGINNER
      INTERMEDIATE
      ADVANCED
      EXPERT
    }
    class MembershipStatus {
      <<objet-valeur>>
      ACTIVE
      EXPIRED
      SUSPENDED
    }
  }

  namespace Agrégat_InvitationCode {
    class InvitationCode {
      <<entité racine>>
      code: String
      used: Boolean
    }
  }

  class UserAccount {
    <<entité racine>>
    id: String
  }

  Hiker "1" o-- "1" EmergencyContact
  Hiker "1" o-- "0..1" OrganizerCertification
  Hiker "1" o-- "1" SkillLevel
  Hiker "1" o-- "1" MembershipStatus
  Hiker "0..1" ..> "1" UserAccount : userId
```

## Gestion des randonnées (hikemanagement)

```mermaid
classDiagram
  namespace Agrégat_Hike {
    class Hike {
      <<entité racine>>
      id: String
      title: String
      description: String
      trailId: String
      organizerId: String
      startDateTime: LocalDateTime
      expectedDuration: Duration
      registrationDeadline: LocalDate
      capacity: Int
      difficulty: Difficulty
      cancellationReason: String [0..1]
    }
    class HikeStatus {
      <<objet-valeur>>
      OPEN
      FULL
      CLOSED
      CANCELLED
      COMPLETED
    }
    class StatusChange {
      <<objet-valeur>>
      status: HikeStatus
      performedBy: String [0..1]
    }
  }

  class Trail {
    <<entité racine>>
    id: String
  }
  class Hiker {
    <<entité racine>>
    id: String
  }
  class UserAccount {
    <<entité racine>>
    id: String
  }

  Hike "1" o-- "1" HikeStatus
  Hike "1" o-- "1..*" StatusChange
  Hike "0..*" ..> "1" Trail : trailId
  Hike "0..*" ..> "1" Hiker : organizerId
  StatusChange "0..*" ..> "0..1" UserAccount : performedBy
```

Un performedBy vide veut dire que c'est le système qui a fait le changement (fermeture, randonnée complète, randonnée réouverte).

## Inscriptions aux randonnées (hikeregistration)

```mermaid
classDiagram
  namespace Agrégat_SignUp {
    class SignUp {
      <<entité racine>>
      id: String
      hikerId: String
      hikeId: String
      signedUpAt: LocalDateTime
    }
    class SignUpStatus {
      <<objet-valeur>>
      CONFIRMED
      WAITLISTED
      CANCELLED
    }
  }

  class Hike {
    <<entité racine>>
    id: String
  }
  class Hiker {
    <<entité racine>>
    id: String
  }

  SignUp "1" o-- "1" SignUpStatus
  SignUp "0..*" ..> "1" Hike : hikeId
  SignUp "0..*" ..> "1" Hiker : hikerId
```

## Sentiers (trails)

```mermaid
classDiagram
  namespace Agrégat_Trail {
    class Trail {
      <<entité racine>>
      id: String
      name: String
      type: String
      surface: String
      sector: String
      zone: String
      parkingAvailable: Boolean
      hikingAllowed: Boolean
      startPoint: String
    }
    class Difficulty {
      <<objet-valeur>>
      EASY
      MODERATE
      DIFFICULT
      VERY_DIFFICULT
    }
    class Season {
      <<objet-valeur>>
      ALL_YEAR
      SUMMER
      WINTER
    }
  }

  Trail "1" o-- "1" Difficulty
  Trail "1" o-- "1" Season
```

## Identité et accès (identity)

```mermaid
classDiagram
  direction LR
  namespace Agrégat_UserAccount {
    class UserAccount {
      <<entité racine>>
      id: String
      email: String
      password: String
    }
    class Role {
      <<objet-valeur>>
      HIKER
      ADMINISTRATOR
    }
  }

  namespace Agrégat_Session {
    class Session {
      <<entité racine>>
      id: String
      userId: String
    }
  }

  UserAccount "1" o-- "1" Role
  Session "0..*" ..> "1" UserAccount : userId
```

## Notifications

Ce sous-domaine n'a pas d'entité, il envoie seulement les courriels.

```mermaid
classDiagram
  class Email {
    <<objet-valeur>>
    recipient: String
    message: String
  }
```

## Météo (weather)

Ce sous-domaine n'a pas d'entité, les prévisions viennent d'un service externe.

```mermaid
classDiagram
  class Forecast {
    <<objet-valeur>>
    startPoint: String
    date: LocalDate
    rainOrSnow: Boolean
  }
```

# Diagrammes de séquence

Le L1 montre les échanges entre l'acteur et le système. Le L2 montre les appels entre façades, dépôts, fabriques et objets du domaine.

Pour les cas authentifiés, l'identité vient de la session et n'est pas dans le DTO.

Pour create hike, cancel hike et browse hikes for hiker, l'id vient du DTO du L1 (organizerId, userId ou hikerId).

Fermer une randonnée et envoyer un rappel sont lancés par la minuterie du système (voir le diagramme de contexte du L1).

Pour les courriels, NotificationFacade crée un Email et appelle EmailService.send(email) dans application.services.

## register_hiker

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor V as Visiteur
  participant S as CAR-HMS
  V->>S: Soumettre les informations, le code d'invitation et le consentement
  alt Informations valides, code inutilisé et consentement accepté
    S-->>V: Confirmer le compte et le profil créés avec une adhésion active
    S-->>V: Confirmer l'acceptation de la décharge, par le tuteur si le visiteur est mineur
    opt Visiteur mineur
      S-->>V: Confirmer l'enregistrement du nom du tuteur
    end
    S-->>V: Confirmer l'activation du code d'invitation
  else Code invalide, adresse déjà utilisée, informations invalides ou consentement refusé
    S-->>V: Refuser l'inscription, aucun profil n'est créé
    Note right of S: Un refus du consentement laisse le code inutilisé
  end
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor V as Visiteur
  participant U as RegisterHikerImpl
  participant HF as HikerFacade
  participant I as IdentityFacade
  participant UAF as UserAccountFactory
  participant UAR as UserAccountRepository
  participant HFct as HikerFactory
  participant HR as HikerRepository
  participant ICR as InvitationCodeRepository
  participant IC as InvitationCode
  participant E as DomainEventEmitter

  V->>U: registerHiker(dto)
  U->>HF: registerHiker(dto)
  HF->>ICR: find(dto.invitationCode)
  ICR-->>HF: invitationCode
  HF->>HR: findByEmail(dto.email)
  HR-->>HF: aucun randonneur
  Note right of HF: Vérifier les champs, le code, le consentement et la tutelle si le visiteur est mineur
  alt Code invalide/utilisé, courriel existant ou inscription invalide
    HF-->>U: Refus d'inscription
    U-->>V: Échec, aucune création
  else Inscription valide
    HF->>I: createUserAccount(dto)
    I->>UAF: createUserAccount(dto)
    UAF-->>I: userAccount
    I->>UAR: save(userAccount)
    UAR-->>I: userAccount
    I->>E: emit(UserAccountCreated)
    I-->>HF: userId
    HF->>HFct: createHiker(dto, userId)
    HFct-->>HF: hiker
    Note right of HFct: Créer un profil actif et garder la décharge et le nom du tuteur s'il y a lieu.
    HF->>HR: save(hiker)
    HR-->>HF: hiker
    HF->>IC: markAsUsed()
    Note right of IC: markAsUsed() met seulement used à true.
    HF->>ICR: save(invitationCode)
    ICR-->>HF: invitationCode
    HF->>E: emit(HikerCreated)
    HF->>E: emit(InvitationCodeUsed)
    HF-->>U: hikerId
    U-->>V: Confirmer la création du compte et du profil
  end
```

## update_hiker_information

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant S as CAR-HMS
  H->>S: Soumettre les nouvelles informations de profil
  alt Le randonneur modifie son propre profil avec des données valides
    S-->>H: Confirmer la mise à jour, l'adresse courriel reste inchangée
  else Profil appartenant à un autre randonneur ou données invalides
    S-->>H: Refuser la mise à jour, le profil reste inchangé
  end
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant U as UpdateHikerImpl
  participant HF as HikerFacade
  participant HR as HikerRepository
  participant E as DomainEventEmitter

  H->>U: updateHikerInformation(dto)
  U->>HF: updateHikerInformation(dto, principalId)
  HF->>HR: find(dto.hikerId)
  HR-->>HF: hiker
  Note right of HF: Vérifier que principalId correspond à hiker.userId et que les champs sont valides.
  alt Autre propriétaire ou informations invalides
    HF-->>U: Refus de la mise à jour
    U-->>H: Échec, profil inchangé
  else Autorisé et valide
    HF->>HF: hiker.updateInformation(dto)
    Note right of HF: Le DTO ne contient pas le courriel, donc il ne change pas.
    HF->>HR: save(hiker)
    HR-->>HF: hiker
    HF->>E: emit(HikerUpdated)
    HF-->>U: Succès
    U-->>H: Confirmer la mise à jour
  end
```

## update_membership_status

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor A as Administrateur authentifié
  actor H as Randonneur authentifié
  participant S as CAR-HMS
  A->>S: Modifier le statut d'adhésion d'un randonneur
  alt Demande autorisée et valide
    S-->>A: Confirmer le nouveau statut
  else Demande non autorisée ou invalide
    S-->>A: Refuser la modification, statut inchangé
  end
  H->>S: Tenter de modifier un statut d'adhésion
  S-->>H: Refuser la demande, statut inchangé
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor A as Administrateur authentifié
  participant U as UpdateHikerImpl
  participant HF as HikerFacade
  participant I as IdentityFacade
  participant UAR as UserAccountRepository
  participant HR as HikerRepository
  participant HE as Hiker
  participant E as DomainEventEmitter

  A->>U: updateMembershipStatus(dto)
  U->>HF: updateMembershipStatus(dto, principalId)
  HF->>I: isAdministrator(principalId)
  I->>UAR: find(principalId)
  UAR-->>I: userAccount
  I-->>HF: rôle administrateur
  alt Acteur non administrateur ou statut invalide
    HF-->>U: Refus de la modification
    U-->>A: Échec, statut inchangé
  else Acteur autorisé et statut valide
    HF->>HR: find(dto.hikerId)
    HR-->>HF: hiker
    HF->>HE: updateMembershipStatus(dto)
    HF->>HR: save(hiker)
    HR-->>HF: hiker
    HF->>E: emit(MembershipStatusUpdated)
    HF-->>U: Succès
    U-->>A: Confirmer le nouveau statut
  end
```

## record_organizer_certification

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor A as Administrateur authentifié
  actor H as Randonneur authentifié
  participant S as CAR-HMS
  A->>S: Enregistrer une certification d'organisateur
  alt Certification valide et demande autorisée
    S-->>A: Confirmer la certification et le niveau d'organisateur
    S-->>A: Confirmer que le randonneur est reconnu comme organisateur
  else Certification invalide ou demande non autorisée
    S-->>A: Refuser la modification, le randonneur n'est pas reconnu comme organisateur
  end
  H->>S: Tenter d'enregistrer une certification
  S-->>H: Refuser la demande
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor A as Administrateur authentifié
  participant U as UpdateHikerImpl
  participant HF as HikerFacade
  participant I as IdentityFacade
  participant UAR as UserAccountRepository
  participant HR as HikerRepository
  participant HE as Hiker
  participant E as DomainEventEmitter

  A->>U: recordOrganizerCertification(dto)
  U->>HF: recordOrganizerCertification(dto, principalId)
  HF->>I: isAdministrator(principalId)
  I->>UAR: find(principalId)
  UAR-->>I: userAccount
  I-->>HF: rôle administrateur
  alt Acteur non administrateur ou certification invalide
    HF-->>U: Refus de la modification
    U-->>A: Échec, aucun statut d'organisateur accordé
  else Acteur autorisé et certification valide
    HF->>HR: find(dto.hikerId)
    HR-->>HF: hiker
    HF->>HE: recordCertification(dto)
    HF->>HR: save(hiker)
    HR-->>HF: hiker
    HF->>E: emit(OrganizerCertificationRecorded)
    HF-->>U: Succès
    U-->>A: Confirmer la certification et le niveau d'organisateur
  end
```

## sign_up_for_hike

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant S as CAR-HMS
  H->>S: Demander l'inscription à une randonnée
  alt Admissible et place disponible
    S-->>H: Confirmer l'inscription
    S-->>H: Envoyer un courriel de confirmation
  else Admissible mais randonnée complète et inscriptions ouvertes
    S-->>H: Confirmer l'ajout à la liste d'attente
    S-->>H: Envoyer un courriel de confirmation de liste d'attente
  else Déjà inscrit, adhésion inactive, niveau insuffisant ou inscriptions fermées
    S-->>H: Refuser, aucune inscription supplémentaire n'est créée
  end
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant U as SignUpForHikeImpl
  participant RF as HikeRegistrationFacade
  participant HR as HikerRepository
  participant HikeR as HikeRepository
  participant SR as SignUpRepository
  participant SF as SignUpFactory
  participant SU as SignUp
  participant Hike as Hike
  participant E as DomainEventEmitter
  participant N as NotificationFacade
  participant ES as EmailService

  H->>U: signUpForHike(dto)
  U->>RF: signUpForHike(dto, principalId)
  RF->>HR: find(dto.hikerId)
  HR-->>RF: hiker
  RF->>HikeR: find(dto.hikeId)
  HikeR-->>RF: hike
  RF->>SR: findByHike(dto.hikeId)
  SR-->>RF: inscriptions existantes
  Note right of RF: Vérifier le randonneur, son adhésion, sa compétence, le délai, l'état de la randonnée et les doublons.
  alt Non admissible, déjà inscrit ou inscriptions fermées
    RF-->>U: Refus, aucune nouvelle inscription
    U-->>H: Échec
  else Admissible
    alt Place disponible
      RF->>SF: createSignUp(dto, CONFIRMED)
      SF-->>RF: signup
      RF->>SR: save(signup)
      SR-->>RF: signup
      RF->>E: emit(SignUpCreated)
      opt Cette inscription prend la dernière place
        RF->>Hike: markAsFull()
        RF->>HikeR: save(hike)
        HikeR-->>RF: hike
        RF->>E: emit(HikeFilled)
      end
      RF->>N: sendConfirmationEmail(hiker.email)
      N->>N: Construire Email(hiker.email, message)
      N->>ES: send(email)
      ES-->>N: Envoi terminé
      N-->>RF: Courriel envoyé
      RF-->>U: Inscription confirmée
      U-->>H: Confirmer l'inscription
    else Aucune place, inscriptions toujours ouvertes
      RF->>SF: createSignUp(dto, WAITLISTED)
      SF-->>RF: signup
      RF->>SR: save(signup)
      SR-->>RF: signup
      RF->>E: emit(SignUpCreated)
      RF->>N: sendWaitlistConfirmationEmail(hiker.email)
      N->>N: Construire Email(hiker.email, message)
      N->>ES: send(email)
      ES-->>N: Envoi terminé
      N-->>RF: Courriel envoyé
      RF-->>U: Inscription sur liste d'attente
      U-->>H: Confirmer l'ajout à la liste d'attente
    end
  end
```

## cancel_sign_up

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant S as CAR-HMS
  H->>S: Annuler l'inscription à une randonnée
  alt Inscription CONFIRMED, randonnée FULL et aucun randonneur en attente
    S-->>H: Confirmer l'annulation et la réouverture de la randonnée
  else Inscription CONFIRMED, randonnée OPEN et aucun randonneur en attente
    S-->>H: Confirmer l'annulation et la libération de la place
  else Inscription confirmée annulable et liste d'attente non vide
    S-->>H: Confirmer l'annulation
    S-->>H: Confirmer la place au premier randonneur en attente et le notifier
  else Inscription en attente annulable
    S-->>H: Confirmer l'annulation et le retrait de la liste d'attente
  else Aucune inscription annulable ou délai dépassé
    S-->>H: Refuser l'annulation
  end
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant U as CancelSignUpImpl
  participant RF as HikeRegistrationFacade
  participant HikeR as HikeRepository
  participant SR as SignUpRepository
  participant HR as HikerRepository
  participant SU as SignUp
  participant Hike as Hike
  participant E as DomainEventEmitter
  participant N as NotificationFacade
  participant ES as EmailService

  H->>U: cancelSignUp(dto)
  U->>RF: cancelSignUp(dto, principalId)
  RF->>HikeR: find(dto.hikeId)
  HikeR-->>RF: hike
  RF->>SR: findByHike(dto.hikeId)
  SR-->>RF: inscriptions de la randonnée
  Note right of RF: Vérifier le randonneur et que la date limite n'est pas passée.
  alt Aucune inscription CONFIRMED ou WAITLISTED correspondante, ou délai dépassé
    RF-->>U: Refus de l'annulation
    U-->>H: Échec
  else Inscription annulable
    RF->>SU: cancel()
    RF->>SR: save(signup)
    SR-->>RF: signup annulé
    RF->>E: emit(SignUpCancelled)
    alt L'inscription annulée était CONFIRMED et une liste d'attente existe
      RF->>SU: confirm() sur la première inscription WAITLISTED
      RF->>SR: save(inscription promue)
      SR-->>RF: inscription confirmée
      RF->>E: emit(SignUpConfirmed)
      RF->>HR: find(hikerId de l'inscription promue)
      HR-->>RF: hiker promu
      RF->>N: sendConfirmationEmail(hiker promu.email)
      N->>N: Construire Email(hiker promu.email, message)
      N->>ES: send(email)
      ES-->>N: Envoi terminé
      N-->>RF: Courriel envoyé
    else L'inscription annulée était CONFIRMED, la liste d'attente est vide et la randonnée est FULL
      RF->>Hike: reopen()
      RF->>HikeR: save(hike)
      HikeR-->>RF: hike rouverte
      RF->>E: emit(HikeReopened)
    else L'inscription annulée était CONFIRMED, la liste d'attente est vide et la randonnée est OPEN
      Note right of RF: La randonnée reste ouverte, aucun changement d'état ni événement HikeReopened.
    else L'inscription annulée était WAITLISTED
      Note right of RF: Aucun transfert de place. L'inscription est retirée de la liste d'attente.
    end
    RF-->>U: Annulation confirmée
    U-->>H: Confirmer l'annulation
  end
```

## create_hike

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor O as Organisateur authentifié
  participant S as CAR-HMS
  O->>S: Soumettre les informations de la randonnée
  alt Informations valides
    S-->>O: Confirmer la randonnée créée et ouverte, avec la difficulté du sentier
  else Sentier absent des données de la CCN, date hors saison, date limite trop tôt, certification expirée ou niveau trop bas
    S-->>O: Refuser la création, aucune randonnée n'est créée
  end
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor O as Organisateur authentifié
  participant U as CreateHikeImpl
  participant MF as HikeManagementFacade
  participant TR as TrailRepository
  participant HR as HikerRepository
  participant HFct as HikeFactory
  participant HikeR as HikeRepository
  participant E as DomainEventEmitter

  O->>U: createHike(dto)
  U->>MF: createHike(dto)
  MF->>TR: findByName(dto.trailName)
  TR-->>MF: trail
  MF->>HR: find(dto.organizerId)
  HR-->>MF: organizer
  Note right of MF: Vérifier les champs, le sentier (randonnée permise), la saison, la date limite, la certification et le niveau de l'organisateur.
  alt Sentier introuvable ou informations invalides
    MF-->>U: Refus de la création
    U-->>O: Échec, aucune randonnée créée
  else Informations valides
    MF->>HFct: createHike(dto, trail.id, trail.difficulty, organizer.userId)
    HFct-->>MF: hike
    Note right of HFct: La randonnée est OPEN. Son premier StatusChange garde le userId de l'organisateur.
    MF->>HikeR: save(hike)
    HikeR-->>MF: hike
    MF->>E: emit(HikeCreated)
    MF-->>U: hikeId
    U-->>O: Confirmer la création
  end
```

## cancel_hike

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor O as Organisateur ou administrateur authentifié
  participant S as CAR-HMS
  actor R as Randonneur inscrit
  O->>S: Annuler une randonnée avec un motif
  alt Organisateur de la randonnée ou administrateur, randonnée pas commencée et motif donné
    S-->>O: Confirmer l'annulation de la randonnée et de ses inscriptions
    S-->>R: Courriel d'annulation avec le motif
  else Autre utilisateur, randonnée déjà annulée ou commencée, ou motif vide
    S-->>O: Refuser l'annulation, la randonnée ne change pas
  end
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor O as Organisateur ou administrateur authentifié
  participant U as CancelHikeImpl
  participant MF as HikeManagementFacade
  participant HikeR as HikeRepository
  participant HR as HikerRepository
  participant I as IdentityFacade
  participant UAR as UserAccountRepository
  participant Hike as Hike
  participant SR as SignUpRepository
  participant SU as SignUp
  participant E as DomainEventEmitter
  participant N as NotificationFacade
  participant ES as EmailService

  O->>U: cancelHike(dto)
  U->>MF: cancelHike(dto)
  MF->>HikeR: find(dto.hikeId)
  HikeR-->>MF: hike
  MF->>HR: find(hike.organizerId)
  HR-->>MF: organizer
  opt dto.userId n'est pas organizer.userId
    MF->>I: isAdministrator(dto.userId)
    I->>UAR: find(dto.userId)
    UAR-->>I: userAccount
    I-->>MF: rôle administrateur ou non
  end
  Note right of MF: Vérifier le motif, que la randonnée n'est pas déjà annulée et qu'elle n'a pas commencé.
  alt Ni organisateur ni administrateur, randonnée déjà annulée ou commencée, ou motif vide
    MF-->>U: Refus de l'annulation
    U-->>O: Échec, randonnée inchangée
  else Annulation permise
    MF->>Hike: cancel(dto.reason, dto.userId)
    MF->>HikeR: save(hike)
    HikeR-->>MF: hike
    MF->>E: emit(HikeCancelled)
    MF->>SR: findByHike(dto.hikeId)
    SR-->>MF: inscriptions de la randonnée
    loop Chaque inscription CONFIRMED ou WAITLISTED
      MF->>SU: cancel()
      MF->>SR: save(signup)
      SR-->>MF: signup
      MF->>E: emit(SignUpCancelled)
      MF->>HR: find(signup.hikerId)
      HR-->>MF: hiker
      MF->>N: sendCancellationEmail(hiker.email, dto.reason)
      N->>N: Construire Email(hiker.email, message)
      N->>ES: send(email)
      ES-->>N: Envoi terminé
      N-->>MF: Courriel envoyé
    end
    MF-->>U: Succès
    U-->>O: Confirmer l'annulation
  end
```

## close_hike

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor M as Minuterie
  participant S as CAR-HMS
  M->>S: Fermer une randonnée
  alt Randonnée ouverte ou complète et date limite atteinte
    S-->>M: Randonnée fermée, le système est noté comme auteur
  else Date limite pas atteinte
    S-->>M: Refus, la randonnée reste ouverte
  end
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor M as Minuterie
  participant U as CloseHikeImpl
  participant MF as HikeManagementFacade
  participant HikeR as HikeRepository
  participant Hike as Hike
  participant E as DomainEventEmitter

  M->>U: closeHike(dto)
  U->>MF: closeHike(dto)
  MF->>HikeR: find(dto.hikeId)
  HikeR-->>MF: hike
  Note right of MF: Vérifier que la randonnée est OPEN ou FULL et que la date limite est atteinte.
  alt Pas OPEN ni FULL, ou date limite pas atteinte
    MF-->>U: Refus, randonnée inchangée
    U-->>M: Échec
  else Fermeture permise
    MF->>Hike: close()
    Note right of Hike: performedBy est vide, c'est le système qui ferme.
    MF->>HikeR: save(hike)
    HikeR-->>MF: hike
    MF->>E: emit(HikeClosed)
    MF-->>U: Succès
    U-->>M: Randonnée fermée
  end
```

## send_hike_reminder

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor M as Minuterie
  participant S as CAR-HMS
  participant W as Service météorologique
  actor R as Randonneur confirmé
  M->>S: Envoyer le rappel d'une randonnée qui a lieu demain
  S->>W: Demander les prévisions au point de départ pour la date de la randonnée
  alt Prévisions reçues
    W-->>S: Pluie ou neige prévue, ou non
  else Le service ne répond pas
    Note right of S: Pas d'avertissement météo
  end
  S-->>R: Courriel de rappel (date, heure, sentier, point de départ), avec un avertissement si pluie ou neige
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor M as Minuterie
  participant U as SendHikeReminderImpl
  participant MF as HikeManagementFacade
  participant HikeR as HikeRepository
  participant TR as TrailRepository
  participant W as WeatherFacade
  participant WS as WeatherService
  participant SR as SignUpRepository
  participant HR as HikerRepository
  participant N as NotificationFacade
  participant ES as EmailService

  M->>U: sendHikeReminder(dto)
  U->>MF: sendHikeReminder(dto)
  MF->>HikeR: find(dto.hikeId)
  HikeR-->>MF: hike
  Note right of MF: Vérifier que la randonnée a lieu demain et qu'elle n'est pas annulée.
  alt Randonnée pas demain ou annulée
    MF-->>U: Refus, aucun rappel
    U-->>M: Échec
  else Rappel permis
    MF->>TR: find(hike.trailId)
    TR-->>MF: trail
    MF->>W: getForecast(trail.startPoint, date de la randonnée)
    W->>WS: getForecast(trail.startPoint, date)
    WS-->>W: forecast, ou rien si le service ne répond pas
    W-->>MF: forecast
    MF->>SR: findByHike(dto.hikeId)
    SR-->>MF: inscriptions de la randonnée
    loop Chaque inscription CONFIRMED
      MF->>HR: find(signup.hikerId)
      HR-->>MF: hiker
      MF->>N: sendReminderEmail(hiker.email, hike, trail, weatherWarning)
      Note right of N: weatherWarning est vrai si pluie ou neige est prévue. Sans prévision, il est faux.
      N->>N: Construire Email(hiker.email, message)
      N->>ES: send(email)
      ES-->>N: Envoi terminé
      N-->>MF: Courriel envoyé
    end
    MF-->>U: Succès
    U-->>M: Rappels envoyés
  end
```

## browse_hikes

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor V as Visiteur
  participant S as CAR-HMS
  V->>S: Consulter les randonnées, avec ou sans critère (nom du sentier, date, difficulté)
  S-->>V: Afficher les randonnées ouvertes et complètes qui répondent aux critères, triées par date, avec leurs informations et leurs places restantes
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor V as Visiteur
  participant U as BrowseHikesImpl
  participant MF as HikeManagementFacade
  participant HikeR as HikeRepository
  participant TR as TrailRepository
  participant HR as HikerRepository
  participant SR as SignUpRepository

  V->>U: browseHikes(dto)
  U->>MF: browseHikes(dto)
  MF->>HikeR: findAll()
  HikeR-->>MF: randonnées
  opt dto.trailName donné
    MF->>TR: findByName(dto.trailName)
    TR-->>MF: trail
  end
  Note right of MF: Garder les randonnées OPEN ou FULL qui répondent aux critères (sentier, date, difficulté), triées par date.
  loop Chaque randonnée gardée
    MF->>TR: find(hike.trailId)
    TR-->>MF: trail
    MF->>HR: find(hike.organizerId)
    HR-->>MF: organizer
    MF->>SR: findByHike(hike.id)
    SR-->>MF: inscriptions
    Note right of MF: places restantes = capacité moins inscriptions CONFIRMED
  end
  MF-->>U: liste de HikeDto
  U-->>V: Afficher les randonnées
```

## browse_hikes_for_hiker

### Niveau 1

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant S as CAR-HMS
  H->>S: Consulter les randonnées pour son niveau d'habileté
  S-->>H: Afficher les randonnées ouvertes et complètes dont la difficulté est au plus un niveau au-dessus du sien, avec leurs informations et leurs places restantes
```

### Niveau 2

```mermaid
sequenceDiagram
  autonumber
  actor H as Randonneur authentifié
  participant U as BrowseHikesImpl
  participant MF as HikeManagementFacade
  participant HR as HikerRepository
  participant HikeR as HikeRepository
  participant TR as TrailRepository
  participant SR as SignUpRepository

  H->>U: browseHikesForHiker(dto)
  U->>MF: browseHikesForHiker(dto)
  MF->>HR: find(dto.hikerId)
  HR-->>MF: hiker
  alt Randonneur introuvable
    MF-->>U: Refus
    U-->>H: Échec
  else Randonneur trouvé
    MF->>HikeR: findAll()
    HikeR-->>MF: randonnées
    Note right of MF: Garder les randonnées OPEN ou FULL dont la difficulté est au plus un niveau au-dessus de hiker.skillLevel, triées par date.
    loop Chaque randonnée gardée
      MF->>TR: find(hike.trailId)
      TR-->>MF: trail
      MF->>HR: find(hike.organizerId)
      HR-->>MF: organizer
      MF->>SR: findByHike(hike.id)
      SR-->>MF: inscriptions
      Note right of MF: places restantes = capacité moins inscriptions CONFIRMED
    end
    MF-->>U: liste de HikeDto
    U-->>H: Afficher les randonnées
  end
```

## Déclaration d'utilisation de l'IA générative

On a utilisé Claude Code 2.1.340 (Claude Opus 5.5) pour créer les fichiers de départ du code à partir de nos diagrammes et aider à écrire les steps Cucumber. On a vérifié le code en le comparant à nos diagrammes.

## Références

- Exigences CAR-Req-01
- Rapport du livrable 1
- auction-system-tutorials, branche uc_realization
