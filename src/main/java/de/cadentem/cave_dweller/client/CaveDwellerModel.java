package de.cadentem.cave_dweller.client;

import de.cadentem.cave_dweller.CaveDweller;
import de.cadentem.cave_dweller.entities.CaveDwellerEntity;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;

import java.util.List;

public class CaveDwellerModel extends AnimatedGeoModel<CaveDwellerEntity> {
    @Override
    public ResourceLocation getModelLocation(CaveDwellerEntity ignored) {
        return new ResourceLocation(CaveDweller.MODID, "geo/cave_dweller.geo" + Utils.getTextureAppend() + ".json");
    }

    @Override
    public ResourceLocation getTextureLocation(CaveDwellerEntity ignored) {
        return new ResourceLocation(CaveDweller.MODID, "textures/entity/cave_dweller_texture" + Utils.getTextureAppend() + ".png");
    }

    @Override
    public ResourceLocation getAnimationFileLocation(CaveDwellerEntity ignored) {
        return new ResourceLocation(CaveDweller.MODID, "animations/cave_dweller.animation.json");
    }

    @Override
    public void setCustomAnimations(CaveDwellerEntity animatable, int instanceId, AnimationEvent animationEvent) {
        super.setCustomAnimations(animatable, instanceId, animationEvent);
        IBone head = this.getAnimationProcessor().getBone("head");
        if (head == null || animationEvent == null) {
            return;
        }
        List<EntityModelData> extra = animationEvent.getExtraDataOfType(EntityModelData.class);
        if (extra.isEmpty()) {
            return;
        }
        EntityModelData data = extra.get(0);
        head.setRotationX(data.headPitch * ((float) Math.PI / 180F));
        head.setRotationY(data.netHeadYaw * ((float) Math.PI / 180F));
    }
}
