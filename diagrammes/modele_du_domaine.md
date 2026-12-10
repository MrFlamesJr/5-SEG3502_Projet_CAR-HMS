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

Une valeur `performedBy` vide indique que le changement d'état est effectué par le système (fermeture, randonnée complète ou réouverture).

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
