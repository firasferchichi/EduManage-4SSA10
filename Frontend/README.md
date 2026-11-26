# EduManage — Frontend Angular (partie enseignant)

Écrans : liste des enseignants (recherche, filtres, statistiques), création / modification,
fiche détaillée (disponibilités hebdomadaires + absences) et gestion des départements.
Design 100 % CSS (`src/styles.scss`), aucune librairie UI à installer.

## Installation

1. Générer le projet Angular dans `Frontend/` (une seule fois) :

   ```bash
   cd Frontend
   npx @angular/cli new edumanage-front --style=scss --routing --ssr=false --skip-git --directory .
   ```

2. Copier les fichiers fournis **par-dessus** ceux générés :
   - `src/main.ts`, `src/index.html`, `src/styles.scss`
   - tout le dossier `src/app/`
   - `proxy.conf.json` à la racine de `Frontend/`

3. Supprimer les fichiers générés qui ne servent plus dans `src/app/`
   (selon la version : `app.ts`, `app.html`, `app.css`/`app.scss`, `app.spec.ts`,
   ou `app.component.html`, `app.component.scss`, `app.component.spec.ts`).
   Il ne doit rester que `app.component.ts`, `app.config.ts`, `app.routes.ts` et les dossiers `core/`, `shared/`, `features/`.

4. Lancer (Gateway sur 8080 + service enseignant démarrés) :

   ```bash
   npx ng serve --proxy-config proxy.conf.json
   ```

   Ouvrir http://localhost:4200

Le proxy envoie `/api/**` vers la Gateway (http://localhost:8080) : pas de souci de CORS en développement.

## Structure

```
src/app/
├── app.component.ts          shell : barre latérale + barre supérieure
├── app.config.ts             router, HttpClient, intercepteur, locale fr
├── app.routes.ts             routes (lazy loading)
├── core/
│   ├── api.config.ts
│   ├── models/enseignant.models.ts
│   ├── interceptors/error.interceptor.ts
│   └── services/             enseignant, departement, toast, confirm
├── shared/                   icône SVG, avatar, toasts, boîte de confirmation
└── features/
    ├── enseignants/          liste, formulaire, fiche détaillée
    └── departements/         liste + modal
```

## Routes

| URL | Écran |
|---|---|
| /enseignants | Liste |
| /enseignants/nouveau | Création |
| /enseignants/:id | Fiche (disponibilités, absences) |
| /enseignants/:id/modifier | Modification |
| /departements | Départements |
