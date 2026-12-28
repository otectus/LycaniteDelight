import unittest

from validate_recipe_ids import (
    collect_item_ids,
    collect_item_tags,
    is_item_data_path,
    validate_entity_tag_entries,
)


class RecipeValidationTest(unittest.TestCase):
    def test_windows_item_tags_are_included(self):
        self.assertTrue(is_item_data_path(r"data\lycanitesdelight\tags\items\foods\raw_red_meat.json"))
        self.assertTrue(is_item_data_path("data/lycanitesdelight/tags/items/foods/raw_red_meat.json"))
        self.assertTrue(is_item_data_path("data/lycanitesdelight/advancements/main/field_dressing.json"))
        self.assertTrue(is_item_data_path("data/lycanitesdelight/loot_modifiers/pantry_portal_spice.json"))
        self.assertFalse(is_item_data_path(r"data\lycanitesdelight\tags\entity_types\pets.json"))

    def test_smelting_result_is_checked(self):
        found = set()
        collect_item_ids({"type": "minecraft:smelting", "ingredient": {"item": "mod:raw"},
                          "result": "mod:missing_cooked"}, found)
        self.assertEqual({"mod:raw", "mod:missing_cooked"}, found)

    def test_item_tag_values_and_optional_entries(self):
        found = set()
        collect_item_ids({"values": ["mod:missing_food", "#mod:food_tag",
                                     {"id": "mod:optional_food", "required": False},
                                     {"id": "#mod:optional_tag", "required": False}]}, found)
        self.assertEqual({"mod:missing_food", "mod:optional_food"}, found)

    def test_nested_cooking_results(self):
        found = set()
        collect_item_ids({"ingredients": [{"tag": "mod:meat"}, {"item": "minecraft:egg"}],
                          "result": {"item": "mod:dish", "count": 2},
                          "container": {"item": "minecraft:bowl"}}, found)
        self.assertEqual({"minecraft:egg", "minecraft:bowl", "mod:dish"}, found)

    def test_item_tags_and_advancement_items_are_collected(self):
        tags = set()
        collect_item_tags({
            "ingredients": [{"tag": "lycanitesdelight:foods/beast_meats"}],
            "values": ["#lycanitesdelight:diets/carnivore_fd", {"id": "#mod:opt_tag", "required": False}],
        }, tags)
        self.assertEqual({"lycanitesdelight:foods/beast_meats", "lycanitesdelight:diets/carnivore_fd", "mod:opt_tag"}, tags)

        items = set()
        collect_item_ids({
            "display": {"icon": {"item": "lycanitesdelight:maka_ribs"}},
            "criteria": {"c": {"conditions": {"items": [{"items": ["lycanitesdelight:chupacabra_flank"]}]}}},
        }, items)
        self.assertEqual({"lycanitesdelight:maka_ribs", "lycanitesdelight:chupacabra_flank"}, items)

    def test_loot_modifier_food_is_collected(self):
        items = set()
        collect_item_ids({"type": "lycanitesdelight:pantry", "food": "lycanitesdelight:elemental_spice"}, items)
        self.assertEqual({"lycanitesdelight:elemental_spice"}, items)

    def test_entity_tag_capability_validation(self):
        creatures = {
            "lycanitesmobs:maka": {"tameable": False, "mountable": False},
            "lycanitesmobs:warg": {"tameable": True, "mountable": True},
        }
        self.assertEqual([], validate_entity_tag_entries("dog_food_users", ["lycanitesmobs:warg"], creatures))
        self.assertEqual(
            ["lycanitesmobs:maka in dog_food_users is not tameable"],
            validate_entity_tag_entries("dog_food_users", [{"id": "lycanitesmobs:maka", "required": False}], creatures),
        )
        self.assertEqual(
            ["lycanitesmobs:maka in horse_feed_users is not mountable"],
            validate_entity_tag_entries("horse_feed_users", ["lycanitesmobs:maka"], creatures),
        )


if __name__ == "__main__":
    unittest.main()
