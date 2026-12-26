# Security policy

Do not open a public issue for a suspected vulnerability. Use
[GitHub private vulnerability reporting](https://github.com/Sebasarabia/minesweeper-fp-javafx/security/advisories/new)
and include the impact, the affected version and the steps to reproduce it.

Fixes are made on `main` and shipped in the next release. Only the latest release is
supported. This is a hobby project, so there is no guaranteed response time.

The game runs offline, stores nothing, and needs no special permissions. To follow the
system's light or dark theme, it runs one read-only system command: `defaults` on macOS,
`reg` on Windows, or `gsettings` on Linux.
