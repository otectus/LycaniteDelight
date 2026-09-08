import com.lycanitedelight.content.block.FeastGeometry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Offline fallback for the feast subset of runData. The geometry comes directly from the
 * exact Java class used by Forge datagen and in-game shapes; no second geometry definition.
 *
 * From the repository root (Java 17):
 * javac -d build/feast-assets src/main/java/com/lycanitedelight/content/block/FeastGeometry.java tools/GenerateFeastAssets.java
 * java -cp build/feast-assets GenerateFeastAssets
 * Verify structurally without modifying committed output: python tools/check_feast_assets.py
 */
public final class GenerateFeastAssets {
    private static Path output = Path.of("src/generated/resources");
    private static final String ASSETS = "assets/lycanitesdelight/";
    private static final List<String> FACES = List.of("down", "up", "north", "south", "west", "east");

    public static void main(String[] args) throws IOException {
        if (args.length == 2 && args[0].equals("--output")) {
            output = Path.of(args[1]);
        } else if (args.length != 0) {
            throw new IllegalArgumentException("Usage: GenerateFeastAssets [--output DIRECTORY]; "
                    + "verify with python tools/check_feast_assets.py");
        }
        int models = 0;
        for (String name : FeastGeometry.NAMES) {
            int previousCount = 0;
            for (int servings = 1; servings <= 4; servings++) {
                var boxes = FeastGeometry.create(name, servings);
                validate(name, servings, boxes);
                if (boxes.size() <= previousCount) throw new IllegalStateException("Serving model did not grow");
                previousCount = boxes.size();
                write(ASSETS + "models/block/" + FeastGeometry.modelName(name, servings) + ".json",
                        model(name, boxes));
                models++;
            }
            write(ASSETS + "models/item/" + name + ".json",
                    "{\n  \"parent\": \"lycanitesdelight:block/" + name + "\"\n}\n");
            write(ASSETS + "blockstates/" + name + ".json", blockstate(name));
            write("data/lycanitesdelight/loot_tables/blocks/" + name + ".json", loot(name));
        }
        System.out.println("Generated " + models
                + " feast models, 4 item models, 4 blockstates and 4 depletion-safe loot tables.");
    }

    private static void validate(String name, int servings, List<FeastGeometry.Box> boxes) {
        for (var box : boxes) {
            if (box.x1() < 0 || box.y1() < 0 || box.z1() < 0
                    || box.x2() > 16 || box.y2() > 16 || box.z2() > 16
                    || box.x1() >= box.x2() || box.y1() >= box.y2() || box.z1() >= box.z2()) {
                throw new IllegalStateException("Invalid geometry: " + name + " / " + servings + " / " + box);
            }
            for (String face : FACES) {
                var uv = FeastGeometry.uv(box, face);
                var surface = face.equals("up") ? box.top() : box.side();
                if (uv.u1() < surface.u1 || uv.v1() < surface.v1
                        || uv.u2() > surface.u2 || uv.v2() > surface.v2
                        || uv.u1() >= uv.u2() || uv.v1() >= uv.v2()) {
                    throw new IllegalStateException("UV escaped its atlas region: " + uv);
                }
            }
        }
        if (servings > 1) {
            var previous = FeastGeometry.create(name, servings - 1);
            if (!boxes.subList(0, previous.size()).equals(previous)) {
                throw new IllegalStateException("Taking a serving changed remaining food: " + name);
            }
        }
    }

    private static String model(String name, List<FeastGeometry.Box> boxes) {
        StringBuilder json = new StringBuilder("{\n  \"parent\": \"minecraft:block/block\",\n"
                + "  \"textures\": {\n    \"all\": \"lycanitesdelight:block/" + name
                + "\",\n    \"particle\": \"#all\"\n  },\n  \"elements\": [\n");
        for (int i = 0; i < boxes.size(); i++) {
            var box = boxes.get(i);
            json.append("    {\n      \"from\": ").append(vector(box.x1(), box.y1(), box.z1()))
                    .append(",\n      \"to\": ").append(vector(box.x2(), box.y2(), box.z2()))
                    .append(",\n      \"faces\": {\n");
            for (int f = 0; f < FACES.size(); f++) {
                String face = FACES.get(f);
                var uv = FeastGeometry.uv(box, face);
                json.append("        \"").append(face).append("\": { \"uv\": [")
                        .append(uv.u1()).append(", ").append(uv.v1()).append(", ")
                        .append(uv.u2()).append(", ").append(uv.v2())
                        .append("], \"texture\": \"#all\" }").append(f == FACES.size() - 1 ? "\n" : ",\n");
            }
            json.append("      }\n    }").append(i == boxes.size() - 1 ? "\n" : ",\n");
        }
        return json.append("  ]\n}\n").toString();
    }

    private static String vector(float x, float y, float z) {
        return String.format(Locale.ROOT, "[%.2f, %.2f, %.2f]", x, y, z);
    }

    private static String blockstate(String name) {
        StringBuilder json = new StringBuilder("{\n  \"variants\": {\n");
        for (int servings = 1; servings <= 4; servings++) {
            json.append("    \"servings=").append(servings).append("\": {\n      \"model\": \"lycanitesdelight:block/")
                    .append(FeastGeometry.modelName(name, servings)).append("\"\n    }")
                    .append(servings == 4 ? "\n" : ",\n");
        }
        return json.append("  }\n}\n").toString();
    }

    private static String loot(String name) {
        return """
                {
                  "type": "minecraft:block",
                  "pools": [
                    {
                      "bonus_rolls": 0.0,
                      "conditions": [{ "condition": "minecraft:survives_explosion" }],
                      "entries": [
                        {
                          "type": "minecraft:alternatives",
                          "children": [
                            {
                              "type": "minecraft:item",
                              "conditions": [
                                {
                                  "condition": "minecraft:block_state_property",
                                  "block": "lycanitesdelight:%1$s",
                                  "properties": { "servings": "4" }
                                }
                              ],
                              "name": "lycanitesdelight:%1$s"
                            },
                            { "type": "minecraft:item", "name": "minecraft:bowl" }
                          ]
                        }
                      ],
                      "rolls": 1.0
                    }
                  ],
                  "random_sequence": "lycanitesdelight:blocks/%1$s"
                }
                """.formatted(name);
    }

    private static void write(String relative, String json) throws IOException {
        Path path = output.resolve(relative);
        Files.createDirectories(path.getParent());
        Files.writeString(path, json);
    }
}
