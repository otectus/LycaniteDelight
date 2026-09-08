package com.lycanitedelight.content.block;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared, dependency-free feast geometry for block models, hitboxes and the standalone asset
 * generator. Each serving occupies one quadrant, so the model and collision shape lose the
 * same food when a serving is eaten. Coordinates and atlas UVs use Minecraft's 0..16 units.
 */
public final class FeastGeometry {
    private FeastGeometry() {}

    public static final List<String> NAMES = List.of("dragonfire_banquet",
            "abyssal_seafood_platter", "shadow_supper", "lushstone_garden_pie");

    /** The same five regions are used by every opaque 16x16 feast atlas. */
    public enum Surface {
        FOOD_TOP(0, 0, 8, 8), FOOD_SIDE(8, 0, 16, 8), TRAY(0, 8, 8, 16),
        DETAIL(8, 8, 16, 12), GARNISH(8, 12, 16, 16);

        public final int u1, v1, u2, v2;

        Surface(int u1, int v1, int u2, int v2) {
            this.u1 = u1;
            this.v1 = v1;
            this.u2 = u2;
            this.v2 = v2;
        }
    }

    public record Box(float x1, float y1, float z1, float x2, float y2, float z2,
                      Surface top, Surface side) {
        public Box {
            x1 = snap(x1);
            y1 = snap(y1);
            z1 = snap(z1);
            x2 = snap(x2);
            y2 = snap(y2);
            z2 = snap(z2);
        }

        private static float snap(float value) {
            return Math.round(value * 20) / 20f;
        }
    }

    public record UV(int u1, int v1, int u2, int v2) {}

    /**
     * Keep recognizable food-top art, but crop small faces instead of squeezing an entire
     * atlas patch onto every thin rim, bone and lattice strip. Texel-aligned crops also keep
     * the pixel scale coarse and consistent with the 16x16 inventory food sprites.
     */
    public static UV uv(Box box, String face) {
        Surface surface = face.equals("up") ? box.top() : box.side();
        if (surface == Surface.FOOD_TOP) {
            return new UV(surface.u1, surface.v1, surface.u2, surface.v2);
        }
        float width = switch (face) {
            case "up", "down", "north", "south" -> box.x2() - box.x1();
            case "east", "west" -> box.z2() - box.z1();
            default -> throw new IllegalArgumentException("Unknown face: " + face);
        };
        float height = face.equals("up") || face.equals("down")
                ? box.z2() - box.z1() : box.y2() - box.y1();
        int scale = surface == Surface.TRAY ? 1 : 2;
        int sampleWidth = Math.min(surface.u2 - surface.u1, Math.max(1, Math.round(width * scale)));
        int sampleHeight = Math.min(surface.v2 - surface.v1, Math.max(1, Math.round(height * scale)));
        int u = surface.u1 + (surface.u2 - surface.u1 - sampleWidth) / 2;
        int v = surface.v1 + (surface.v2 - surface.v1 - sampleHeight) / 2;
        return new UV(u, v, u + sampleWidth, v + sampleHeight);
    }

    public static String modelName(String name, int servings) {
        return servings == 4 ? name : name + "_servings_" + servings;
    }

    public static List<Box> create(String name, int servings) {
        if (!NAMES.contains(name)) throw new IllegalArgumentException("Unknown feast: " + name);
        if (servings < 1 || servings > 4) throw new IllegalArgumentException("Servings: " + servings);
        List<Box> boxes = new ArrayList<>();
        tray(boxes);
        // A fixed quadrant order makes every serving decrement visually obvious.
        float[][] quadrants = {{2.75f, 2.75f}, {2.75f, 8.25f}, {8.25f, 2.75f}, {8.25f, 8.25f}};
        for (int portion = 0; portion < servings; portion++) {
            float x = quadrants[portion][0];
            float z = quadrants[portion][1];
            switch (name) {
                case "dragonfire_banquet" -> roast(boxes, x, z);
                case "abyssal_seafood_platter" -> seafood(boxes, x, z);
                case "shadow_supper" -> mushrooms(boxes, x, z);
                case "lushstone_garden_pie" -> pie(boxes, x, z);
                default -> throw new IllegalArgumentException("Unknown feast: " + name);
            }
        }
        return List.copyOf(boxes);
    }

    private static void tray(List<Box> b) {
        // A stepped, nearly round platter. Adjacent slabs avoid overlapping top faces.
        solid(b, 1, 0, 3, 15, 0.75f, 13, Surface.TRAY);
        solid(b, 3, 0, 1, 13, 0.75f, 3, Surface.TRAY);
        solid(b, 3, 0, 13, 13, 0.75f, 15, Surface.TRAY);
        solid(b, 2, 0, 2, 3, 0.75f, 3, Surface.TRAY);
        solid(b, 13, 0, 2, 14, 0.75f, 3, Surface.TRAY);
        solid(b, 2, 0, 13, 3, 0.75f, 14, Surface.TRAY);
        solid(b, 13, 0, 13, 14, 0.75f, 14, Surface.TRAY);
        solid(b, 3, 0.75f, 1, 13, 1.5f, 2, Surface.TRAY);
        solid(b, 3, 0.75f, 14, 13, 1.5f, 15, Surface.TRAY);
        solid(b, 1, 0.75f, 3, 2, 1.5f, 13, Surface.TRAY);
        solid(b, 14, 0.75f, 3, 15, 1.5f, 13, Surface.TRAY);
        solid(b, 2, 0.75f, 2, 3, 1.5f, 3, Surface.TRAY);
        solid(b, 13, 0.75f, 2, 14, 1.5f, 3, Surface.TRAY);
        solid(b, 2, 0.75f, 13, 3, 1.5f, 14, Surface.TRAY);
        solid(b, 13, 0.75f, 13, 14, 1.5f, 14, Surface.TRAY);
    }

