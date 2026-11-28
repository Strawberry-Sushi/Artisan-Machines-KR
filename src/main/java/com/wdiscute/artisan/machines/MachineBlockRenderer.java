package com.wdiscute.artisan.machines;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wdiscute.artisan.ArtisanConfig;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public class MachineBlockRenderer implements BlockEntityRenderer<AbstractMachineBlockEntity>
{
    final BlockRenderDispatcher blockRenderer;

    public MachineBlockRenderer(BlockEntityRendererProvider.Context context)
    {
        blockRenderer = context.getBlockRenderDispatcher();
    }

    private static void box(VertexConsumer vc, PoseStack.Pose pose, float x0, float y0, float z0, float x1, float y1, float z1)
    {
        quad(vc, pose, 1f, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(vc, pose, 0.5f, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(vc, pose, 0.8f, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(vc, pose, 0.8f, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(vc, pose, 0.65f, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(vc, pose, 0.65f, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, float shade,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz)
    {
        float r = 0.33f * shade;
        float g = shade;
        float b = 0.33f * shade;

        vc.addVertex(pose, ax, ay, az).setColor(r, g, b, 1f);
        vc.addVertex(pose, bx, by, bz).setColor(r, g, b, 1f);
        vc.addVertex(pose, cx, cy, cz).setColor(r, g, b, 1f);
        vc.addVertex(pose, dx, dy, dz).setColor(r, g, b, 1f);
    }

    public static float[] squish(BlockPos pos, float partialTick, boolean upgraded)
    {
        double intensity = upgraded ? ArtisanConfig.BOB_AMOUNT_UPGRADED.get() : ArtisanConfig.BOB_AMOUNT.get();
        double angle = ((Minecraft.getInstance().gui.getGuiTicks() + (double) partialTick) + pos.getX() + pos.getZ()) * 0.3;
        float s = Mth.sin((float) (angle % (Math.PI * 2)));
        float sy = (float) (1f + s * 0.1f * intensity);
        float sxz = 1f / Mth.sqrt(sy);
        float hop = (float) (Math.max(0f, s) * 0.05f * intensity);
        return new float[]{sxz, sy, hop};
    }

    @Override
    public AABB getRenderBoundingBox(AbstractMachineBlockEntity blockEntity)
    {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 3, pos.getZ() + 1);
    }

    @Override
    public void render(AbstractMachineBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay)
    {
        Level level = blockEntity.getLevel();
        BlockState state = blockEntity.getBlockState();

        if (level == null || state.isAir())
            return;

        BlockPos pos = blockEntity.getBlockPos();

        if (state.getOptionalValue(AbstractMachineBlock.STATE).orElse(AbstractMachineBlock.State.IDLE).equals(AbstractMachineBlock.State.HARVESTABLE))
        {
            if (!ArtisanConfig.RENDER_HARVESTABLE_INDICATOR.get())
                return;

            float time = Minecraft.getInstance().gui.getGuiTicks() + partialTick + pos.getX() + pos.getZ();
            Vec3 offset = state.getBlock() instanceof AbstractMachineBlock amb ? amb.getExclamationOffset(state) : Vec3.ZERO;

            poseStack.pushPose();
            poseStack.translate(0.5 + offset.x, 1.1 + offset.y + Mth.sin(time * 0.1f) * 0.05, 0.5 + offset.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(time * 2));
            poseStack.scale(1 / 16f, 1 / 16f, 1 / 16f);

            VertexConsumer vc = bufferSource.getBuffer(RenderType.debugQuads());
            PoseStack.Pose pose = poseStack.last();
            box(vc, pose, -1, 0, -1, 1, 2, 1);
            box(vc, pose, -1, 3, -1, 1, 10, 1);

            poseStack.popPose();
            return;
        }

        if (!blockEntity.isWorking())
            return;

        poseStack.pushPose();

        //very squishy machine
        float[] a = squish(pos, partialTick, !blockEntity.upgrades.isEmpty());
        poseStack.translate(0.5, a[2], 0.5);
        poseStack.scale(a[0], a[1], a[0]);
        poseStack.translate(-0.5, 0, -0.5);

        tesselate(level, state, pos.above(), state.getSeed(pos), poseStack, bufferSource);

        BlockState above = level.getBlockState(pos.above());
        if (AbstractTallMachineBlock.isUpper(above))
        {
            poseStack.translate(0, 1, 0);
            tesselate(level, above, pos.above(2), state.getSeed(pos), poseStack, bufferSource);
        }

        poseStack.popPose();
    }

    private void tesselate(Level level, BlockState state, BlockPos pos, long seed, PoseStack poseStack, MultiBufferSource bufferSource)
    {
        RandomSource random = RandomSource.create(seed);
        BakedModel model = blockRenderer.getBlockModel(state);

        for (RenderType renderType : model.getRenderTypes(state, random, ModelData.EMPTY))
        {
            blockRenderer.getModelRenderer().tesselateBlock(
                    level,
                    model,
                    state,
                    pos,
                    poseStack,
                    bufferSource.getBuffer(RenderTypeHelper.getMovingBlockRenderType(renderType)),
                    true,
                    random,
                    seed,
                    OverlayTexture.NO_OVERLAY,
                    ModelData.EMPTY,
                    renderType);
        }
    }
}
