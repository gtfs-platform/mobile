# Mockup tool

Decided on 2026-12-05 (gtfs-platform/mobile#3, measured in gtfs-platform/mobile#6).

## Decision

Mockups are drawn in **Penpot**, by the agent through Penpot's MCP server, in the team `gtfs-platform`, project `mobile`. One screen is one page; the states of a screen sit side by side as boards; tokens and components live in the file.

## How it was measured

The same screen, live departures from a stop, was drawn in both tools on the same day: five states (live with a late, an early and a cancelled departure; scheduled only; no departures; loading; error), the same tokens (17 colours, spacing, radii, font sizes), a shared departure row, and real data from Łódź (stop 0573 "Piotrkowska Centrum", the lines and times the backend returned). The live statuses are invented: the API does not carry them yet. The look is a neutral placeholder; the visual direction is gtfs-platform/mobile#4.

| | Penpot (MCP server) | Claude Design (Design canvas) |
|---|---|---|
| Result | five boards, four components, 30 tokens | five artboards, one shared component, one token stylesheet |
| Can the agent see what it drew | yes: `export_shape` returns a PNG of a board, so each state was looked at and checked before it was shown | no: nothing in the session renders the canvas, so the result was published unseen |
| Images for issues and pull requests | exported by the agent (the five below) | only by the user, from the page's export menu |
| Time | about 22 minutes, 15 of them waiting | about 10 minutes |
| Reliability | 4 of 13 drawing calls passed the 120 s limit; each time the drawing had finished, but the tab then did not answer for 5 to 8 minutes | 7 publishes, none failed |
| Tokens | native design tokens bound to shapes, exportable as JSON. Changing a token's value through the API did not repaint the shapes bound to it (tried twice) | CSS custom properties in one stylesheet, a convention of ours, not a feature; changing a value is one edit |
| Components | a change to a main component reached all seven nested copies at once | a shared file imported by the artboards |
| What it needs | the user's browser with the Penpot tab open and connected | nothing on the user's side |
| Cost and status | free plan, open source | part of the Claude plan, research preview |
| Hand edits by the user | a full design tool | text and properties on the canvas |

![Live](images/mockup-tool/penpot-1-live.png) ![Scheduled only](images/mockup-tool/penpot-2-scheduled-only.png) ![No departures](images/mockup-tool/penpot-3-no-departures.png) ![Loading](images/mockup-tool/penpot-4-loading.png) ![Error](images/mockup-tool/penpot-5-error.png)

## Why Penpot

- The way of working rests on the agent checking its own output before the user sees it, and on the mockup image standing next to the screenshot of the built screen in the pull request. Penpot gives the agent that image; Claude Design, in this setup, does not.
- Tokens are a real, exportable part of the file, so the Compose theme and the mockups can come from the same values.
- It does not depend on a research preview or on the Claude plan, and the user can correct a mockup by hand.

What it costs: a mockup can be drawn only while the user's Penpot tab is open, and drawing is slow. Mockups are approved by the user anyway, so design Tasks are done with the user present. Scripts sent to Penpot are kept small (one state per call), which stayed inside the time limit.

## Rejected

- **Claude Design:** faster and needs no open tab, but the agent works blind and cannot attach images on its own. Worth measuring again if the session gets a way to render the canvas.
- **Figma:** the free plan allows 20 MCP calls a month.
- **Google Stitch:** outputs HTML, and its MCP works only through an unofficial bridge.

## Not verified

- How the Claude Design canvas actually renders: the agent could not look at it, and the comparison of visual quality is therefore missing.
- Whether a token value changed in Penpot's own UI repaints bound shapes; through the API it did not.
- Exporting the tokens as JSON and generating the Compose theme from them.