    private static void roast(List<Box> b, float x, float z) {
        food(b, x + 0.35f, 0.75f, z + 0.6f, x + 4.2f, 3.15f, z + 3.8f);
        food(b, x + 0.85f, 3.15f, z + 1.1f, x + 3.7f, 4.25f, z + 3.3f);
        solid(b, x + 1.65f, 1.5f, z + 3.8f, x + 2.4f, 2.2f, z + 4.7f, Surface.DETAIL);
        solid(b, x + 1.25f, 1.5f, z + 4.5f, x + 2, 2.3f, z + 5, Surface.DETAIL);
        solid(b, x + 2.05f, 1.5f, z + 4.5f, x + 2.8f, 2.3f, z + 5, Surface.DETAIL);
        // A parsley leaf at the side and a little pepper on the glazed roast.
        solid(b, x + 0.2f, 0.75f, z + 0.05f, x + 1.8f, 1, z + 0.6f, Surface.GARNISH);
        solid(b, x + 2.2f, 4.25f, z + 1.7f, x + 2.8f, 4.5f, z + 2.3f, Surface.GARNISH);
    }

    private static void seafood(List<Box> b, float x, float z) {
        food(b, x + 0.2f, 0.75f, z + 0.5f, x + 3.85f, 2.05f, z + 2.45f);
        food(b, x + 0.65f, 2.05f, z + 0.85f, x + 3.35f, 2.7f, z + 2.1f);
        solid(b, x + 3.85f, 0.9f, z + 0.2f, x + 4.65f, 1.55f, z + 2.75f, Surface.DETAIL);
        // Three stepped sections make a curled prawn beside the fish fillet.
        food(b, x + 0.75f, 0.75f, z + 3, x + 2.3f, 1.85f, z + 4.35f);
        food(b, x + 2.3f, 0.75f, z + 3.4f, x + 3.4f, 1.65f, z + 4.55f);
        solid(b, x + 3.4f, 0.75f, z + 3.75f, x + 4.05f, 1.25f, z + 4.4f, Surface.DETAIL);
        solid(b, x + 0.2f, 0.75f, z + 2.65f, x + 1.5f, 1, z + 3, Surface.GARNISH);
        solid(b, x + 4.2f, 0.75f, z + 3.5f, x + 4.75f, 1.2f, z + 4.6f, Surface.GARNISH);
    }

    private static void mushrooms(List<Box> b, float x, float z) {
        food(b, x + 0.35f, 0.75f, z + 0.45f, x + 4.3f, 1.45f, z + 4.3f);
        solid(b, x + 1.5f, 1.45f, z + 1.5f, x + 2.3f, 3, z + 2.3f, Surface.DETAIL);
        food(b, x + 0.45f, 3, z + 0.45f, x + 3.35f, 3.7f, z + 3.35f);
        food(b, x + 0.95f, 3.7f, z + 0.95f, x + 2.85f, 4.1f, z + 2.85f);
        solid(b, x + 3.45f, 1.45f, z + 3.45f, x + 3.95f, 2.25f, z + 3.95f, Surface.DETAIL);
        food(b, x + 2.95f, 2.25f, z + 2.95f, x + 4.45f, 2.85f, z + 4.45f);
        solid(b, x + 0.1f, 1.45f, z + 3.45f, x + 1.7f, 1.65f, z + 3.9f, Surface.GARNISH);
        solid(b, x + 1.65f, 4.1f, z + 1.45f, x + 2.25f, 4.3f, z + 1.95f, Surface.GARNISH);
    }

    private static void pie(List<Box> b, float x, float z) {
        solid(b, x + 0.1f, 0.75f, z + 0.1f, x + 4.9f, 1.25f, z + 4.9f, Surface.DETAIL);
        food(b, x + 0.1f, 1.25f, z + 0.1f, x + 4.9f, 2.95f, z + 4.9f);
        // Separate lattice levels avoid coplanar intersections at the crossings.
        solid(b, x + 0.65f, 2.95f, z + 0.1f, x + 1.25f, 3.3f, z + 4.9f, Surface.DETAIL);
        solid(b, x + 3.65f, 2.95f, z + 0.1f, x + 4.25f, 3.3f, z + 4.9f, Surface.DETAIL);
        solid(b, x + 0.1f, 3.3f, z + 0.65f, x + 4.9f, 3.55f, z + 1.25f, Surface.DETAIL);
        solid(b, x + 0.1f, 3.3f, z + 3.65f, x + 4.9f, 3.55f, z + 4.25f, Surface.DETAIL);
        solid(b, x + 1.9f, 2.95f, z + 2.1f, x + 3.2f, 3.2f, z + 2.7f, Surface.GARNISH);
        solid(b, x + 2.4f, 3.2f, z + 1.8f, x + 2.8f, 3.4f, z + 3, Surface.GARNISH);
    }

    private static void food(List<Box> boxes, float x1, float y1, float z1,
                             float x2, float y2, float z2) {
        boxes.add(new Box(x1, y1, z1, x2, y2, z2, Surface.FOOD_TOP, Surface.FOOD_SIDE));
    }

    private static void solid(List<Box> boxes, float x1, float y1, float z1,
                              float x2, float y2, float z2, Surface surface) {
        boxes.add(new Box(x1, y1, z1, x2, y2, z2, surface, surface));
    }
}
