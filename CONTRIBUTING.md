# Development

## Connected and demo modes

For both League of Legends and VALORANT, apply changes to the connected client
and its offline demo together. Keep layouts, translations, controls, timers,
and available actions consistent. Use the same rendering code wherever possible
and update the simulated responses when the connected interface changes.

Verify the affected flows in both modes and add regression tests for changes
to simulated state or actions. Demo actions must remain local.
Apply interface and behavior changes to both modes by default for each game.
When a feature depends on game-specific data, preserve the same controls and
layout while using the appropriate connected or simulated data source.
