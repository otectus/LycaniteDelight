# Lycanite Delight — Loop-Closing Integration Mechanics

**Date:** 2026-06-16
**Status:** Design approved, pending implementation plan
**Relates to:** `LycaniteDelight.md` (ground-truth spec) §5.4, §5.8, §5.9, §8.1, §9.5, §17.3, §17.5

## 1. Purpose

Milestone 1 built the *middle* of the intended gameplay loop — butchery (cutting board)
and cooking (pot). The result is a **line, not a loop**: hunt → butcher → cook → eat →
*stop*. This design adds the connective mechanics that forge the three weak edges into a
real cycle, organized around a **blended element + ecology spine**:

- **Element-centric** mechanics make cooking *consequential* against Lycanites' signature
  pressure (elements and mob events) — the richest bind between FD's buff-cooking identity
  and Lycanites' element/event identity.
- **Ecology/husbandry** mechanics make the ingredient supply *renewable*, so the loop does
  not starve between hunts.

Design phrase carried from the parent spec: **monster ecology through cuisine**.

## 2. The loop and where each mechanic attaches

```
        ┌──────────────────────────────────────────────┐
        ▼                                              │
   [ HUNT ] ──1──▶ [ BUTCHER ] ──2──▶ [ COOK ] ──3──▶ [ SURVIVE ]
                                                        │
        └──────────────────4 (renewable supply)─────────┘
```

1. **Hunt → Butcher** — Butchery Depth (quality tiers + creature byproducts)
2. **Butcher → Cook** — Elemental Marinades (gateway + safe-ification of risky meat)
3. **Cook → Survive** — Elemental Attunement (standing) + Event Platters (burst)
4. **Survive → Hunt** — Husbandry Loop (renewable byproducts + favorite foods)

Cross-cutting: **Effect Harmonization** keeps the standing and burst layers from stacking
into a boss kit.

## 3. Feasibility legend

- 🟢 **data-only** — recipes/tags/loot/lang; works today.
- 🟡 **code, API-free** — needs code but no dependency on the unstable Lycanites runtime API.
- 🔴 **needs Lycanites runtime/entity hooks** — alpha-risky; also gated by the upstream
  dedicated-server crash documented in `README.md` / `lycanites-alpha-server-bug`.

## 4. Mechanic 1 — Elemental Attunement ("Palate") 🟡

### 4.1 Concept

A per-player, server-side "palate" holding affinity points per element. Eating an
element-tagged dish adds points scaled by food tier. Points **decay** over time so
attunement reflects the player's *recent* diet (target: fades over ~10–20 minutes of not
eating that family). At thresholds the player gains a **standing resistance** to that
element; the strong tier also adds a **vulnerability to the opposite element**.

### 4.2 Element families

Each family maps to a Lycanites mob event and a cookable cuisine:

| Family | Event | Example cuisine |
|---|---|---|
| Fire | Roasting | chili, tacos, smoked dishes |
| Frost | Subzero / Winter's Grasp | warm stews, hot cocoa |
| Water | Tsunami | maki, ramen, seafood stew |
| Shadow | Shadow Games | pale soup, glow foods |
| Poison/Plague | Black Plague | broth, antidotes, cleansing meals |
| Nature | Root Riot | vegetable meals, plant treats |
| Swarm | The Swarm | honey foods, insect bait |

**Opposed pairs (locked default):** only **Fire ⇄ Frost** is a true opposed pair
(resistance *and* vulnerability). The other five families are **resist-only** at first.
This avoids modeling the entire element wheel and keeps the system legible. Additional
opposed pairs are a datapack/future extension, not part of MVP.

### 4.3 Mechanics

- Item tags `lycanitesdelight:cuisine/<element>` mark our meals plus relevant FD foods.
- On consuming a tagged food: add N points to that element (N scales with food tier per
  the §14 budget).
- A player capability/attachment stores a float per element, ticks down on a slow server
  tick, and syncs to the client for HUD/tooltip display.
- Threshold T1 → minor resistance; threshold T2 → moderate resistance + (for Fire/Frost)
  opposite-element vulnerability.
- Resistance is applied by hooking living-damage events and reducing damage when the
  source matches the element.

### 4.4 Feasibility boundary

- Resistance against **vanilla** fire (`DamageTypeTags.IS_FIRE`) and freezing damage is 🟡
  — no Lycanites API required.
- Coverage of **Lycanites-typed** elemental damage requires a damage-type tag/hook from the
  alpha → 🔴, **deferred**. The mechanic still fully reads with vanilla coverage only.

### 4.5 Config / data

- `enableElementalAttunement` (default true) gates the whole system.
- `attunementVulnerability` (default: on in `moderate`, off in `strict`) toggles the
  self-debuff side.
- All thresholds, point values, decay rate, and effect strengths are datapack-tunable.
- Respects `foodEffectStackingMode`.

## 5. Mechanic 2 — Elemental Marinades 🟢 + Event Platters 🟡

### 5.1 Elemental Marinades (🟢, §17.3 / §5.10)

A cutting-board or cooking-pot recipe: prepared cut + an element ingredient (chili/blaze,
frost shard, glow berry, **cleansing crystal or milk for venom-cure**, veshoney) → an
element-attuned `*_marinated_cut`.

- Doubles as the **safe-ification of risky meat** and the **gateway item** into a cuisine
  family.
- **Locked default:** one `*_marinated_cut` item per shipped element family, using a shared
  recolored model (same technique as the existing ingredient vials). Each is tagged into
  `lycanitesdelight:cuisine/<element>` and the existing `prepared_monster_meat` tag.
- Almost entirely data: new items (Item + model + lang), cutting/cooking recipes, tags.

### 5.2 Event Platters (🟡, §5.8)

