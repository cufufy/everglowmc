# EverglowMC

A lightweight Paper 26.3 plugin for Everglow SMP. When a player joins the server for the first time, every online player (including the newcomer) receives a celebratory pastel firework in their current world. Returning players do not trigger a celebration.

## Build and install

Requires Java 25 and Maven 3.9+.

```sh
mvn clean package
```

Copy `target/EverglowMC-1.0.0.jar` into the server's `plugins/` directory and restart Paper. No other plugins, commands, permissions, or configuration are required.

## Behavior

- One short-fuse pink, lavender, cyan and white rocket per online player, one tick after the first join.
- Uses Paper's existing player history, so installing the plugin does not welcome existing players again (provided their player data is intact).
- Only the plugin's tagged fireworks have damage cancelled, including damage to nearby mobs. Ordinary fireworks retain normal behavior.
- Fireworks are nonpersistent; active celebration rockets are removed when the plugin disables.

## Manual smoke test

1. Start a Paper 26.3 server with the built jar, and connect using an existing account.
2. Join with an account that has never played on this server. Both accounts should receive a rocket, even in different worlds.
3. Reconnect with the new account: no additional rockets should launch.
4. Check that neither players nor nearby mobs take damage from the celebration; verify ordinary fireworks still behave normally.
