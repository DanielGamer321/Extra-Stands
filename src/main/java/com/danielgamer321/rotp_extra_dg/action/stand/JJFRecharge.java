package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.JJFEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.entity.stand.StandPose;
import com.github.standobyte.jojo.entity.stand.StandRelativeOffset;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.HandSide;
import net.minecraft.world.World;

public class JJFRecharge extends StandEntityAction {
    public static final StandPose RECHARGE_POSE = new StandPose("jjf_recharge", true);
    private final StandRelativeOffset userOffsetLeftArm;

    public JJFRecharge(Builder builder) {
        super(builder);
        this.userOffset.canInvertSide = false;
        this.userOffsetLeftArm = this.userOffset.copyScale(-1, 1, 1);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof JJFEntity) {
            JJFEntity jjf = (JJFEntity) power.getStandManifestation();
            if (jjf.getIronNuggets() + jjf.getGoldNuggets() >= 128) {
                return ActionConditionResult.NEGATIVE;
            }
            if (user != null && !user.getOffhandItem().isEmpty()) {
                Item item = user.getOffhandItem().getItem();
                if (item == Items.IRON_NUGGET || item == Items.GOLD_NUGGET) {
                    return super.checkSpecificConditions(user, power, target);
                }
            }
        }
        else if (user != null && !user.getOffhandItem().isEmpty()) {
            Item item = user.getOffhandItem().getItem();
            if (item == Items.IRON_NUGGET || item == Items.GOLD_NUGGET) {
                return super.checkSpecificConditions(user, power, target);
            }
        }
        return  ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        LivingEntity user = standEntity.getUser();
        if (user != null) {
            ItemStack stack = user.getOffhandItem();
            JJFEntity jjf = (JJFEntity) standEntity;
            if (!world.isClientSide()) {
                int amountToRecharge = Math.min(stack.getCount(), 2);
                int futureAmount = amountToRecharge + jjf.getGoldNuggets() + jjf.getGoldNuggets();
                if (stack.getItem() == Items.IRON_NUGGET) {
                    amountToRecharge = futureAmount > 128 ? futureAmount - 128 : amountToRecharge;
                    jjf.setIronNuggets(jjf.getIronNuggets() + amountToRecharge);
                    stack.shrink(amountToRecharge);
                }
                else {
                    amountToRecharge = futureAmount > 128 ? futureAmount - 128 : amountToRecharge;
                    jjf.setGoldNuggets(jjf.getGoldNuggets() + amountToRecharge);
                    stack.shrink(amountToRecharge);
                }
            }
        }
    }

    @Override
    public StandRelativeOffset getOffsetFromUser(IStandPower standPower, StandEntity standEntity, StandEntityTask task) {
        if (!standEntity.isArmsOnlyMode()) {
            LivingEntity user = standEntity.getUser();
            if (user.getMainArm() == HandSide.LEFT) {
                return userOffsetLeftArm;
            }
        }
        return super.getOffsetFromUser(standPower, standEntity, task);
    }
}
