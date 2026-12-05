package ru.kpss111.improvedbackpacksaddon.render;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.kpss111.improvedbackpacksaddon.block.AddonBlocks;
import ru.kpss111.improvedbackpacksaddon.block.BlockSewingSpool;
import ru.kpss111.improvedbackpacksaddon.entity.EntitySewingSpool;

@SideOnly(Side.CLIENT)
public class RenderSewingSpool extends Render<EntitySewingSpool> {
    private static final double MODEL_CENTER = 12.5D / 16.0D;

    public RenderSewingSpool(RenderManager renderManager) {
        super(renderManager);
        shadowSize = 0.0F;
    }

    @Override
    public void doRender(EntitySewingSpool entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {
        EnumFacing face = entity.getAttachedFace();
        IBlockState state = AddonBlocks.sewingSpool.getDefaultState()
                .withProperty(BlockSewingSpool.LEVEL, entity.getLevel())
                .withProperty(BlockSewingSpool.FACING, EnumFacing.NORTH);

        GlStateManager.pushMatrix();
        GlStateManager.translate(
                x + face.getFrontOffsetX() * EntitySewingSpool.SURFACE_OFFSET,
                y + face.getFrontOffsetY() * EntitySewingSpool.SURFACE_OFFSET,
                z + face.getFrontOffsetZ() * EntitySewingSpool.SURFACE_OFFSET);

        // Rotate the model's local +Y axis so its base follows the hit surface.
        switch (face) {
            case DOWN:
                GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
                break;
            case NORTH:
                GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case SOUTH:
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case WEST:
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case EAST:
                GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
                break;
            default:
                break;
        }

        // Keep the item's orientation relative to the mounted surface.
        GlStateManager.rotate(entityYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-MODEL_CENTER, 0.0D, -MODEL_CENTER);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        bindEntityTexture(entity);
        // renderBlockBrightness() applies an additional 90-degree Y rotation internally.
        // This entity renderer has already positioned/oriented the baked model, so call the
        // model renderer directly to avoid the extra 25-pixel pivot displacement.
        net.minecraft.client.renderer.BlockRendererDispatcher dispatcher =
                Minecraft.getMinecraft().getBlockRendererDispatcher();
        IBakedModel model = dispatcher.getModelForState(state);
        // Unlike renderModelBrightness(), this method does not apply the extra 90-degree
        // Y rotation. That hidden rotation moved the rendered geometry away from its hitbox.
        dispatcher.getBlockModelRenderer().renderModelBrightnessColor(
                state, model, 1.0F, 1.0F, 1.0F, 1.0F);

        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySewingSpool entity) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }
}
