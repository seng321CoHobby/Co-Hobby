# Collabio brand assets

![Collabio logo](logo.svg)

The project was called Co-Hobby until the final release. The mark is a **C** and an **O** linked
together: two hobbyists' circles that overlap, with the shared interest as the dot between them. It
is also the "Co" of the name, so the full logo is the mark followed by "llabio".

## Files

| File | Use |
|---|---|
| [`logo.svg`](logo.svg), [`png/logo.png`](png/logo.png) | Full logo on light backgrounds (README, slides) |
| [`logo-on-dark.svg`](logo-on-dark.svg), [`png/logo-on-dark.png`](png/logo-on-dark.png) | Full logo on dark backgrounds (web app header) |
| [`logo-one-colour.svg`](logo-one-colour.svg), [`png/logo-one-colour.png`](png/logo-one-colour.png) | Full logo in one colour, for print |
| [`mark.svg`](mark.svg), [`png/mark.png`](png/mark.png) | Mark alone on light backgrounds, where the name is already shown |
| [`mark-on-dark.svg`](mark-on-dark.svg), [`png/mark-on-dark.png`](png/mark-on-dark.png) | Mark alone on dark backgrounds |
| [`app-icon.svg`](app-icon.svg), [`png/app-icon-512.png`](png/app-icon-512.png) | App icon |
| [`favicon.svg`](favicon.svg), [`png/favicon-32.png`](png/favicon-32.png) | Browser tab |

The PNG files have transparent backgrounds. The web app has its own copies of the logo
(`frontend/src/assets/logo-on-dark.svg`), the favicon and the touch icon (`frontend/public/`); update them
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

These are the logo's colours. The screens use the palette below, defined in
`frontend/src/styles/app.css`. It replaces the blue and ochre of the Figma prototypes.

| Hex | Used for |
|---|---|
| `#123B36` | Header, headings, text |
| `#357A6C` | Main buttons, links, finished steps |
| `#A9CDB8` | Panels, current tab |
| `#E4EEEA` | Page background |
| `#FF6A3D` | Line under the header, Register button, open roles |

The main button is a darker shade of the palette's `#3E8E7E`, because white text on `#3E8E7E` has a
contrast of 3.9:1, below the 4.5:1 of WCAG 2.2 AA.

## Typeface

"llabio" is drawn with strokes as thick as the rings and round ends, so the logo needs no font. The
web app uses Outfit for headings and Figtree for text; both are open fonts (OFL) bundled with the app.

## Rules

- Keep free space around the logo of at least half the height of the mark.
- Smallest width: 110 px for the full logo, 16 px for the favicon.
- Use the on-dark files on dark backgrounds.
- Do not recolour, stretch, rotate or add effects, and do not retype "llabio" in a font.
