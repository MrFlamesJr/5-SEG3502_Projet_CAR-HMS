# Diagrammes de séquence

Le L1 montre les échanges entre l'acteur et le système. Le L2 montre les appels entre façades, dépôts, fabriques et objets du domaine.

Pour les cas authentifiés, l'identité vient de la session et n'est pas dans le DTO.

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
  alt Inscription annulable et aucun randonneur en attente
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
    else L'inscription annulée était CONFIRMED et la liste d'attente est vide
      RF->>Hike: reopen()
      RF->>HikeR: save(hike)
      HikeR-->>RF: hike rouverte
      RF->>E: emit(HikeReopened)
    else L'inscription annulée était WAITLISTED
      Note right of RF: Aucun transfert de place. L'inscription est retirée de la liste d'attente.
    end
    RF-->>U: Annulation confirmée
    U-->>H: Confirmer l'annulation
  end
```
