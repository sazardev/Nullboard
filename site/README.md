# Web de Nullboard

Landing estática de una sola página (`index.html`), sin build. Pensada para Cloudflare Pages.

## Desplegar en Cloudflare Pages

### Opción A · desde el panel (recomendada)
1. Cloudflare Dashboard → **Workers & Pages** → **Create** → **Pages** → **Connect to Git**.
2. Selecciona `sazardev/Nullboard`.
3. Build command: *(vacío)* · Build output directory: `site`.
4. Deploy. Luego **Custom domains** → añade tu dominio (DNS en Cloudflare).

### Opción B · con Wrangler
```bash
npx wrangler pages deploy site --project-name nullboard
```
Después, en el panel, asocia tu dominio en **Custom domains**.

## Local
```bash
python3 -m http.server -d site 8080
```
