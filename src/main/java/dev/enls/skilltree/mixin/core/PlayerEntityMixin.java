package dev.enls.skilltree.mixin.core;

import dev.enls.skilltree.core.SkillData;
import dev.enls.skilltree.core.SkillHolder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements SkillHolder {
    @Unique
    private final SkillData skilltree$skills = new SkillData();

    @Override
    public SkillData skilltree$getSkills() {
        return skilltree$skills;
    }

    @Inject(method = "writeCustomDataToTag", at = @At("TAIL"))
    private void skilltree$write(CompoundTag tag, CallbackInfo ci) {
        tag.put("SkillTree", skilltree$skills.toTag());
    }

    @Inject(method = "readCustomDataFromTag", at = @At("TAIL"))
    private void skilltree$read(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("SkillTree", 10)) skilltree$skills.fromTag(tag.getCompound("SkillTree"));
    }
}
