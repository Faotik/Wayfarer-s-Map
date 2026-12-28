package WayFarMap.client.gui.ui;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** Full-color artwork for the world map controls. The original masks still define layout and custom theme keys. */
public final class MapIcons {

    private static final ResourceLocation ATLAS = new ResourceLocation("wayfarmap", "textures/gui/map_controls.png");

    // art/map-controls.svg has four copies of the same seven rows, at 1x through 4x.
    // Small menu symbols occupy the middle eight pixels of a cell.
    private static final int COLUMNS = 8, CELL = 12, WIDTH = 384, HEIGHT = 840;
    private static final int[] TOP = { 0, 84, 252, 504 };
    private static final Map<String[], Integer> SLOTS = new IdentityHashMap<>();

    static {
        String[][] icons = { Icons.MAP2D, Icons.ISO, Icons.NO_PLANTS, Icons.TOPO, Icons.BIOMES, Icons.CHUNKLOAD,
            Icons.SETTINGS, Icons.WAYPOINTS, Icons.STATS, Icons.CAMERA, Icons.ADDONS, Icons.CLOSE, Icons.HELP,
            Icons.ABOUT, Icons.GRID, Icons.CAVES, Icons.DAY_NIGHT, Icons.DAY, Icons.NIGHT, Icons.FOLLOW, Icons.TEAM,
            Icons.ORE, Icons.SMALL_DROP, Icons.CLAIM, Icons.POWER, Icons.NODE, Icons.WIRELESS, Icons.CHARGER,
            Icons.DRONE, Icons.REPELLATOR, Icons.SMOG, Icons.CHUNK_TIME, Icons.CHUNK_LOADED, Icons.FLIGHT,
            Icons.SMALL_CURSOR, Icons.SMALL_TREE, Icons.SMALL_CAVE, Icons.SMALL_FLAG, Icons.SMALL_PERSON,
            Icons.SMALL_QUEUE, Icons.SMALL_UP, Icons.SMALL_PLUS, Icons.SMALL_TRASH, Icons.SMALL_PENCIL,
            Icons.SMALL_CHAT, Icons.SMALL_COPY, Icons.SMALL_PASTE, Icons.SMALL_CHECK, Icons.SMALL_PIN, Icons.SMALL_DISK,
            Icons.SMALL_DIAMOND };
        for (int i = 0; i < icons.length; i++) {
            SLOTS.put(icons[i], i);
        }
    }

    private MapIcons() {}

    /** Same origin as Icons.draw. Explicit theme sprites take precedence and keep their original tint and bounds. */
    public static void draw(String[] icon, int x, int y, int color, float opacity) {
        Integer slot = SLOTS.get(icon);
        if (slot == null || Skin.icon(icon) != null) {
            Icons.draw(icon, x, y, color);
            return;
        }

        int scale = Math.min(ScaledScreen.currentFactor(), TOP.length);
        int size = CELL * scale;
        int u = slot % COLUMNS * size;
        int v = TOP[scale - 1] + slot / COLUMNS * size;
        int left = x + (Icons.width(icon) + 1) / 2 - CELL / 2;
        int top = y + (icon.length + 1) / 2 - CELL / 2;
        double u0 = (double) u / WIDTH, u1 = (double) (u + size) / WIDTH;
        double v0 = (double) v / HEIGHT, v1 = (double) (v + size) / HEIGHT;

        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(ATLAS);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glColor4f(1, 1, 1, opacity);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(left, top + CELL, 0, u0, v1);
        t.addVertexWithUV(left + CELL, top + CELL, 0, u1, v1);
        t.addVertexWithUV(left + CELL, top, 0, u1, v0);
        t.addVertexWithUV(left, top, 0, u0, v0);
        t.draw();
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glDisable(GL11.GL_BLEND);
    }
}
