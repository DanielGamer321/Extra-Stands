package com.danielgamer321.rotp_extra_dg.client.render.entity.pose;

import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.client.render.entity.model.stand.StandEntityModel;
import com.github.standobyte.jojo.client.render.entity.pose.IModelPose;
import com.github.standobyte.jojo.client.render.entity.pose.anim.barrage.ArmsBarrageAnimation;
import com.github.standobyte.jojo.client.render.entity.pose.anim.barrage.BarrageSwingsHolder;
import com.github.standobyte.jojo.client.render.entity.pose.anim.barrage.StandArmBarrageSwing;
import com.github.standobyte.jojo.entity.stand.StandEntity;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;

public class StandPoseAnimation <T extends StandEntity> extends ArmsBarrageAnimation<T, StandEntityModel<T>> {
    private final Hand standArm;

    public StandPoseAnimation(StandEntityModel<T> model, IModelPose<T> loop, IModelPose<T> recovery, float loopLen, Hand standArm) {
        super(model, loop, recovery, loopLen);
        this.standArm = standArm;
    }

    @Override
    protected boolean switchesArms() {
        return false;
    }

    @Override
    public BarrageSwingsHolder<T, StandEntityModel<T>> getBarrageSwingsHolder(T entity) {
        return (BarrageSwingsHolder<T, StandEntityModel<T>>) entity.getBarrageSwingsHolder();
    }

    @Override
    protected HandSide getHandSide(StandEntityAction.Phase phase, T entity, float ticks) {
        return entity.getArm(standArm);
    }

    @Override
    protected float swingsToAdd(T entity, float loop, float lastLoop) {
        return standEntitySwings(entity, loop, lastLoop, getLoopLen());
    }

    @Override
    protected double maxSwingOffset(T entity) {
        return maxStandSwingOffset(entity);
    }

    @Override
    protected void addSwing(T entity, BarrageSwingsHolder<T, StandEntityModel<T>> swings, HandSide side, float f,
                            double maxOffset) {
        swings.addSwing(new StandArmBarrageSwing<>(this, f, getLoopLen(), side, maxOffset));
    }

    @Override
    public void beforeSwingAfterimageRender(MatrixStack matrixStack, StandEntityModel<T> model, float loopCompletion, HandSide side) {
        model.applyXRotation();
    }
}
