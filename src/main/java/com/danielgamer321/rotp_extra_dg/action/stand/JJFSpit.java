package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.damaging.projectile.JJFSpitEntity;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;

public class JJFSpit extends StandAction {

    public JJFSpit(Builder builder) {
        super(builder);
    }

    @Override
    protected void perform(World world, LivingEntity user, IStandPower power, ActionTarget target) {
        if (!world.isClientSide()) {
            JJFSpitEntity spit = new JJFSpitEntity(user, world);
            spit.shootFromRotation(user, 1.5F, 2.5F);
            if (!user.isSilent()) {
                world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.LLAMA_SPIT, user.getSoundSource(),
                        1.0F, 1.0F + (user.getRandom().nextFloat() - user.getRandom().nextFloat()) * 0.2F);
            }
            world.addFreshEntity(spit);
        }
    }

}
