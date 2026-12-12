package com.yelf42.cropcritters.client.renderer.entity;

import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.layer.builtin.ItemInHandGeoLayer;
import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import com.yelf42.cropcritters.client.model.entity.AbstractCritterModel;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class AbstractCritterRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<AbstractCropCritterEntity, R> {
    public static final DataTicket<Identifier> TEXTURE_PATH = DataTicket.create("critter_texture_path", Identifier.class);
    public static final DataTicket<Component> DEBUG_LABEL = DataTicket.create("critter_debug_label", Component.class);

    private final Identifier texture;
    private final Identifier trustingTexture;

    public AbstractCritterRenderer(EntityRendererProvider.Context context, Identifier id, boolean basicAnimation) {
        this(context, id, basicAnimation, false, false);
    }

    public AbstractCritterRenderer(EntityRendererProvider.Context context, Identifier id, boolean basicAnimation, boolean holdingItem) {
        this(context, id, basicAnimation, holdingItem, false);
    }

    public AbstractCritterRenderer(EntityRendererProvider.Context context, Identifier id, boolean basicAnimation, boolean holdingItem, boolean glowMask) {
        super(context, new AbstractCritterModel(id, basicAnimation));
        this.texture = Identifier.fromNamespaceAndPath(CropCritters.MOD_ID,"textures/entity/critters/" + id.getPath() + ".png");
        this.trustingTexture = Identifier.fromNamespaceAndPath(CropCritters.MOD_ID,"textures/entity/critters/" + id.getPath() + "_trusting.png");
        if (holdingItem) {
            //addRenderLayer(new ItemInHandGeoLayer<>(this));
            withRenderLayer(new ItemInHandGeoLayer<>(context, this));
        }
        if (glowMask) {
            withRenderLayer(new AutoGlowingGeoLayer<>(this));
        }
    }

    @Override
    public Identifier getTextureLocation(R renderState) {
        return renderState.getOrDefaultGeckolibData(TEXTURE_PATH, texture);
    }

    @Override
    public void extractRenderState(AbstractCropCritterEntity entity, R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        entityRenderState.addGeckolibData(TEXTURE_PATH, entity.isTrusting() ? trustingTexture : texture);
        entityRenderState.addGeckolibData(DataTickets.IS_SHAKING, entity.isShaking());
        if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) {
            entityRenderState.addGeckolibData(DEBUG_LABEL, Component.literal("TimeTillWork: " + entity.getTicksUntilCanWork()).withStyle(ChatFormatting.AQUA));
        }
    }

    @Override
    protected void submitNameDisplay(R state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submitNameDisplay(state, poseStack, submitNodeCollector, camera);

        if (!CropCritters.CONFIG.displayTimeTillWorkInDebug) return;

        Component label = state.getOrDefaultGeckolibData(DEBUG_LABEL, (Supplier<Component>) () -> null);
        if (label != null) {
            Vec3 pos = new Vec3(0, state.boundingBoxHeight + 0.4, 0);
            submitNodeCollector.submitNameTag(poseStack, pos, 0, label,
                    !state.isDiscrete, state.lightCoords, camera);
        }
    }

    //    @Override
//    public void addRenderData(AbstractCropCritterEntity animatable, Void relatedObject, R renderState) {
//        super.addRenderData(animatable, relatedObject, renderState);
//        renderState.addGeckolibData(TEXTURE_PATH, animatable.isTrusting() ? trustingTexture : texture);
//    }
}
