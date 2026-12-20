package com.yelf42.cropcritters.mixin;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.registry.ModItems;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "killedEntity", at = @At("HEAD"))
    public void dropLostSouls(ServerLevel world, LivingEntity killedEntity, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        ItemStack stack = player.getMainHandItem();

        if (killedEntity.getType().is(CropCritters.HAS_LOST_SOUL)) {
            int dropChance = CropCritters.CONFIG.lostSoulDropChance;

            // Hoe +| Critter
            if (stack.is(ItemTags.HOES)) {
                dropChance += CropCritters.CONFIG.lostSoulDropChance;
                dropChance += (killedEntity.getType().is(CropCritters.CROP_CRITTERS)) ? CropCritters.CONFIG.lostSoulDropChance : 0;
            }

            // Silk Touch
            dropChance += (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0) ? 2 * CropCritters.CONFIG.lostSoulDropChance : 0;


            // Looting
            dropChance += (CropCritters.CONFIG.lostSoulDropChance / 2) * (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MOB_LOOTING, stack));


            if (world.random.nextInt(100) + 1 < dropChance) {
                Vec3 pos = killedEntity.position();
                ItemEntity ls = new ItemEntity(world, pos.x, pos.y, pos.z, new ItemStack(ModItems.LOST_SOUL));
                ls.setDefaultPickUpDelay();
                world.addFreshEntity(ls);
            }
        }
    }

}