A placeable feast cooked from a marinated cut + monster stock, themed per event
(Emberguard Roast, Stormwatch Chowder, Nightwatch Custard, Plague Doctor Broth, …).

- **Locked default:** **servings-only**, reusing FD's existing feast/serving mechanic
  (eating a serving grants the event counter-buff). The "radiating aura" variant is an
  explicit stretch goal, not MVP.
- Balance: feast-tier with a cooldown on the strong effect, per §14; 4–8 servings.
- 🟡 — new block + block entity (or a subclass of FD's feast block); no Lycanites API.
- Gated by existing `enableEventPlatters`.

## 6. Mechanic 3 — Butchery Depth 🟡 (§8.1)

### 6.1 Field Dressing quality tiers

A Forge loot modifier grades the dropped cut on a knife kill: **humble / prime / pristine**.

- **Locked default (signal):** quality is driven by **knife tier + Fortune + a config
  multiplier** — deterministic, a pure loot modifier. "Clean kill / hit-count" detection is
  a *stretch* (needs per-entity damage tracking) and is out of MVP scope.
- **Locked default (representation):** quality is a **data component on the existing cut
  item** giving a small direct eat bonus + tooltip, **plus** a `lycanitesdelight:quality/prime`
  item tag that optional **advanced recipes** can require for a better cooked meal. This
  avoids tripling items/recipes while letting quality "carry" into cuisine where it matters.

### 6.2 Creature-specific knife byproducts

A loot modifier adds a themed, low-chance extra per creature (aspid → venom gland, vespid →
wax/veshoney, silex/ika → extra fillet).

- Knife-gated; boss-blacklisted; never duplicates rare equipment parts (§8.1 / §14 rules).
- Entity identification via entity-type tags — no Lycanites API.
- Honors existing `enableButcheryLoot` and `knifeLootMultiplier`.

## 7. Mechanic 4 — Husbandry Loop (split by feasibility)

### 7.1 Data now 🟢

- Favorite-food tags `lycanitesdelight:favorites/<creature>` (§17.5).
- Byproduct cooking recipes that use **already-existing items** (veshoney → existing
  `veshoney_glaze`; add egg/crop-based inputs).
- Diet bridge tags already exist from Milestone 1.
- **Locked default:** ship the tags + already-craftable byproduct recipes now.

### 7.2 Behavior staged 🔴

- Feeding bridge: feed a farmable creature a diet-matching meal → heal pulse / calm /
  breeding readiness. The `well_fed` effect already exists from Milestone 1; this wires it
  to interaction. Owner-checked + cooldowned.
- Favorite-food effects: improved healing/following when fed the favorite.
- Both need Lycanites entity hooks **and are blocked by the upstream alpha dedicated-server
  crash** → **deferred behind the alpha fix**, gated by existing `enablePetFoodBridge` /
  `enableHorseFeedBridge`.

## 8. Cross-cutting — Effect Harmonization 🟡 (§9.5)

Makes the layers coexist: **Attunement = standing layer, meals/platters = burst layer**,
with one major meal-effect category active at a time. Honors `foodEffectStackingMode`.
Without it, the element spine risks the "one meal = full boss kit" problem the parent spec
flags in §5.2 and §18.

## 9. Sequencing (element pulled ahead of feeding)

The blend's two halves have **inverted feasibility vs. their nominal roadmap phase**: the
element spine (nominally Phase 4) is *more shippable today* than the ecology feeding
(nominally Phase 2), because the element mechanics ride on food tags + vanilla effects (🟡,
API-free) while feeding needs Lycanites entity hooks (🔴) and is blocked upstream anyway.

- **Ship-now wave (API-safe):** Marinades 🟢 · Attunement (vanilla-element coverage) 🟡 ·
  Butchery quality + byproducts 🟡 · Event Platters 🟡 · Husbandry *data* 🟢 ·
  Effect Harmonization 🟡.
- **Staged wave (post-alpha-fix):** feeding/favorite behavior 🔴 · Lycanites-typed element
  coverage for Attunement 🔴 · Luring Aromas 🔴 (a deferred stretch concept: cooked bait
  that provokes hunts at the cost of raising local spawn/event pressure — not part of this
  design's committed scope).

## 10. New data / items / tags introduced

- Items: one `*_marinated_cut` per shipped element family; Event Platter block + serving
  item per shipped event theme; creature byproduct items (venom gland, wax, etc.) where not
  already provided by Lycanites.
- Item tags: `lycanitesdelight:cuisine/<element>`, `lycanitesdelight:favorites/<creature>`,
  `lycanitesdelight:quality/prime`.
- Recipes: marinade cutting/cooking recipes; event platter cooking recipes; advanced
  quality-gated meal recipes; byproduct cooking recipes (data-now subset only).
- Loot modifiers: field-dressing quality; creature byproducts.
- Config keys: `enableElementalAttunement`, `attunementVulnerability` (existing keys reused
  elsewhere).
- Capability/attachment: per-player elemental palate (synced).

## 11. Out of scope / explicitly deferred

- Modeling the full Lycanites element wheel (only Fire⇄Frost is opposed at MVP).
- Clean-kill / hit-count quality detection.
- Event Platter radiating aura (servings-only at MVP).
- All 🔴 feeding/favorite *behavior* until the alpha server crash is resolved.
- Luring Aromas.
- Create / Immersive Engineering integrations (parent spec §11.4).

## 12. Open questions for implementation planning

- Exact threshold/point/decay numbers for Attunement (tune against §14 budget).
- Whether Event Platter reuses FD's `FeastBlock` by subclassing or composes a new block
  entity — to be settled when reading FD's block source during planning.
- Damage-component vs. NBT for the cut quality value on the current MC/Forge mappings.
