# Secret Santa frontend

React + TypeScript, built with Vite and styled with Tailwind CSS.

```sh
npm install
npm run dev
```

Open http://localhost:5173. Start the Spring Boot backend on port 8080;
Vite proxies `/api` requests to it during development.

- `npm run lint`: lint source files
- `npm run format`: format frontend files with Prettier
- `npm run format:check`: check formatting without changing files
- `npm run build`: type-check and create the production build in `dist`
- `npm run preview`: preview the production build (does not provide the development API proxy)

See the [project README](../README.md) for backend startup and deployment notes.

### Editor setup

In IntelliJ IDEA or WebStorm, enable the **JavaScript and TypeScript** and
**Prettier** plugins under Settings → Plugins. Under Settings → Languages &
Frameworks → JavaScript → Prettier, choose **Automatic Prettier configuration**
and enable **Run on save** and **Run on 'Reformat Code' action**. If selecting
the package manually, use `frontend/node_modules/prettier` from the repository root.

TSX files should be recognized as **TypeScript JSX**. If they appear as plain
text, check Settings → Editor → File Types for an incorrect `*.tsx` association.
