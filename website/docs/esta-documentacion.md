---
sidebar_position: 6
---

# Esta documentación (Docusaurus)

Este sitio está generado con **Docusaurus** en la carpeta `website/` del mismo repositorio.

## Modo desarrollo

Abre **otra terminal** (la API puede seguir en `mvn spring-boot:run`):

```bash
cd website
npm install
npm start
```

En desarrollo, el sitio se sirve en **http://localhost:3000** más el `baseUrl` del proyecto (por defecto **`http://localhost:3000/telegram-agent-ui-phase3/`**), igual que en GitHub Pages.

## Build de producción

```bash
cd website
npm run build
```

Los archivos estáticos quedan en `website/build/`. Para previsualizarlos:

```bash
npm run serve
```

## Diagramas (Mermaid)

Ya está configurado **`@docusaurus/theme-mermaid`**. En cualquier `.md` / `.mdx` del directorio `docs/` puedes incluir bloques así:

````markdown
```mermaid
flowchart LR
  A --> B
```
````

Al guardar, `npm start` recarga y el diagrama se renderiza en la página.

## Contenido

- Los artículos están en `website/docs/` (Markdown / MDX).
- La barra lateral se define en `website/sidebars.ts`.
- La portada está en `website/src/pages/index.tsx`.

## GitHub Pages (CI)

En la raíz del repositorio hay un workflow **Deploy Docusaurus to GitHub Pages** (`.github/workflows/deploy-docusaurus.yml`) que, al hacer push a `main` o `master`, ejecuta `npm ci` y `npm run build` en `website/`, sube `website/build` como artefacto de Pages y publica con **GitHub Actions**.

En GitHub: **Settings → Pages → Build and deployment → Source: GitHub Actions**. La URL pública queda como `https://<tu-usuario>.github.io/<nombre-del-repo>/` (el `baseUrl` se toma del nombre del repositorio en el build de Actions).

:::success Listo

Si `npm run build` termina sin errores, la documentación está lista para publicarse en GitHub Pages, Netlify u otro hosting estático.

:::
