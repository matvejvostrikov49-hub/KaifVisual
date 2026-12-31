# KaifVisual

Fabric client mod for Minecraft 1.21.4, Java 21.

## Modules

- AimAssist
- TriggerBot
- HitBoxes (client-side targeting margin adjustment)

Aura and ElytraTarget are not included.

## Controls

- **P** — open the client menu
- **F7** — toggle TriggerBot
- **F8** — toggle HitBoxes
- **F9** — toggle AimAssist

Keybinds can be reassigned from the in-game menu. They are grouped under Minecraft's **Miscellaneous** category.

## Build

GitHub Actions builds the project with Gradle and Java 21. Download the `KaifVisual-1.21.4` artifact from the latest successful run.

HitBoxes adjusts client-side targeting only. The server remains authoritative and may use different hitbox checks.

No anti-cheat bypass, stealth, anti-detection, or evasion features are included.
