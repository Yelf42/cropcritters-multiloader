package com.yelf42.cropcritters.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.client.model.entity.AbstractCritterModel;
import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class AbstractCritterRenderer extends GeoEntityRenderer<AbstractCropCritterEntity> {
    private final ResourceLocation texture;
    private final ResourceLocation trustingTexture;

    public AbstractCritterRenderer(EntityRendererProvider.Context context, ResourceLocation id, boolean basicAnimation) {
        this(context, id, basicAnimation, false, false);
    }

    public AbstractCritterRenderer(EntityRendererProvider.Context context, ResourceLocation id, boolean basicAnimation, boolean holdingItem) {
        this(context, id, basicAnimation, holdingItem, false);
    }

    public AbstractCritterRenderer(EntityRendererProvider.Context context, ResourceLocation id, boolean basicAnimation, boolean holdingItem, boolean glowMask) {
        super(context, new AbstractCritterModel(id, basicAnimation));

        this.texture = ResourceLocation.fromNamespaceAndPath(CropCritters.MOD_ID, "textures/entity/critters/" + id.getPath() + ".png");

        this.trustingTexture = ResourceLocation.fromNamespaceAndPath(CropCritters.MOD_ID, "textures/entity/critters/" + id.getPath() + "_trusting.png");

        if (holdingItem) {
            addRenderLayer(new BlockAndItemGeoLayer<>(this, (bone, entity) -> switch (bone.getName()) {
                case "RightHandItem" -> entity.getMainHandItem();
                case "LeftHandItem" -> entity.getOffhandItem();
                default -> null;
            }, (bone, entity) -> null) {
                @Override
                protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, AbstractCropCritterEntity entity) {
                    return bone.getName().equals("LeftHandItem") ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
                }
            });
        }

        if (glowMask) {
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractCropCritterEntity entity) {
        return entity.isTrusting() ? trustingTexture : texture;
    }

    @Override
    public void render(AbstractCropCritterEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);

        if (!CropCritters.CONFIG.displayTimeTillWorkInDebug || !Minecraft.getInstance().getDebugOverlay().showDebugScreen()) {
            return;
        }

        Component label = Component.literal("TimeTillWork: " + entity.getTicksUntilCanWork()).withStyle(ChatFormatting.AQUA);

        poseStack.pushPose();
        try {
            poseStack.translate(0, -0.1, 0);

            renderNameTag(entity, label, poseStack, bufferSource, packedLight, partialTick);
        } finally {
            poseStack.popPose();
        }
    }
}