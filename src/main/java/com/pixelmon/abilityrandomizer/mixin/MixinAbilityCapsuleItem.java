package com.pixelmon.abilityrandomizer.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.pixelmon.abilityrandomizer.config.ConfigProxy;
import com.pixelmon.abilityrandomizer.config.ConfigProxy.Mode;
import com.pixelmon.abilityrandomizer.core.AbilityRandomizerEngine;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.comm.ChatHandler;
import com.pixelmonmod.pixelmon.comm.EnumUpdateType;
import com.pixelmonmod.pixelmon.entities.pixelmon.PixelmonEntity;
import com.pixelmonmod.pixelmon.items.AbilityCapsuleItem;

import net.minecraft.world.entity.player.Player;

/**
 * In Mode 2 (fully random), a Pokemon's ability is not drawn from any species-specific pool - it
 * can be literally any legal ability. Pixelmon's own {@code AbilityCapsuleItem.useOnEntity()}
 * gates on the SPECIES' vanilla regular-ability count ({@code numStandard >= 2}), which is
 * meaningless once Mode 2 is active: many single-ability species (every Gen 1 starter, Pikachu,
 * ...) would otherwise always report "no effect" even though Mode 2 has no such restriction.
 *
 * <p>When Mode 2 is active this bypasses Pixelmon's vanilla eligibility check entirely and gives
 * the Pokemon a fresh random ability directly via {@link AbilityRandomizerEngine#rerollFullyRandomAbility}.
 * Mode 1 and vanilla mode are untouched - the original method runs exactly as before.</p>
 *
 * <p>{@code remap = false} because the target is a Pixelmon class.</p>
 */
@Mixin(AbilityCapsuleItem.class)
public abstract class MixinAbilityCapsuleItem {

    @Inject(method = "useOnEntity", at = @At("HEAD"), cancellable = true, remap = false)
    private void abilityRandomizer$mode2Override(PixelmonEntity pixelmon, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (ConfigProxy.effectiveMode() != Mode.FULLY_RANDOM) {
            return; // Mode 1 / vanilla - let Pixelmon's own logic run unmodified.
        }
        Pokemon pokemon = pixelmon.getPokemon();
        if (pokemon == null) {
            return;
        }
        boolean changed = AbilityRandomizerEngine.rerollFullyRandomAbility(pokemon);
        if (changed) {
            pixelmon.update(new EnumUpdateType[]{EnumUpdateType.Ability});
            ChatHandler.sendChat(player, "pixelmon.interaction.abilitycapsule", pixelmon.getNickname(),
                pokemon.getAbility().getTranslatedName());
        } else {
            ChatHandler.sendChat(player, "pixelmon.interaction.noeffect");
        }
        cir.setReturnValue(changed);
    }
}
