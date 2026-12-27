package io.github.fishyumc.multidyna.mixin.client;

import com.cobblemon.mod.common.battles.ShowdownMoveset;
import io.github.fishyumc.multidyna.client.MultiDynaClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * In a double battle the battle screen hides a gimmick once a Pokemon earlier in the turn picked it.
 * When the server allows it, Dynamax is kept off that list so the second Pokemon can pick it too.
 */
@Mixin(value = ShowdownMoveset.class, remap = false)
public abstract class ShowdownMovesetMixin {
    @Inject(method = "getPendingGimmickUsedThisTurn", at = @At("RETURN"), remap = false)
    private void multidyna$keepDynamaxAvailable(CallbackInfoReturnable<List<ShowdownMoveset.Gimmick>> cir) {
        if (MultiDynaClient.allowSameTurn) {
            cir.getReturnValue().remove(ShowdownMoveset.Gimmick.DYNAMAX);
        }
    }
}
