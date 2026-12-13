#!/usr/bin/env bash
# Generates data/hammersenchantments/enchantment/*.json and the related tags.
# Minecraft 1.21.1 format (branch mc/1.21.1): loot conditions use "condition", entity predicates use
# plain keys ("flags", "location"...), attribute ids start with "generic.",
# damage type tags in predicates have no "#".
# Run from the repository root:  bash tools/gen_enchantments.sh
# Balance lives here: edit, re-run, commit the generated JSON.
set -euo pipefail

RES="src/main/resources/data"
ENCH="$RES/hammersenchantments/enchantment"
mkdir -p "$ENCH"
rm -f "$ENCH"/*.json

lin() { echo "{\"type\": \"minecraft:linear\", \"base\": $1, \"per_level_above_first\": $2}"; }

# ench <id> <max_level> <weight> <anvil_cost> <min_base> <min_per> <max_base> <max_per> <supported_items> <slots> <extra_fields> <effects>
ench() {
  local id=$1 max=$2 weight=$3 anvil=$4 minb=$5 minp=$6 maxb=$7 maxp=$8 sup=$9 slots=${10} extra=${11} effects=${12}
  {
    echo "{"
    echo "  \"description\": {\"translate\": \"enchantment.hammersenchantments.$id\"},"
    echo "  \"supported_items\": \"$sup\","
    if [ -n "$extra" ]; then echo "  $extra,"; fi
    echo "  \"weight\": $weight,"
    echo "  \"max_level\": $max,"
    echo "  \"min_cost\": {\"base\": $minb, \"per_level_above_first\": $minp},"
    echo "  \"max_cost\": {\"base\": $maxb, \"per_level_above_first\": $maxp},"
    echo "  \"anvil_cost\": $anvil,"
    echo "  \"slots\": $slots,"
    echo "  \"effects\": $effects"
    echo "}"
  } > "$ENCH/$id.json"
}

ex() { echo "\"exclusive_set\": \"#hammersenchantments:exclusive_set/$1\""; }
primary() { echo "\"primary_items\": \"$1\""; }

MAIN='["mainhand"]'
HAND='["hand"]'
NONE='{}'
SHARP='#minecraft:enchantable/sharp_weapon'
RANGED='#hammersenchantments:enchantable/ranged'
ARROW_REQ='{"condition": "minecraft:entity_properties", "entity": "direct_attacker", "predicate": {"type": "#minecraft:arrows"}}'

slowness() { # <duration base> <duration per level> <amplifier base> <amplifier per level>
  echo "{\"type\": \"minecraft:apply_mob_effect\", \"to_apply\": \"minecraft:slowness\", \"min_duration\": $(lin $1 $2), \"max_duration\": $(lin $1 $2), \"min_amplifier\": $(lin $3 $4), \"max_amplifier\": $(lin $3 $4)}"
}

# ---------------------------------------------------------------- Melee (Java effects)
ench vampirism    3 1 8 25 10 75 10 "$SHARP" "$MAIN" "$(primary '#minecraft:enchantable/sword')" "$NONE"
ench executioner  3 2 4  5  9 55  9 "$SHARP" "$MAIN" "$(ex melee_style)" "$NONE"
ench frostbite    2 2 4 10 20 60 20 "$SHARP" "$MAIN" "$(ex frostbite)" "$NONE"
ench momentum     3 2 4  5  9 55  9 "$SHARP" "$MAIN" "$(ex melee_style)" "$NONE"
ench reaper       3 2 4 10 10 40 10 "$SHARP" "$MAIN" "$(ex reaper)" "$NONE"
ench stagger      2 2 4 10 20 60 20 "$SHARP" "$MAIN" "" "$NONE"
ench retaliation  3 2 4  5  9 55  9 "$SHARP" "$MAIN" "" "$NONE"
ench precision    3 2 4  5  9 55  9 "$SHARP" "$MAIN" "$(ex melee_style)" "$NONE"

# ---------------------------------------------------------------- Ranged
ench hunters_mark 3 2 4  5 10 35 10 "$RANGED" "$MAIN" "" "$NONE"
ench ricochet     2 1 8 15 20 65 20 "#minecraft:enchantable/bow" "$MAIN" "" "$NONE"
ench longshot     3 2 4 10 10 40 10 "$RANGED" "$MAIN" "" "$NONE"
ench frostshot    2 2 4 10 20 60 20 "$RANGED" "$MAIN" "$(ex frostshot)" \
  "{\"minecraft:post_attack\": [{\"enchanted\": \"attacker\", \"affected\": \"victim\", \"effect\": $(slowness 2 1 0 1), \"requirements\": $ARROW_REQ}]}"
ench salvage      3 2 4 10 10 40 10 "$RANGED" "$MAIN" "$(ex salvage)" "$NONE"
ench quickdraw    2 2 4 12 20 50 20 "#minecraft:enchantable/bow" "$MAIN" "" "$NONE"
ench steady_aim   3 2 2  5 10 35 10 "#minecraft:enchantable/crossbow" "$MAIN" "" \
  "{\"minecraft:projectile_spread\": [{\"effect\": {\"type\": \"minecraft:add\", \"value\": $(lin -2.5 -2.5)}}]}"

# ---------------------------------------------------------------- Armour
ench last_stand   3 1 8 25 10 75 10 "#minecraft:enchantable/chest_armor" '["chest"]' "" "$NONE"
ench second_wind  2 2 4 10 20 60 20 "#minecraft:enchantable/leg_armor" '["legs"]' "" "$NONE"
ench molten_skin  2 1 8 10 20 60 20 "#minecraft:enchantable/chest_armor" '["chest"]' "$(ex molten_skin)" \
  "{\"minecraft:post_attack\": [{\"enchanted\": \"victim\", \"affected\": \"attacker\", \"effect\": {\"type\": \"minecraft:ignite\", \"duration\": $(lin 3 1)}, \"requirements\": {\"condition\": \"minecraft:all_of\", \"terms\": [{\"condition\": \"minecraft:damage_source_properties\", \"predicate\": {\"is_direct\": true}}, {\"condition\": \"minecraft:random_chance\", \"chance\": {\"type\": \"minecraft:enchantment_level\", \"amount\": $(lin 0.15 0.15)}}]}}]}"
ench frostguard   2 2 2  5 10 25 10 "#minecraft:enchantable/armor" '["armor"]' "" \
  "{\"minecraft:damage_protection\": [{\"effect\": {\"type\": \"minecraft:add\", \"value\": $(lin 4 4)}, \"requirements\": {\"condition\": \"minecraft:damage_source_properties\", \"predicate\": {\"tags\": [{\"id\": \"minecraft:is_freezing\", \"expected\": true}, {\"id\": \"minecraft:bypasses_invulnerability\", \"expected\": false}]}}}]}"
ench cushioning   3 2 2  5 10 25 10 "#hammersenchantments:enchantable/elytra" '["chest"]' "" \
  "{\"minecraft:damage_protection\": [{\"effect\": {\"type\": \"minecraft:add\", \"value\": $(lin 5 5)}, \"requirements\": {\"condition\": \"minecraft:damage_source_properties\", \"predicate\": {\"tags\": [{\"id\": \"hammersenchantments:elytra_impact\", \"expected\": true}, {\"id\": \"minecraft:bypasses_invulnerability\", \"expected\": false}]}}}]}"
ench steadfast    3 2 2  5 10 25 10 "#minecraft:enchantable/leg_armor" '["legs"]' "" \
  "{\"minecraft:attributes\": [{\"id\": \"hammersenchantments:enchantment.steadfast\", \"attribute\": \"minecraft:generic.knockback_resistance\", \"amount\": $(lin 0.1 0.1), \"operation\": \"add_value\"}]}"
ench vitality     2 1 8 25 15 75 15 "#minecraft:enchantable/chest_armor" '["chest"]' "" \
  "{\"minecraft:attributes\": [{\"id\": \"hammersenchantments:enchantment.vitality\", \"attribute\": \"minecraft:generic.max_health\", \"amount\": $(lin 2 2), \"operation\": \"add_value\"}]}"
ench recovery     3 1 4 15 10 65 10 "#minecraft:enchantable/head_armor" '["head"]' "" "$NONE"
ench featherstep  3 2 2  5 10 25 10 "#minecraft:enchantable/foot_armor" '["feet"]' "" "$NONE"
ench surefooted   2 2 2  5 10 25 10 "#minecraft:enchantable/foot_armor" '["feet"]' "" \
  "{\"minecraft:location_changed\": [{\"effect\": {\"type\": \"minecraft:attribute\", \"id\": \"hammersenchantments:enchantment.surefooted\", \"attribute\": \"minecraft:generic.movement_efficiency\", \"amount\": $(lin 0.35 0.35), \"operation\": \"add_value\"}, \"requirements\": {\"condition\": \"minecraft:entity_properties\", \"entity\": \"this\", \"predicate\": {\"movement_affected_by\": {\"block\": {\"blocks\": \"minecraft:honey_block\"}}}}}]}"

# ---------------------------------------------------------------- Tools
ench vein_miner        3 1 8 15 10 65 10 "#minecraft:pickaxes" "$MAIN" "" "$NONE"
ench auto_smelt        1 1 4 15  0 65  0 "#minecraft:enchantable/mining_loot" "$MAIN" "$(ex auto_smelt)" "$NONE"
ench magnetism         3 2 4  5 10 35 10 "#minecraft:enchantable/mining" "$HAND" "" "$NONE"
ench replenish         1 2 2 10  0 40  0 "#minecraft:hoes" "$MAIN" "" "$NONE"
ench excavator         1 1 8 15  0 65  0 "#minecraft:shovels" "$MAIN" "" "$NONE"
ench lumberjack        3 1 4 10 10 60 10 "#minecraft:axes" "$MAIN" "" "$NONE"
ench delicate_touch    1 2 1  5  0 30  0 "#minecraft:enchantable/foot_armor" '["feet"]' "" "$NONE"
ench bountiful_harvest 3 2 4 10 10 40 10 "#minecraft:hoes" "$MAIN" "$(ex bountiful_harvest)" "$NONE"
ench sifting           3 2 4 10 10 40 10 "#minecraft:shovels" "$MAIN" "$(ex sifting)" "$NONE"
ench endurance         3 2 2  5  8 55  8 "#minecraft:enchantable/mining" "$MAIN" "" "$NONE"

# ---------------------------------------------------------------- Shears (Java effects)
SHEARS='#hammersenchantments:enchantable/shears'
ench abundance        3 2 4 10 10 40 10 "$SHEARS" "$MAIN" "" "$NONE"
ench area_shearing    2 2 4 10 20 60 20 "$SHEARS" "$MAIN" "" "$NONE"
ench rainbow          1 2 2 10  0 40  0 "$SHEARS" "$MAIN" "" "$NONE"
ench shepherds_wisdom 2 2 4 10 20 60 20 "$SHEARS" "$MAIN" "" "$NONE"

# ---------------------------------------------------------------- Movement
ench trailblazer  3 2 2 10 10 25 10 "#minecraft:enchantable/foot_armor" '["feet"]' "" \
  "{\"minecraft:location_changed\": [{\"effect\": {\"type\": \"minecraft:attribute\", \"id\": \"hammersenchantments:enchantment.trailblazer\", \"attribute\": \"minecraft:generic.movement_speed\", \"amount\": $(lin 0.03 0.03), \"operation\": \"add_multiplied_base\"}, \"requirements\": {\"condition\": \"minecraft:all_of\", \"terms\": [{\"condition\": \"minecraft:entity_properties\", \"entity\": \"this\", \"predicate\": {\"flags\": {\"is_sprinting\": true, \"is_flying\": false, \"is_swimming\": false}}}, {\"condition\": \"minecraft:inverted\", \"term\": {\"condition\": \"minecraft:entity_properties\", \"entity\": \"this\", \"predicate\": {\"vehicle\": {}}}}]}}]}"
ench wall_grip    2 2 2 10 10 25 10 "#minecraft:enchantable/foot_armor" '["feet"]' "" "$NONE"
ench nightwalker  1 1 8 30  0 80  0 "#minecraft:enchantable/head_armor" '["head"]' "" "$NONE"
ench glider       3 1 4 10 10 40 10 "#hammersenchantments:enchantable/elytra" '["chest"]' "" "$NONE"

# ---------------------------------------------------------------- Shield & trident
ench counterguard 2 2 4 10 20 60 20 "#hammersenchantments:enchantable/shield" "$HAND" "" "$NONE"
ench undertow     3 2 4  5 10 35 10 "#minecraft:enchantable/trident" "$MAIN" "" \
  "{\"minecraft:post_attack\": [{\"enchanted\": \"attacker\", \"affected\": \"victim\", \"effect\": $(slowness 2 1 0 1), \"requirements\": {\"condition\": \"minecraft:any_of\", \"terms\": [{\"condition\": \"minecraft:entity_properties\", \"entity\": \"this\", \"predicate\": {\"location\": {\"fluid\": {\"fluids\": \"#minecraft:water\"}}}}, {\"condition\": \"minecraft:all_of\", \"terms\": [{\"condition\": \"minecraft:weather_check\", \"raining\": true}, {\"condition\": \"minecraft:entity_properties\", \"entity\": \"this\", \"predicate\": {\"location\": {\"can_see_sky\": true}}}]}]}}]}"

# ---------------------------------------------------------------- Hammers only
ench crushing  1 2 2 10 0 40 0 "#hammersenchantments:hammer" "$MAIN" "$(ex crushing)" "$NONE"
ench disposal  1 2 2 10 0 40 0 "#hammersenchantments:hammer" "$MAIN" "" "$NONE"
ench selective 1 2 1  5 0 35 0 "#hammersenchantments:hammer" "$MAIN" "" "$NONE"

# ================================================================ Tags
tag() { # tag <path> <values...>
  local file="$RES/$1.json"; shift
  mkdir -p "$(dirname "$file")"
  {
    echo "{"
    echo "  \"replace\": false,"
    echo "  \"values\": ["
    local first=1
    for v in "$@"; do
      if [ $first -eq 0 ]; then echo ","; fi
      printf '    "%s"' "$v"
      first=0
    done
    echo ""
    echo "  ]"
    echo "}"
  } > "$file"
}
ids() { for e in "$@"; do echo "hammersenchantments:$e"; done; }

TREASURE=(vampirism last_stand vitality nightwalker)
ALL=($(ls "$ENCH" | sed 's/\.json$//'))
NORMAL=()
for e in "${ALL[@]}"; do
  case " ${TREASURE[*]} " in *" $e "*) ;; *) NORMAL+=("$e") ;; esac
done

# Enchanting table, villagers and random loot: everything except treasures
tag minecraft/tags/enchantment/in_enchanting_table $(ids "${NORMAL[@]}")
tag minecraft/tags/enchantment/non_treasure $(ids "${NORMAL[@]}")
tag minecraft/tags/enchantment/tradeable $(ids "${NORMAL[@]}" vampirism last_stand vitality)
tag minecraft/tags/enchantment/on_random_loot $(ids "${NORMAL[@]}" vampirism last_stand vitality)
# Treasures: only from loot / villagers, never the table. Nightwalker: Ancient City chests only (loot modifier)
tag minecraft/tags/enchantment/treasure $(ids "${TREASURE[@]}")
tag minecraft/tags/enchantment/double_trade_price $(ids "${TREASURE[@]}")

# Exclusive sets (one direction is enough for vanilla)
tag hammersenchantments/tags/enchantment/exclusive_set/melee_style $(ids executioner precision momentum)
tag hammersenchantments/tags/enchantment/exclusive_set/frostbite minecraft:fire_aspect hammersenchantments:frostbite
tag hammersenchantments/tags/enchantment/exclusive_set/reaper minecraft:mending hammersenchantments:reaper
tag hammersenchantments/tags/enchantment/exclusive_set/frostshot minecraft:flame hammersenchantments:frostshot
tag hammersenchantments/tags/enchantment/exclusive_set/salvage minecraft:infinity hammersenchantments:salvage
tag hammersenchantments/tags/enchantment/exclusive_set/molten_skin minecraft:thorns hammersenchantments:molten_skin
tag hammersenchantments/tags/enchantment/exclusive_set/auto_smelt minecraft:silk_touch hammersenchantments:auto_smelt hammersenchantments:crushing
tag hammersenchantments/tags/enchantment/exclusive_set/bountiful_harvest minecraft:fortune hammersenchantments:bountiful_harvest
tag hammersenchantments/tags/enchantment/exclusive_set/sifting minecraft:silk_touch hammersenchantments:sifting
tag hammersenchantments/tags/enchantment/exclusive_set/crushing minecraft:silk_touch hammersenchantments:auto_smelt hammersenchantments:crushing hammersenchantments:disposal

# Items
tag hammersenchantments/tags/item/enchantable/ranged "#minecraft:enchantable/bow" "#minecraft:enchantable/crossbow"
tag hammersenchantments/tags/item/enchantable/elytra minecraft:elytra
tag hammersenchantments/tags/item/enchantable/shield minecraft:shield
# Shears: vanilla shears + modded ones through the common tag (optional, so it never fails to load)
cat > "$RES/hammersenchantments/tags/item/enchantable/shears.json" <<'EOF'
{
  "replace": false,
  "values": [
    "minecraft:shears",
    {"id": "#c:tools/shear", "required": false}
  ]
}
EOF

# Damage types
tag hammersenchantments/tags/damage_type/elytra_impact minecraft:fly_into_wall

echo "Generated ${#ALL[@]} enchantments (${#TREASURE[@]} treasures)."
