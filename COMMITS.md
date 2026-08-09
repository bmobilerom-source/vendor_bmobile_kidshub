# Kids Hub — Commits and repositories

**Unified subject (all repos):**

```
KidsHub: family hub with permissions, Location→BLocation, and solid Material UI
```

Apply in order **1 → 4**. Scoped commits only — do not include unrelated Working Space game-bar, Fossify packaging, or branding-studio sandbox dumps.

| # | Tree | Scope |
|---|------|--------|
| **1/4** | `vendor/bmobile/kidshub/` | App module (init git if needed) |
| **2/4** | `vendor/bmobile/system/` | Product inherit / Soong namespace only |
| **3/4** | `packages/apps/SetupWizard/` | First-boot Kids Hub feature row |
| **4/4** | `vendor/bmobile/workingspace/` | `LauncherIcon` alias for hide/show |

**Already on tree (no new commit required for this pass):**

- `packages/apps/Settings` — `KidsHubSettingsBridgeActivity`, `KidsHubFmdGrantActivity`, Atomic Hub Kids Hub card, BLocation bridge allow-list

**Optional / not in 1–4:**

- `tools/branding-studio` — Kids Hub string registry + Apply-to-ROM / default wallpaper (no dedicated project git in this tree; keep separate)

---

## 1/4 — `vendor/bmobile/kidshub/`

| Field | Value |
|-------|--------|
| Tree | `vendor/bmobile/kidshub/` |
| Note | Initialize git here if not yet a remote project |

```bash
cd vendor/bmobile/kidshub
git init
git add .
git commit -m "$(cat <<'EOF'
[1/4] KidsHub: family hub with permissions, Location→BLocation, and solid Material UI

Portable BMobileKidsHub product APK: home grid, More list, Permissions
(FMD grant, launcher visibility for Game Zone / Working Space), Chat→Arcane
RoutingActivity, Location→BLocationSettings, solid teal/coral Material tiles.

See docs/ROM_AI/kidshub/COMMITS.md.

EOF
)"
```

---

## 2/4 — `vendor/bmobile/system/`

| Field | Value |
|-------|--------|
| Tree | `vendor/bmobile/system/` |
| Paths | `config.mk` — **only** `vendor/bmobile/kidshub` Soong namespace + `kidshub.mk` inherit |

```bash
cd vendor/bmobile/system
# Stage only the Kids Hub hunks in config.mk (do not mix Fossify / Keyboard AI / etc.)
git add config.mk
git commit -m "$(cat <<'EOF'
[2/4] KidsHub: inherit BMobileKidsHub from vendor/bmobile/system

Add Soong namespace and kidshub.mk product inherit so the family hub
ships with the BMobile system product set.

See docs/ROM_AI/kidshub/COMMITS.md.

EOF
)"
```

---

## 3/4 — `packages/apps/SetupWizard/`

| Field | Value |
|-------|--------|
| Tree | `packages/apps/SetupWizard/` |
| Paths | Setup feature row + `SetupFeatureHelper.Feature.KIDSHUB` → Kids Hub `HomeActivity` |

```bash
cd packages/apps/SetupWizard
git add \
  res/layout/setup_lineage_settings.xml \
  res/values/config.xml \
  res/values/strings.xml \
  src/org/lineageos/setupwizard/LineageSettingsActivity.java \
  src/org/lineageos/setupwizard/SetupWizardApp.java \
  src/org/lineageos/setupwizard/util/SetupFeatureHelper.java
git commit -m "$(cat <<'EOF'
[3/4] KidsHub: add Setup Wizard feature row for Kids Hub

Optional first-boot card (next to Monet) opens com.bmobile.kidshub
HomeActivity when the package is present.

See docs/ROM_AI/kidshub/COMMITS.md.

EOF
)"
```

---

## 4/4 — `vendor/bmobile/workingspace/`

| Field | Value |
|-------|--------|
| Tree | `vendor/bmobile/workingspace/` |
| Paths | `app/src/main/AndroidManifest.xml` only (`LauncherIcon` alias, default disabled) |

```bash
cd vendor/bmobile/workingspace
git add app/src/main/AndroidManifest.xml
git commit -m "$(cat <<'EOF'
[4/4] KidsHub: move Working Space LAUNCHER to hideable LauncherIcon alias

Kids Hub Permissions can show/hide the home icon without disabling
SettingsActivity (still opened via explicit component / OPEN_SETTINGS).

See docs/ROM_AI/kidshub/COMMITS.md.

EOF
)"
```

---

## Validation (after rebuild)

- Kids Hub opens from Atomic Hub / Setup Wizard / launcher
- Chat → Arcane Chat conversation list
- Location → BLocation
- Permissions: FMD toggle, Game Zone / Working Space launcher toggles
- Working Space icon hidden by default; Game Zone removable from More
- Tiles are solid (non-gradient) Material colors

## Rollback

Narrow revert of commits **4 → 1** (newest first). Do not `git reset --hard` or wipe `out/`.
