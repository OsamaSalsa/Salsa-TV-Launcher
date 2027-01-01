# Salsa TV Wallpapers Media

All app wallpapers, thumbnails, and metadata used by the Salsa TV Launcher slideshow, wallpaper gallery, Kids Mode suggestions, and Prayer Times background selector are stored here.

## Structure

- `catalog.json` — Metadata manifest for every wallpaper (`id`, `category`, `title`, optional `titleAr`, `author`, `file`, `thumb`).
- `images/<category>/<id>.webp` — Full-resolution WebP wallpaper images (max 1920px wide).
- `thumbs/<category>/<id>.webp` — Preview thumbnail WebP images (max 400px wide).

## Updating Titles or Photographer Credits

Edit `title`, `titleAr`, or `author` directly inside `catalog.json`. The launcher fetches `catalog.json` automatically from GitHub and displays the title and author under the clock during the slideshow screensaver without requiring an app update.
