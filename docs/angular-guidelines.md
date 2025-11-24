# Angular bonnes pratiques

## Structure

Structure par fonctionnalités :

```
src/
└─ app/
   ├── core/
   │   └── auth/
   │       ├── auth-store.ts
   │       ├── login.ts
   │       └── register.ts
   ├── features/
   │   ├── users/
   │   │   ├── user-profile.ts
   │   │   ├── user-api.ts
   │   │   └── user-settings.ts
   │   └── tickets/
   │       └──...
   ├── shared/
   │   └── components/
```

## Convention de nommage

Utiliser des noms courts et explicites.

### Fichiers

- **kebab-case** : `user-card.ts`.
- À partir de Angular 20, les fichiers n'ont plus de suffixes `.component.ts`, `.service.ts` :

  - **composants** : ~~`user-card.component.ts`~~ --> `user-card.ts`
  - **services** : ~~`tickets.service.ts`~~ --> `tickets.ts`

- Pour les autres types de fichiers :

  - **guards** : `auth-guard.ts`
  - **resolvers** : `orders-resolver.ts`
  - **interceptors** : `auth-interceptor.ts`
  - **tests** : `user-card.spec.ts`
  - **routes** : `orders-routes.ts`

### Classes, Interfaces, Enums, Type

- **PascalCase** : `User`, `UserCard`, `UserType`

### Variables

- **camelCase** : `userAge`, `isActive`

### Constantes

- **SCREMAING_SNAKE_CASE** : `MAX_NB_CONSTRAINTS`
