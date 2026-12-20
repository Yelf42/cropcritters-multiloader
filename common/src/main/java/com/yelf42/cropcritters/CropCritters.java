package com.yelf42.cropcritters;

import com.yelf42.cropcritters.area_affectors.AffectorPositions;
import com.yelf42.cropcritters.config.CropCrittersConfig;
import com.yelf42.cropcritters.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CropCritters {

    public static final String MOD_ID = "cropcritters";
    public static final String MOD_NAME = "Crop Critters";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);
    public static final String[] INT_TO_ROMAN = {" ", " I", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X"};
    public static CropCrittersConfig CONFIG;

    // TAGS
    public static final TagKey<EntityType<?>> WITHERING_SPITEWEED_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, identifier( "withering_spiteweed_immune"));
    public static final TagKey<EntityType<?>> WAFTGRASS_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, identifier( "waftgrass_immune"));
    public static final TagKey<EntityType<?>> CRIMSON_THORNWEED_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, identifier( "crimson_thornweed_immune"));
    public static final TagKey<EntityType<?>> CRAWL_THISTLE_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, identifier( "crawl_thistle_immune"));

    public static final TagKey<EntityType<?>> CROP_CRITTERS = TagKey.create(Registries.ENTITY_TYPE, identifier( "crop_critters"));
    public static final TagKey<EntityType<?>> SCARE_CRITTERS = TagKey.create(Registries.ENTITY_TYPE, identifier( "scare_critters"));
    public static final TagKey<EntityType<?>> UNDEAD = TagKey.create(Registries.ENTITY_TYPE, identifier( "undead"));
    public static final TagKey<EntityType<?>> HAS_LOST_SOUL = TagKey.create(Registries.ENTITY_TYPE, identifier( "has_lost_soul"));

    public static final TagKey<Block> UNDERWATER_STRANGE_FERTILIZERS = TagKey.create(Registries.BLOCK, identifier( "underwater_strange_fertilizers"));
    public static final TagKey<Block> ON_LAND_COMMON_STRANGE_FERTILIZERS = TagKey.create(Registries.BLOCK, identifier( "on_land_common_strange_fertilizers"));
    public static final TagKey<Block> ON_LAND_RARE_STRANGE_FERTILIZERS = TagKey.create(Registries.BLOCK, identifier( "on_land_rare_strange_fertilizers"));
    public static final TagKey<Block> ON_NYLIUM_STRANGE_FERTILIZERS = TagKey.create(Registries.BLOCK, identifier( "on_nylium_strange_fertilizers"));
    public static final TagKey<Block> ON_MYCELIUM_STRANGE_FERTILIZERS = TagKey.create(Registries.BLOCK, identifier( "on_mycelium_strange_fertilizers"));
    public static final TagKey<Block> IGNORE_STRANGE_FERTILIZERS = TagKey.create(Registries.BLOCK, identifier( "ignore_strange_fertilizers"));
    public static final TagKey<Block> WEEDS = TagKey.create(Registries.BLOCK, identifier( "weeds"));
    public static final TagKey<Block> PATH_PENALTY_WEEDS = TagKey.create(Registries.BLOCK, identifier( "path_penalty_weeds"));
    public static final TagKey<Block> SPORES_INFECT = TagKey.create(Registries.BLOCK, identifier( "spores_infectable"));
    public static final TagKey<Block> IMMUNE_PLANTS = TagKey.create(Registries.BLOCK, identifier( "immune_plants"));
    public static final TagKey<Block> SNOW_FALL_KILLS = TagKey.create(Registries.BLOCK, identifier( "snow_fall_kills"));
    public static final TagKey<Block> GROWS_NETHER_WEEDS = TagKey.create(Registries.BLOCK, identifier( "grows_nether_weeds"));
    public static final TagKey<Block> CHOPPABLE_BLOCKS = TagKey.create(Registries.BLOCK, identifier( "choppable_blocks"));
    public static final TagKey<Block> COCOA_INTERACT_HARVEST = TagKey.create(Registries.BLOCK, identifier( "cocoa_interact_harvest"));

    public static final TagKey<Item> ILLEGAL_SEED_BALL_PLANTS = TagKey.create(Registries.ITEM, identifier( "illegal_seed_ball_plants"));

    public static void init() {
        CONFIG = CropCrittersConfig.createToml(Services.PLATFORM.getConfigPath(), "", "crop-critters-config-2", CropCrittersConfig.class);
    }

    public static ResourceLocation identifier(String path) {
        return new ResourceLocation(CropCritters.MOD_ID, path);
    }

    public static AffectorPositions getAffectorPositions(ServerLevel world) {
        return Services.PLATFORM.getAffectorPositions(world);
    }

    public static void setAffectorPositions(ServerLevel world, AffectorPositions positions) {
        Services.PLATFORM.setAffectorPositions(world, positions);
    }

    public static float clamp(float value, float min, float max) {
        return Math.min(Math.max(value, min), max);
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

}