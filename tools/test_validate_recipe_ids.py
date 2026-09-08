import unittest

from validate_recipe_ids import collect_item_ids, is_item_data_path


class RecipeValidationTest(unittest.TestCase):
    def test_windows_item_tags_are_included(self):
        self.assertTrue(is_item_data_path(r"data\lycanitesdelight\tags\items\foods\raw_red_meat.json"))
        self.assertTrue(is_item_data_path("data/lycanitesdelight/tags/items/foods/raw_red_meat.json"))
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


if __name__ == "__main__":
    unittest.main()
