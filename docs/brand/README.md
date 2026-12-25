# Collabio brand assets

![Collabio logo](logo.svg)

The project was called Co-Hobby until the final release. The mark is a **C** and an **O** linked
together: two hobbyists' circles that overlap, with the shared interest as the dot between them. It
is also the "Co" of the name, so the full logo is the mark followed by "llabio".

## Files

| File | Use |
|---|---|
| [`logo.svg`](logo.svg), [`png/logo.png`](png/logo.png) | Full logo on light backgrounds (web app header, README, slides) |
| [`logo-on-dark.svg`](logo-on-dark.svg), [`png/logo-on-dark.png`](png/logo-on-dark.png) | Full logo on dark backgrounds |
| [`logo-one-colour.svg`](logo-one-colour.svg), [`png/logo-one-colour.png`](png/logo-one-colour.png) | Full logo in one colour, for print |
| [`mark.svg`](mark.svg), [`png/mark.png`](png/mark.png) | Mark alone on light backgrounds, where the name is already shown |
| [`mark-on-dark.svg`](mark-on-dark.svg), [`png/mark-on-dark.png`](png/mark-on-dark.png) | Mark alone on dark backgrounds |
| [`app-icon.svg`](app-icon.svg), [`png/app-icon-512.png`](png/app-icon-512.png) | App icon |
| [`favicon.svg`](favicon.svg), [`png/favicon-32.png`](png/favicon-32.png) | Browser tab |

The PNG files have transparent backgrounds. The web app has its own copies of the logo
(`frontend/src/assets/logo.svg`), the favicon and the touch icon (`frontend/public/`); update them
when a file here changes.

## Colours

| Name | Hex | Used for |
|---|---|---|
| Orange | `#FF6A3D` | The C |
| Green | `#12A37A` | The O on light backgrounds |
| Light green | `#2FC798` | The O on dark backgrounds |
| Yellow | `#FDB71C` | The dot in the mark and on the i |
| Deep green | `#14332B` | "llabio" on light backgrounds, icon background |
| Cream | `#FFF4E8` | "llabio" on dark backgrounds |

These are the logo's colours. The screens keep the palette of the Figma prototypes (blue `#3C73BD`,
ochre `#B8742A`, `frontend/src/styles/app.css`).

## Typeface

"llabio" is drawn with strokes as thick as the rings and round ends, so the logo needs no font. The
web app's text uses the system font stack.

## Rules

- Keep free space around the logo of at least half the height of the mark.
- Smallest width: 110 px for the full logo, 16 px for the favicon.
- Use the on-dark files on dark backgrounds.
- Do not recolour, stretch, rotate or add effects, and do not retype "llabio" in a font.
