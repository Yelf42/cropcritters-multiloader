package com.yelf42.cropcritters.config;

import com.mojang.authlib.GameProfile;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class CropCrittersFakePlayer {
    private static final String NAME = "CropCritPlayer";
    private static final GameProfile FALLBACK_PROFILE = new GameProfile(UUID.nameUUIDFromBytes(NAME.getBytes(StandardCharsets.UTF_8)), NAME);

    public static GameProfile getProfile(UUID ownerUUID) {
        if (ownerUUID == null) return FALLBACK_PROFILE;
        return new GameProfile(ownerUUID, NAME);
    }

    private CropCrittersFakePlayer() {}
}