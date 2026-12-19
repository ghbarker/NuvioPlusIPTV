# Right leaves the final Sports card and rapid browsing updates the banner on every stop

Android TV, development revision 7e76e57bb. The exact destination depends on which focusable controls are above or beside the row.

## Reproduce

1. In My Sports, navigate to a short row with another control diagonally above its last game.
2. Select the last game and tap Right once. The Classic key handler used to block only repeats. A fresh press could leave the row. The same jump was reported on Sports rows with header controls.
3. Move rapidly across multiple games in Modern My Sports or All Events. The old banner selected each game immediately, even while the standings were still waiting.

## Expected

Right should keep the final game selected until another direction is chosen or the schedule gains another card. The focus outline should move immediately. Artwork and standings should follow the final highlighted game once the user pauses.

## Comparison

[Before](before.png) · [After](after.png)

The isolated Android TV Compose test starts on the second of two cards and sends a single Right press. Cyan indicates actual focus. The fixture uses the Classic row key handler from each revision with an intentionally offset header target and sample games. These captures show focus behavior in a test layout, not the full app.

The separate Modern test advances the clock by 100 ms per selection through ten games. The preview receives the initial game and the final game only. This measures selection updates, not frame time or network requests.
