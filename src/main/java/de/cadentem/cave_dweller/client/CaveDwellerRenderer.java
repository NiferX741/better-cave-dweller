package de.cadentem.cave_dweller.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

public class CaveDwellerRenderer extends GeoEntityRenderer<CaveDwellerEntity> {
    public CaveDwellerRenderer(EntityRendererManager manager) {
        super(manager, new CaveDwellerModel());
        this.shadowRadius = 0.3F;
        this.addLayer(new CaveDwellerEyesLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(CaveDwellerEntity instance) {
        return new ResourceLocation(CaveDweller.MODID, "textures/entity/cave_dweller_texture" + Utils.getTextureAppend() + ".png");
    }

    @Override
    public void render(CaveDwellerEntity entity, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int packedLight) {
        stack.pushPose();
        float scale = entity.isBaby() ? 0.1F : 1.3F;
        stack.scale(scale, scale, scale);
        super.render(entity, yaw, partialTicks, stack, buffer, packedLight);
        stack.popPose();
    }
}
