# Development

## Connected and demo modes

For every task, apply changes to the connected client and its offline demo
together for each affected game, including League of Legends and VALORANT.
This includes bug fixes and behavior as well as visual changes. Keep layouts, translations, controls, timers,
and available actions consistent. Use the same rendering code wherever possible
and update the simulated responses when the connected interface changes.

Verify the affected flows in both modes and add regression tests for changes
to simulated state or actions. Demo actions must remain local.
Apply interface and behavior changes to both modes by default for each game.
When a feature depends on game-specific data, preserve the same controls and
layout while using the appropriate connected or simulated data source.
Keep demo-only actions such as skipping a simulated penalty local to the demo.
Document any genuine differences and verify both modes before completing work.
