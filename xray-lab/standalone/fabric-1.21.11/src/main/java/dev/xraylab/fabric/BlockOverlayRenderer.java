package dev.xraylab.fabric;

import dev.xraylab.core.BlockRule;
import dev.xraylab.core.XrayConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight client-side highlight pass.
 *
 * It only reads BlockState values already present in the local client world.
 * It does not send queries, alter packets, or reconstruct server-hidden blocks.
 */
final class BlockOverlayRenderer {
    private static final int SCAN_INTERVAL_TICKS = 10;
    private static final int MAX_SCAN_RADIUS = 24;
    private static final int MAX_HIGHLIGHTS = 4096;
    private static int ticksUntilScan;
    private static List<Highlight> highlights = List.of();

    private BlockOverlayRenderer() {}

    static void register() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(BlockOverlayRenderer::render);
    }

    static void tick(Minecraft client, XrayConfig config) {
        if (!config.enabled() || client.level == null || client.player == null) {
            highlights = List.of();
            ticksUntilScan = 0;
            return;
        }

        if (ticksUntilScan-- > 0) return;
        ticksUntilScan = SCAN_INTERVAL_TICKS;

        int radius = Math.min(config.renderDistance(), MAX_SCAN_RADIUS);
        int radiusSquared = radius * radius;
        BlockPos origin = BlockPos.containing(client.player.getX(), client.player.getY(), client.player.getZ());
        List<Highlight> found = new ArrayList<>();
        List<BlockRule> rules = config.rules();

        for (int x = -radius; x <= radius && found.size() < MAX_HIGHLIGHTS; x++) {
            for (int y = -radius; y <= radius && found.size() < MAX_HIGHLIGHTS; y++) {
                for (int z = -radius; z <= radius && found.size() < MAX_HIGHLIGHTS; z++) {
                    if (x * x + y * y + z * z > radiusSquared) continue;
                    BlockPos pos = origin.offset(x, y, z);
                    BlockState state = client.level.getBlockState(pos);
                    String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                    for (BlockRule rule : rules) {
                        if (rule.matches(blockId)) {
                            found.add(new Highlight(pos.immutable(), rule.argb()));
                            break;
                        }
                    }
                }
            }
        }
        highlights = List.copyOf(found);
    }

    private static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        XrayConfig config = XrayLabClient.config();
        if (config == null || !config.enabled() || highlights.isEmpty()
            || client.level == null || client.player == null) return;

        Vec3 camera = client.gameRenderer.getMainCamera().getPosition();
        PoseStack matrices = context.matrices();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        MultiBufferSource consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderTypes.LINES);
        PoseStack.Pose pose = matrices.last();
        float opacity = config.opacity();

        for (Highlight highlight : highlights) {
            int color = highlight.argb();
            int alpha = Math.round(((color >>> 24) & 0xFF) * opacity);
            int red = (color >>> 16) & 0xFF;
            int green = (color >>> 8) & 0xFF;
            int blue = color & 0xFF;
            drawBox(lines, pose, highlight.pos(), red, green, blue, alpha);
        }

        matrices.popPose();
    }

    private static void drawBox(VertexConsumer out, PoseStack.Pose pose, BlockPos pos,
                                int red, int green, int blue, int alpha) {
        float x0 = pos.getX() + 0.002f;
        float y0 = pos.getY() + 0.002f;
        float z0 = pos.getZ() + 0.002f;
        float x1 = pos.getX() + 0.998f;
        float y1 = pos.getY() + 0.998f;
        float z1 = pos.getZ() + 0.998f;

        line(out, pose, x0, y0, z0, x1, y0, z0, red, green, blue, alpha);
        line(out, pose, x1, y0, z0, x1, y0, z1, red, green, blue, alpha);
        line(out, pose, x1, y0, z1, x0, y0, z1, red, green, blue, alpha);
        line(out, pose, x0, y0, z1, x0, y0, z0, red, green, blue, alpha);
        line(out, pose, x0, y1, z0, x1, y1, z0, red, green, blue, alpha);
        line(out, pose, x1, y1, z0, x1, y1, z1, red, green, blue, alpha);
        line(out, pose, x1, y1, z1, x0, y1, z1, red, green, blue, alpha);
        line(out, pose, x0, y1, z1, x0, y1, z0, red, green, blue, alpha);
        line(out, pose, x0, y0, z0, x0, y1, z0, red, green, blue, alpha);
        line(out, pose, x1, y0, z0, x1, y1, z0, red, green, blue, alpha);
        line(out, pose, x1, y0, z1, x1, y1, z1, red, green, blue, alpha);
        line(out, pose, x0, y0, z1, x0, y1, z1, red, green, blue, alpha);
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             int red, int green, int blue, int alpha) {
        out.addVertex(pose, x0, y0, z0).setColor(red, green, blue, alpha);
        out.addVertex(pose, x1, y1, z1).setColor(red, green, blue, alpha);
    }

    private record Highlight(BlockPos pos, int argb) {}
}
