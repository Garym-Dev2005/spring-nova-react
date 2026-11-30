# Spring Nova web

The web frontend for the Spring Boot API in [`../api`](../api).

- React Router v8 in framework mode, as a **single-page app** (`ssr: false`): there is no server-side rendering and no Node server at runtime
- React 19, Redux Toolkit, Tailwind CSS 4, TypeScript and Vite 8

So far it is a skeleton: one page with an example Redux counter, and no API calls yet.

## Getting started

Run these inside the devcontainer (`devc-up`, or `devc-enter` if it is already running), from `web/`:

```bash
npm ci
npm run dev
```

The app is at <http://localhost:5173>.

For `/api` calls to work, start the API in a second shell:

```bash
cd api
./gradlew bootRun
```

## Scripts

| Command                | What it does                                                    |
| ---------------------- | --------------------------------------------------------------- |
| `npm run dev`          | Dev server with hot module replacement on port 5173             |
| `npm run build`        | Build the static site into `build/client/`                      |
| `npm start`            | Preview the built site on port 5173 (run `npm run build` first) |
| `npm run typecheck`    | Generate route types, then run `tsc`                            |
| `npm run format`       | Format with Prettier, including Tailwind class sorting          |
| `npm run format:check` | Report formatting problems without changing files               |

From the repository root, `format-code web` runs the same formatting. It also runs as a pre-commit hook.

## Project layout

```
app/
├── root.tsx        # HTML shell, store provider and error boundary
├── routes.ts       # Route configuration
├── routes/         # Route modules
├── store/          # Redux store, slices and typed hooks
└── app.css         # Tailwind entry point and theme
```

- Add new routes to `app/routes.ts`.
- Import from `app/` with the `~/` alias, for example `~/store/hooks`.
- Use `useAppSelector` and `useAppDispatch` from `~/store/hooks`, not the untyped React Redux hooks.

## Calling the API

Use relative URLs such as `/api/...`. The dev and preview servers proxy them to `localhost:8080` (see `vite.config.ts`), so no CORS setup is needed.

- Every endpoint except `POST /api/auth/login`, `/actuator/health` and the API docs needs a bearer token.
- Responses are HAL, and lists are cursor-paged. Follow the `next` and `prev` links instead of building URLs. The proxy passes the browser's `Host` header through, so those links point back at the web server.

## Deployment

`npm run build` writes static files to `build/client/`, which any static host can serve. The host must:

- serve `index.html` for paths that don't match a file, so that client-side routes work on reload
- route `/api/*` to the Spring Boot API on the same origin, keeping the original `Host` header
