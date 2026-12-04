---
name: coloros-check
description: Checklist of ColorOS 11.1 (OPPO A54 CPH2239, Android 11) permissions, background restrictions, and service/overlay resilience test scenarios.
---

# ColorOS 11.1 Check (OPPO A54 / CPH2239)

ColorOS 11.1 aggressively kills background processes. Use this checklist when verifying on the physical device.

## Device Settings Checklist
Verify exact menu names on the physical phone during testing:
1. **Allow Auto-launch:** App Info -> Battery usage / App management -> Allow Auto-launch.
2. **Allow Background Activity:** App Info -> Battery usage -> Allow background activity.
3. **Battery Optimization:** Settings -> Battery -> Battery Optimization -> select app -> **Don't optimize**.
4. **Floating Window (Overlay):** Settings -> App Management -> Special App Access -> Display over other apps -> enable.
5. **Lock App in Recent Apps:** Open Recent Apps -> menu/lock icon on the app card -> **Lock**.
6. **Do Not Disturb Policy Access (only if needed):** Special App Access -> Do Not Disturb access (only if system denies volume calls during DND).

## Mandatory Test Scenarios
1. **Screen off for 10 minutes:** enable floating button/service, lock screen for 10 minutes, wake device -> verify floating button persists and responds.
2. **Switch apps:** open multiple apps -> floating button remains visible and does not block outside touches.
3. **"Clear all" in Recent Apps:** tap Clear All in Recent Apps -> record whether service survives (when locked) or is killed by ColorOS.
4. **After reboot:** reboot phone with auto-start enabled -> record whether service/overlay restarts after `BOOT_COMPLETED` (and whether screen unlock is required).
5. **Revoke permission while running:** revoke overlay permission in Settings while service is active -> confirm zero crashes.

## OPPO Intent Handling Note
Vendor intents for ColorOS-specific settings pages vary across ROM builds: always wrap `startActivity` in `try/catch` (`ActivityNotFoundException` / `SecurityException`) with a fallback to `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`.
