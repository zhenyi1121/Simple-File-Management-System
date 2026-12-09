# Note Manager

[Open the live Note Manager app](https://simple-file-management-system.onrender.com/)

A small app for writing, editing, searching, and deleting text notes. Sign up or log in to open your notebook. Search by title or content and sort by title or update time. Click a note to edit it. Deleting a note requires confirmation. The theme follows the device preference on first use and remembers your choice in this browser.

## Project layout

- `frontend/src/App.vue` is the main notes page.
- `frontend/src/components/` is for the note list, editor, and delete dialog.
- `frontend/src/api/` is for calls to the notes API.
- `frontend/src/assets/` holds the shared styles.
- `backend/src/main/java/notemanager/note/` contains the REST controller, request validation, note entity, and repository.
- `backend/src/main/resources/` contains the application settings.
- `backend/src/test/` contains backend tests and their H2 configuration.

## Local development

Use a JDK supporting Java 21 and a current Node.js LTS with npm. The repository includes the Maven Wrapper. From the repository root, open two PowerShell terminals.

**Terminal 1 — Spring Boot**

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Set `JAVA_HOME` to your JDK directory if the wrapper cannot locate Java. The local backend listens on port 8081. When launched from this directory it stores H2 files under `backend/data/`. Tests use an independent in-memory database.

**Terminal 2 — Vue**

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

Open the local URL printed by Vite (usually [localhost:5173](http://localhost:5173)). Vite forwards requests under `/api` to Spring Boot. Use Ctrl+C in each terminal to stop development servers.

## Verification

Run `.\mvnw.cmd test` from `backend/` to check application startup, CRUD, and blank-title validation. Run `npm.cmd run build` from `frontend/` to compile Vue and Tailwind.

## Docker

From the project root with Docker running:

```powershell
docker build -t note-manager .
docker run --rm -p 8080:8080 -v note-manager-data:/app/data note-manager
```

Open [localhost:8080](http://localhost:8080). The image serves Vue and Spring Boot together. The named volume retains H2 files across container replacements.

For hosted deployment, build the root Dockerfile, mount a persistent disk at `/app/data`, and run one instance. The server reads the host's `PORT` variable and defaults to 8080. Each account has a private notebook. Notes saved before accounts were introduced are preserved and hidden from accounts.

## Development Process

- **Persistence choice.** The prompt asked to “choose the easy config since the system due one 9 Dec”. The AI proposed file-based H2 with Spring Data JPA. The setup uses a file for development and a separate in-memory database for tests so running tests cannot alter saved notes.
- **Frontend setup.** The prompt specified “for the UI i more prefer tailwind CSS”. The AI proposed Tailwind with Vue transitions and generated a Vite scaffold. The initial page uses Tailwind utilities, and the production build was run to verify the Vue and CSS toolchain before implementing the editor.
- **Theme switch.** The prompt asked for a “minimal and responsive” UI that would “allow to switch light/dark theme”. The AI added a toggle and saved the preference in browser storage. A Chrome check at a 375-pixel viewport verified that the page fit horizontally and that the selected theme survived a reload.

