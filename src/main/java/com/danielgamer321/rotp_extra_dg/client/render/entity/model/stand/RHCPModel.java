package com.danielgamer321.rotp_extra_dg.client.render.entity.model.stand;

import com.danielgamer321.rotp_extra_dg.action.stand.RHCPCounterattack;
import com.danielgamer321.rotp_extra_dg.action.stand.RHCPDodge;
import com.danielgamer321.rotp_extra_dg.action.stand.RHCPRecharge;
import com.danielgamer321.rotp_extra_dg.client.render.entity.pose.StandPoseAnimation;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.client.ClientModSettings;
import com.github.standobyte.jojo.client.render.entity.animnew.stand.StandPoseData;
import com.github.standobyte.jojo.client.render.entity.model.stand.HumanoidStandModel;
import com.github.standobyte.jojo.client.render.entity.pose.*;
import com.github.standobyte.jojo.client.render.entity.pose.anim.IActionAnimation;
import com.github.standobyte.jojo.client.render.entity.pose.anim.PosedActionAnimation;
import com.github.standobyte.jojo.entity.stand.StandPose;

import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;

// Made with Blockbench 4.8.3
// Exported for Minecraft version 1.15 - 1.16 with Mojang mappings
// Paste this class into your mod and generate all required imports

public class RHCPModel extends HumanoidStandModel<RHCPEntity> {
	private final ModelRenderer bone6;
	private final ModelRenderer bone7;
	private final ModelRenderer beakUpper;
	private final ModelRenderer beakUpper2;
	private final ModelRenderer beakUpperLeft;
	private final ModelRenderer beakUpperRight;
	private final ModelRenderer beakLower;
	private final ModelRenderer beakLowerLeft;
	private final ModelRenderer beakLowerRight;
	private final ModelRenderer bone;
	private final ModelRenderer tail;
	private final ModelRenderer tailRot;
	private final ModelRenderer tailRot2;
	private final ModelRenderer tailRot3;
	private final ModelRenderer tailRot4;
	private final ModelRenderer bone3;
	private final ModelRenderer bone2;
	private final ModelRenderer bone4;
	private final ModelRenderer bone5;

	public RHCPModel() {
		super();

		addHumanoidBaseBoxes(part -> part != torso);
		texWidth = 128;
		texHeight = 128;

		head.texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 3.0F, 8.0F, 0.1F, false);
		head.texOffs(32, 11).addBox(-2.0F, -5.25F, -4.75F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		head.texOffs(36, 11).addBox(1.0F, -5.25F, -4.75F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		head.texOffs(44, 11).addBox(3.75F, -5.25F, -2.0F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		head.texOffs(48, 11).addBox(3.75F, -5.25F, 1.0F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		head.texOffs(56, 11).addBox(1.0F, -5.25F, 3.75F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		head.texOffs(60, 11).addBox(-2.0F, -5.25F, 3.75F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		head.texOffs(36, 13).addBox(-4.75F, -5.25F, 1.0F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		head.texOffs(40, 13).addBox(-4.75F, -5.25F, -2.0F, 1.0F, 1.0F, 1.0F, -0.1F, false);

		bone6 = new ModelRenderer(this);
		bone6.setPos(4.5F, 0.0F, -4.5F);
		head.addChild(bone6);
		setRotationAngle(bone6, 0.0F, -0.7854F, 0.0F);
		bone6.texOffs(40, 11).addBox(-0.5F, -5.25F, 0.25F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		bone6.texOffs(32, 13).addBox(-0.5F, -5.25F, 11.5F, 1.0F, 1.0F, 1.0F, -0.1F, false);

		bone7 = new ModelRenderer(this);
		bone7.setPos(-4.5F, 0.0F, -4.5F);
		head.addChild(bone7);
		setRotationAngle(bone7, 0.0F, -0.7854F, 0.0F);
		bone7.texOffs(44, 13).addBox(0.25F, -5.25F, -0.5F, 1.0F, 1.0F, 1.0F, -0.1F, false);
		bone7.texOffs(52, 11).addBox(11.5F, -5.25F, -0.5F, 1.0F, 1.0F, 1.0F, -0.1F, false);

		beakUpper = new ModelRenderer(this);
		beakUpper.setPos(0.0F, -0.05F, 0.0F);
		head.addChild(beakUpper);
		beakUpper.texOffs(0, 16).addBox(-0.5F, -2.0F, -6.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);

		beakUpper2 = new ModelRenderer(this);
		beakUpper2.setPos(0.0F, -2.0F, -6.0F);
		beakUpper.addChild(beakUpper2);
		setRotationAngle(beakUpper2, 0.3491F, 0.0F, 0.0F);
		beakUpper2.texOffs(3, 16).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);

		beakUpperLeft = new ModelRenderer(this);
		beakUpperLeft.setPos(0.5F, -0.95F, -6.0F);
		beakUpper.addChild(beakUpperLeft);
		setRotationAngle(beakUpperLeft, 0.0F, 0.2618F, 0.0F);
		beakUpperLeft.texOffs(8, 19).addBox(-1.0F, -1.05F, 0.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);

		beakUpperRight = new ModelRenderer(this);
		beakUpperRight.setPos(-0.5F, -0.95F, -6.0F);
		beakUpper.addChild(beakUpperRight);
		setRotationAngle(beakUpperRight, 0.0F, -0.2618F, 0.0F);
		beakUpperRight.texOffs(0, 20).addBox(0.0F, -1.05F, 0.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);

		beakLower = new ModelRenderer(this);
		beakLower.setPos(0.0F, -0.75F, -4.0F);
		head.addChild(beakLower);
		beakLower.texOffs(21, 16).addBox(-0.5F, -0.3F, -2.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		beakLower.texOffs(21, 20).addBox(-0.5F, -0.45F, -1.5F, 1.0F, 1.0F, 2.0F, 0.0F, false);

		beakLowerLeft = new ModelRenderer(this);
		beakLowerLeft.setPos(0.5F, 0.75F, -2.0F);
		beakLower.addChild(beakLowerLeft);
		setRotationAngle(beakLowerLeft, 0.0F, 0.2618F, 0.0F);
		beakLowerLeft.texOffs(24, 16).addBox(-1.0F, -1.05F, 0.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);

		beakLowerRight = new ModelRenderer(this);
		beakLowerRight.setPos(-0.5F, 0.75F, -2.0F);
		beakLower.addChild(beakLowerRight);
		setRotationAngle(beakLowerRight, 0.0F, -0.2618F, 0.0F);
		beakLowerRight.texOffs(16, 16).addBox(0.0F, -1.05F, 0.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);

		torso.texOffs(0, 64).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 6.0F, 4.0F, 0.0F, false);
		torso.texOffs(20, 64).addBox(-3.5F, 1.1F, -2.0F, 7.0F, 3.0F, 1.0F, 0.4F, false);
		torso.texOffs(15, 74).addBox(-0.5F, 2.5F, 2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
		torso.texOffs(19, 74).addBox(-0.5F, 4.0F, 1.9F, 1.0F, 1.0F, 1.0F, 0.0F, false);
		torso.texOffs(18, 76).addBox(-0.5F, 5.25F, 0.65F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		torso.texOffs(0, 74).addBox(-3.0F, 6.0F, -1.5F, 6.0F, 4.0F, 3.0F, 0.0F, false);
		torso.texOffs(18, 79).addBox(-0.5F, 6.5F, 1.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
		torso.texOffs(0, 81).addBox(-3.5F, 10.0F, -2.0F, 7.0F, 2.0F, 4.0F, 0.0F, false);
		torso.texOffs(0, 87).addBox(-3.5F, 10.0F, -2.0F, 7.0F, 1.0F, 4.0F, 0.1F, false);
		torso.texOffs(18, 88).addBox(-0.5F, 11.1F, -2.1F, 1.0F, 2.0F, 1.0F, 0.0F, false);
		torso.texOffs(0, 88).addBox(-0.5F, 11.1F, -2.6F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		bone = new ModelRenderer(this);
		bone.setPos(0.0F, 3.8F, 0.0F);
		torso.addChild(bone);
		setRotationAngle(bone, 0.0F, 0.0F, 0.7854F);
		bone.texOffs(24, 68).addBox(-0.5F, -0.5F, -2.3F, 2.0F, 2.0F, 1.0F, 0.0F, false);

		tail = new ModelRenderer(this);
		tail.setPos(0.0F, 11.25F, 2.0F);
		torso.addChild(tail);
		tail.texOffs(22, 81).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 4.0F, 0.0F, false);
		tail.texOffs(22, 83).addBox(-0.5F, -2.0F, 0.45F, 1.0F, 1.0F, 1.0F, 0.0F, false);
		tail.texOffs(22, 81).addBox(-0.5F, -1.85F, 1.7F, 1.0F, 1.0F, 1.0F, 0.0F, false);

		tailRot = new ModelRenderer(this);
		tailRot.setPos(0.0F, 0.0F, 3.0F);
		tail.addChild(tailRot);
		tailRot.texOffs(34, 81).addBox(-1.0F, -1.0F, -0.1F, 2.0F, 2.0F, 4.0F, -0.1F, false);
		tailRot.texOffs(34, 81).addBox(-0.5F, -1.75F, 1.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
		tailRot.texOffs(34, 83).addBox(-0.5F, -1.9F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);

		tailRot2 = new ModelRenderer(this);
		tailRot2.setPos(0.0F, 0.0F, 3.8F);
		tailRot.addChild(tailRot2);
		tailRot2.texOffs(46, 81).addBox(-1.0F, -1.0F, -0.2F, 2.0F, 2.0F, 4.0F, -0.2F, false);

		tailRot3 = new ModelRenderer(this);
		tailRot3.setPos(0.0F, 0.0F, 3.6F);
		tailRot2.addChild(tailRot3);
		tailRot3.texOffs(22, 87).addBox(-1.0F, -1.0F, -0.3F, 2.0F, 2.0F, 4.0F, -0.3F, false);

		tailRot4 = new ModelRenderer(this);
		tailRot4.setPos(0.0F, 0.0F, 3.4F);
		tailRot3.addChild(tailRot4);
		tailRot4.texOffs(34, 87).addBox(-1.0F, -1.0F, -0.4F, 2.0F, 2.0F, 4.0F, -0.4F, false);

		leftArm.texOffs(48, 108).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.1F, false);

		bone3 = new ModelRenderer(this);
		bone3.setPos(0.0F, 2.85F, 0.0F);
		leftArm.addChild(bone3);
		setRotationAngle(bone3, 0.0F, 0.0F, 0.7854F);
		bone3.texOffs(44, 108).addBox(-0.5F, -0.5F, 0.75F, 2.0F, 2.0F, 2.0F, -0.3F, true);

		leftForeArm.texOffs(48, 118).addBox(-2.0F, 1.4F, -2.0F, 4.0F, 2.0F, 4.0F, 0.099F, false);

		rightArm.texOffs(16, 108).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.1F, false);

		bone2 = new ModelRenderer(this);
		bone2.setPos(0.0F, 2.85F, 0.0F);
		rightArm.addChild(bone2);
		setRotationAngle(bone2, 0.0F, 0.0F, 0.7854F);
		bone2.texOffs(12, 108).addBox(-0.5F, -0.5F, 0.75F, 2.0F, 2.0F, 2.0F, -0.3F, true);

		rightForeArm.texOffs(16, 118).addBox(-2.0F, 1.4F, -2.0F, 4.0F, 2.0F, 4.0F, 0.099F, false);

		bone4 = new ModelRenderer(this);
		bone4.setPos(0.0F, 5.5F, 0.0F);
		leftLeg.addChild(bone4);
		setRotationAngle(bone4, 0.0F, 0.0F, 0.7854F);
		bone4.texOffs(108, 118).addBox(-1.0F, -1.0F, -2.5F, 2.0F, 2.0F, 2.0F, -0.2F, false);

		leftLowerLeg.texOffs(112, 123).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.099F, false);

		bone5 = new ModelRenderer(this);
		bone5.setPos(0.0F, 5.5F, 0.0F);
		rightLeg.addChild(bone5);
		setRotationAngle(bone5, 0.0F, 0.0F, 0.7854F);
		bone5.texOffs(76, 118).addBox(-1.0F, -1.0F, -2.5F, 2.0F, 2.0F, 2.0F, -0.2F, false);

		rightLowerLeg.texOffs(80, 123).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.099F, false);
	}

	@Override
	protected ModelPose<RHCPEntity> initPoseReset() {
		return super.initPoseReset()
				.putRotation(new RotationAngle(tail, 0, 0, 0))
				.putRotation(new RotationAngle(tailRot, 0, 0, 0))
				.putRotation(new RotationAngle(tailRot2, 0, 0, 0))
				.putRotation(new RotationAngle(tailRot3, 0, 0, 0))
				.putRotation(new RotationAngle(tailRot4, 0, 0, 0));
	}

	@Override
	protected RotationAngle[][] initSummonPoseRotations() {
		return new RotationAngle[][] {
				new RotationAngle[] {
						RotationAngle.fromDegrees(head, 10, 0, 5),
						RotationAngle.fromDegrees(body, 40, 15, 10),
						RotationAngle.fromDegrees(upperPart, 0, 0, 0),
						RotationAngle.fromDegrees(tail, -26.5F, 30, 0),
						RotationAngle.fromDegrees(tailRot, -10, 10, 0),
						RotationAngle.fromDegrees(tailRot2, 0, 15, 0),
						RotationAngle.fromDegrees(tailRot3, 0, 15, 0),
						RotationAngle.fromDegrees(tailRot4, 0, 20, 0),
						RotationAngle.fromDegrees(leftArm, -90, 55, -110),
						RotationAngle.fromDegrees(leftForeArm, -90, -67.5F, 90),
						RotationAngle.fromDegrees(rightArm, -90, -55, 110),
						RotationAngle.fromDegrees(rightForeArm, -90, 67.5F, -90),
						RotationAngle.fromDegrees(leftLeg, -75, -30, 0),
						RotationAngle.fromDegrees(leftLowerLeg, 110, 0, 0),
						RotationAngle.fromDegrees(rightLeg, -75, 30, 0),
						RotationAngle.fromDegrees(rightLowerLeg, 110, 0, 0)
				},
				new RotationAngle[] {
						RotationAngle.fromDegrees(head, -7.5F, 0, 0),
						RotationAngle.fromDegrees(body, 0, 0, 2.5F),
						RotationAngle.fromDegrees(upperPart, 0, 0, 0),
						RotationAngle.fromDegrees(tail, 10, 40, 0),
						RotationAngle.fromDegrees(tailRot, 5, 10, 0),
						RotationAngle.fromDegrees(tailRot2, 0, 15, 0),
						RotationAngle.fromDegrees(tailRot3, -5, 15, 0),
						RotationAngle.fromDegrees(tailRot4, -5, 20, 0),
						RotationAngle.fromDegrees(leftArm, -110, 77.5F, -95),
						RotationAngle.fromDegrees(leftForeArm, -98.2468F, -10.5378F, 6.8048F),
						RotationAngle.fromDegrees(rightArm, -110, -77.5F, 95),
						RotationAngle.fromDegrees(rightForeArm, -102.0559F, 4.0043F, -13.027F),
						RotationAngle.fromDegrees(leftLeg, -5, 0, -2.5F),
						RotationAngle.fromDegrees(leftLowerLeg, 10, 0, 0),
						RotationAngle.fromDegrees(rightLeg, -5, 0, 2.5F),
						RotationAngle.fromDegrees(rightLowerLeg, 20, 0, 0)
				},
				new RotationAngle[] {
						RotationAngle.fromDegrees(head, 5, -5, 10),
						RotationAngle.fromDegrees(body, 15, -5, 10),
						RotationAngle.fromDegrees(upperPart, 0, 15, 0),
						RotationAngle.fromDegrees(tail, 0, -40, 0),
						RotationAngle.fromDegrees(tailRot, 0, -15, 0),
						RotationAngle.fromDegrees(tailRot2, 0, -17.5, 0),
						RotationAngle.fromDegrees(tailRot3, -5, -20, 0),
						RotationAngle.fromDegrees(tailRot4, -7.5, -20, 0),
						RotationAngle.fromDegrees(leftArm, -56.0297F, 24.0929F, -83.1183F),
						RotationAngle.fromDegrees(leftArmJoint, -10, 0, 0),
						RotationAngle.fromDegrees(leftForeArm, -32.5F, 0, 0),
						RotationAngle.fromDegrees(rightArm, 100, -40, 0),
						RotationAngle.fromDegrees(rightArmJoint, 50, 0, 0),
						RotationAngle.fromDegrees(rightForeArm, -80, 0, 0),
						RotationAngle.fromDegrees(leftLeg, -120, -5, 0),
						RotationAngle.fromDegrees(leftLegJoint, 70, 0, 0),
						RotationAngle.fromDegrees(leftLowerLeg, 130, 0, 0),
						RotationAngle.fromDegrees(rightLeg, -25, 30, 0),
						RotationAngle.fromDegrees(rightLegJoint, 45, 0, 0),
						RotationAngle.fromDegrees(rightLowerLeg, 90, 0, 0)
				}
		};
	}

	protected final Map<StandPose, IActionAnimation<RHCPEntity>> attackAlt = new HashMap<>();
	protected final Map<StandPose, IActionAnimation<RHCPEntity>> comboAlt = new HashMap<>();
	@Override
	protected void initActionPoses() {
		ModelPose<RHCPEntity> heavyPunchPose1 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, 22.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -45F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, 22.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -95F, 0F, 0F)
		});
		ModelPose<RHCPEntity> heavyPunchPose2 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, 30F, 0F),
				RotationAngle.fromDegrees(leftArm, 22.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -45F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, 22.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -95F, 0F, 0F)
		});
		ModelPose<RHCPEntity> heavyPunchPose3 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 5F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, -11.25F, 0F),
				RotationAngle.fromDegrees(leftArm, 22.5F, 0F, -30F),
				RotationAngle.fromDegrees(leftForeArm, -7.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, -6.25F, 5F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -51.0618F, -0.612F, -0.5875F)
		});
		ModelPose<RHCPEntity> heavyPunchPose4 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 10F, -12.5F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, -40F, 0F),
				RotationAngle.fromDegrees(leftArm, 12.5F, 0F, -60F),
				RotationAngle.fromDegrees(leftForeArm, -15F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, -25F, -25F, 50F),
				RotationAngle.fromDegrees(rightForeArm, -50F, 90F, 0F)
		});
		ModelPose<RHCPEntity> heavyPunchPose5 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, 22.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -45F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, -90F, -37.5F, 90F),
				RotationAngle.fromDegrees(rightForeArm, 0F, 90F, 37.5F)
		});
		actionAnim.putIfAbsent(StandPose.HEAVY_ATTACK, new PosedActionAnimation.Builder<RHCPEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ModelPoseTransitionMultiple.Builder<>(idlePose)
						.addPose(0.5F, heavyPunchPose1)
						.addPose(0.9F, heavyPunchPose2)
						.addPose(0.95F, heavyPunchPose3)
						.build(heavyPunchPose4))
				.addPose(StandEntityAction.Phase.RECOVERY, new ModelPoseTransitionMultiple.Builder<>(heavyPunchPose4)
						.addPose(0.5F, heavyPunchPose4)
						.addPose(0.7F, heavyPunchPose5)
						.addPose(0.8F, heavyPunchPose5)
						.build(idlePose))
				.build(idlePose));


		RotationAngle[] heavyAltPose1 = new RotationAngle[] {
				RotationAngle.fromDegrees(beakLower, 17.5F, 0F, 0F),
				RotationAngle.fromDegrees(body, 5F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, -15F, 0F),
				RotationAngle.fromDegrees(leftArm, 0F, -5F, -90F),
				RotationAngle.fromDegrees(leftArmJoint, -45F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, 0F, 90F),
				RotationAngle.fromDegrees(rightArm, 25F, 0F, 60F),
				RotationAngle.fromDegrees(rightArmJoint, -30F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -60F, -10F, -10F)
		};
		RotationAngle[] heavyAltPose2 = new RotationAngle[] {
				RotationAngle.fromDegrees(beakLower, 10F, 0F, 0F),
				RotationAngle.fromDegrees(body, 5F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, -20F, 0F),
				RotationAngle.fromDegrees(leftArm, 3.33F, -5F, -90F),
				RotationAngle.fromDegrees(leftArmJoint, -46.66F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, 3.33F, 90F),
				RotationAngle.fromDegrees(rightArm, 25F, 0F, 60F),
				RotationAngle.fromDegrees(rightArmJoint, -25F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -53.33F, -6.66F, -6.66F)
		};
		RotationAngle[] heavyAltPose3 = new RotationAngle[] {
				RotationAngle.fromDegrees(beakLower, 20F, 0F, 0F),
				RotationAngle.fromDegrees(body, 5F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, -25F, 0F),
				RotationAngle.fromDegrees(leftArm, 6.66F, -5F, -90F),
				RotationAngle.fromDegrees(leftArmJoint, -48.33F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, 6.66F, 90F),
				RotationAngle.fromDegrees(rightArm, 25F, 0F, 60F),
				RotationAngle.fromDegrees(rightArmJoint, -20F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -46.67F, -3.33F, -3.33F)
		};
		RotationAngle[] heavyAltPose4 = new RotationAngle[] {
				RotationAngle.fromDegrees(beakLower, 25F, 0F, 0F),
				RotationAngle.fromDegrees(body, 5F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, -30F, 0F),
				RotationAngle.fromDegrees(leftArm, 10F, -5F, -90F),
				RotationAngle.fromDegrees(leftArmJoint, -50F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, 10F, 90F),
				RotationAngle.fromDegrees(rightArm, 25F, 0F, 60F),
				RotationAngle.fromDegrees(rightArmJoint, -15F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -40F, 0F, 0F)
		};
		RotationAngle[] heavyAltPose5 = new RotationAngle[] {
				RotationAngle.fromDegrees(beakLower, 25F, 0F, 0F),
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, 40F, 0F),
				RotationAngle.fromDegrees(leftArm, -59.9053F, -4.3288F, -92.5048F),
				RotationAngle.fromDegrees(leftArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -80F, 90F),
				RotationAngle.fromDegrees(rightArm, 20F, 0F, 30F),
				RotationAngle.fromDegrees(rightArmJoint, -45F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 0F, 0F)
		};

		IModelPose<RHCPEntity> heavyStart = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(mirrorAngles(heavyAltPose1)),
				new ModelPose<RHCPEntity>(heavyAltPose1));

		IModelPose<RHCPEntity> heavyBackswing1 = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(mirrorAngles(heavyAltPose2)),
				new ModelPose<RHCPEntity>(heavyAltPose2)).setEasing(sw -> sw * sw);

		IModelPose<RHCPEntity> heavyBackswing2 = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(mirrorAngles(heavyAltPose3)),
				new ModelPose<RHCPEntity>(heavyAltPose3)).setEasing(sw -> sw * sw);

		IModelPose<RHCPEntity> heavyBackswing3 = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(mirrorAngles(heavyAltPose4)),
				new ModelPose<RHCPEntity>(heavyAltPose4)).setEasing(sw -> sw * sw);

		IModelPose<RHCPEntity> heavyImpact = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(mirrorAngles(heavyAltPose5)),
				new ModelPose<RHCPEntity>(heavyAltPose5)).setEasing(sw -> sw * sw * sw);

		PosedActionAnimation<RHCPEntity> heavyAttackAnim = new PosedActionAnimation.Builder<RHCPEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ModelPoseTransitionMultiple.Builder<RHCPEntity>(heavyStart)
						.addPose(0.316F, heavyBackswing1)
						.addPose(0.622F, heavyBackswing2)
						.addPose(0.95F, heavyBackswing3)
						.build(heavyImpact))
				.addPose(StandEntityAction.Phase.RECOVERY, new ModelPoseTransition<RHCPEntity>(heavyImpact, idlePose)
						.setEasing(pr -> Math.max(2F * (pr - 1) + 1, 0F)))
				.build(idlePose);
		attackAlt.putIfAbsent(StandPose.HEAVY_ATTACK, heavyAttackAnim);

		ModelPose<RHCPEntity> doubleHitPose1 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 0F, 0F),
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(tail, -20.45F, -6.82F, 0F),
				RotationAngle.fromDegrees(tailRot, -7.27F, -1.36F, 0F),
				RotationAngle.fromDegrees(tailRot2, 0.91F, 1.36F, 0F),
				RotationAngle.fromDegrees(tailRot3, 0.91F, 1.36F, 0F),
				RotationAngle.fromDegrees(tailRot4, 0.91F, 1.82F, 0F),
				RotationAngle.fromDegrees(leftArm, -122.3122F, 37.7555F, -111.1693F),
				RotationAngle.fromDegrees(leftArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -22.5F, 0F),
				RotationAngle.fromDegrees(rightArm, -122.3122F, -37.7555F, 111.1693F),
				RotationAngle.fromDegrees(rightArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 27.5F, 0F),
				RotationAngle.fromDegrees(leftLeg, -20F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -5F, 0F, 1F),
				RotationAngle.fromDegrees(rightLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 10F, 0F, 0F)
		});
		ModelPose<RHCPEntity> doubleHitPose2 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 0F, 0F),
				RotationAngle.fromDegrees(beakLower, 0F, 0F, 0F),
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(tail, -23.72F, -10.91F, 0F),
				RotationAngle.fromDegrees(tailRot, -8.64F, -8.18F, 0F),
				RotationAngle.fromDegrees(tailRot2, -4.54F, -6.82F, 0F),
				RotationAngle.fromDegrees(tailRot3, -4.54F, -6.82F, 0F),
				RotationAngle.fromDegrees(tailRot4, -4.54F, -9.09F, 0F),
				RotationAngle.fromDegrees(leftArm, -99.2643F, 11.8491F, -128.4635F),
				RotationAngle.fromDegrees(leftArmJoint, -20F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -85.6899F, -33.881F, 92.0179F),
				RotationAngle.fromDegrees(rightArm, -99.2643F, -11.8491F, 128.4635F),
				RotationAngle.fromDegrees(rightArmJoint, -20F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -85.6899F, 33.881F, -92.0179F),
				RotationAngle.fromDegrees(leftLeg, -20F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -5F, 0F, 1F),
				RotationAngle.fromDegrees(rightLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 10F, 0F, 0F)
		});
		ModelPose<RHCPEntity> doubleHitPose3 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 0F, 0F),
				RotationAngle.fromDegrees(beakLower, 25F, 0F, 0F),
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(tail, -27F, -15F, 0F),
				RotationAngle.fromDegrees(tailRot, -10F, -15F, 0F),
				RotationAngle.fromDegrees(tailRot2, -10F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot3, -10F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot4, -10F, 20F, 0F),
				RotationAngle.fromDegrees(leftArm, 0F, 0F, -120F),
				RotationAngle.fromDegrees(leftArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -75F, 90F),
				RotationAngle.fromDegrees(rightArm, 0F, 0F, 120F),
				RotationAngle.fromDegrees(rightArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 75F, -90F),
				RotationAngle.fromDegrees(leftLeg, -20F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -5F, 0F, 1F),
				RotationAngle.fromDegrees(rightLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 10F, 0F, 0F)
		});
		actionAnim.putIfAbsent(StandPose.HEAVY_ATTACK_FINISHER, new PosedActionAnimation.Builder<RHCPEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ModelPoseTransition<>(idlePose, doubleHitPose1))
				.addPose(StandEntityAction.Phase.PERFORM, new ModelPoseTransitionMultiple.Builder<>(doubleHitPose1)
						.addPose(0.5F, doubleHitPose2)
						.build(doubleHitPose3))
				.build(idlePose));

		ModelPose<RHCPEntity> comboPunchPose1 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 0F, 0F),
				RotationAngle.fromDegrees(body, 18F, 0F, -18F),
				RotationAngle.fromDegrees(upperPart, 0F, 10, 0F),
				RotationAngle.fromDegrees(tail, -14.36F, 18F, 0F),
				RotationAngle.fromDegrees(tailRot, -6F, 10F, 0F),
				RotationAngle.fromDegrees(tailRot2, 4F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot3, 4F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot4, 4F, 20F, 0F),
				RotationAngle.fromDegrees(leftArm, -3F, 15F, -54F),
				RotationAngle.fromDegrees(leftArmJoint, -45F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, -5F, 5F, 90F),
				RotationAngle.fromDegrees(rightArmJoint, -45F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -98.735F, 9.9319F, -75.5183F),
				RotationAngle.fromDegrees(leftLeg, -60F, 0F, -10F),
				RotationAngle.fromDegrees(leftLegJoint, 37.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 80F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, 10F, 0F, 10F),
				RotationAngle.fromDegrees(rightLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 27F, 0F, 0F)
		});
		ModelPose<RHCPEntity> comboPunchPose2 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 8.33F, 0F, -8.33F),
				RotationAngle.fromDegrees(beakLower, 0F, 0F, 0F),
				RotationAngle.fromDegrees(body, 45F, 0F, -45F),
				RotationAngle.fromDegrees(upperPart, 0F, 30F, 0F),
				RotationAngle.fromDegrees(tail, -13.4F, 45F, 0F),
				RotationAngle.fromDegrees(tailRot, -7.5F, 10F, 0F),
				RotationAngle.fromDegrees(tailRot2, -5F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot3, -5F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot4, -5F, 20F, 0F),
				RotationAngle.fromDegrees(leftArm, 0F, 0F, -90F),
				RotationAngle.fromDegrees(leftArmJoint, -45F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -95F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, 23.0292F, 21.9344F, 133.1226F),
				RotationAngle.fromDegrees(rightArmJoint, -25F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 45F, -90F),
				RotationAngle.fromDegrees(leftLeg, -60F, 0F, -10F),
				RotationAngle.fromDegrees(leftLegJoint, 37.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 80F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, 10F, 0F, 10F),
				RotationAngle.fromDegrees(rightLegJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 27F, 0F, 0F)
		});
		ModelPose<RHCPEntity> comboPunchPose3 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 10F, 0F, -10F),
				RotationAngle.fromDegrees(beakLower, 25F, 0F, 0F),
				RotationAngle.fromDegrees(body, 45F, 0F, -45F),
				RotationAngle.fromDegrees(upperPart, 0F, -20F, 0F),
				RotationAngle.fromDegrees(tail, -13.4F, 45F, 0F),
				RotationAngle.fromDegrees(tailRot, -7.5F, 10F, 0F),
				RotationAngle.fromDegrees(tailRot2, -5F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot3, -5F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot4, -5F, 20F, 0F),
				RotationAngle.fromDegrees(leftArm, 0F, 90F, -120F),
				RotationAngle.fromDegrees(leftArmJoint, -45F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, 0F, 90F),
				RotationAngle.fromDegrees(rightArm, -52.5F, -35F, 105F),
				RotationAngle.fromDegrees(rightArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 72.5F, -90F),
				RotationAngle.fromDegrees(leftLeg, -60F, 0F, -10F),
				RotationAngle.fromDegrees(leftLegJoint, 60F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 120F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -50F, 30F, 10F),
				RotationAngle.fromDegrees(rightLegJoint, 50F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 100F, 0F, 0F)
		});
		comboAlt.putIfAbsent(StandPose.HEAVY_ATTACK_FINISHER, new PosedActionAnimation.Builder<RHCPEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ModelPoseTransitionMultiple.Builder<>(idlePose)
						.addPose(0.33335F, comboPunchPose1)
						.addPose(0.9F, comboPunchPose2)
						.build(comboPunchPose3))
				.addPose(StandEntityAction.Phase.RECOVERY, new ModelPoseTransitionMultiple.Builder<>(comboPunchPose3)
						.addPose(0.5F, comboPunchPose3)
						.addPose(0.7F, comboPunchPose3)
						.build(idlePose))
				.build(idlePose));

		RotationAngle[] rechargePose1 = new RotationAngle[] {
				RotationAngle.fromDegrees(tail, -27F, 0F, 0F),
				RotationAngle.fromDegrees(tailRot, -12.5F, 10F, 0F),
				RotationAngle.fromDegrees(tailRot2, 15F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot3, 15F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot4, 15F, 20F, 0F),
				RotationAngle.fromDegrees(leftArm, -40.8764F, -57.2995F, 13.8593F),
				RotationAngle.fromDegrees(leftArmJoint, -40F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -10F, 90F),
				RotationAngle.fromDegrees(rightArm, -40.8764F, 57.2995F, -13.8593F),
				RotationAngle.fromDegrees(rightArmJoint, -40F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 10F, -90F),
				RotationAngle.fromDegrees(leftLeg, -60F, -45F, 0F),
				RotationAngle.fromDegrees(leftLegJoint, 45F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 90F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -60F, 45F, 0F),
				RotationAngle.fromDegrees(rightLegJoint, 45F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 90F, 0F, 0F)
		};

		RotationAngle[] rechargePose2 = new RotationAngle[] {
				RotationAngle.fromDegrees(tail, -27F, 0F, 0F),
				RotationAngle.fromDegrees(tailRot, -12.5F, -10F, 0F),
				RotationAngle.fromDegrees(tailRot2, 15F, -15F, 0F),
				RotationAngle.fromDegrees(tailRot3, 15F, -15F, 0F),
				RotationAngle.fromDegrees(tailRot4, 15F, -20F, 0F),
				RotationAngle.fromDegrees(leftArm, -38.3764F, -57.2995F, 13.8593F),
				RotationAngle.fromDegrees(leftArmJoint, -41.25F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -7.5F, 90F),
				RotationAngle.fromDegrees(rightArm, -38.3764F, 57.2995F, -13.8593F),
				RotationAngle.fromDegrees(rightArmJoint, -41.25F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 7.5F, -90F),
				RotationAngle.fromDegrees(leftLeg, -62.5F, -45F, 0F),
				RotationAngle.fromDegrees(leftLegJoint, 46.25F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 92.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -62.5F, 45F, 0F),
				RotationAngle.fromDegrees(rightLegJoint, 46.25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 92.5F, 0F, 0F)
		};

		IModelPose<RHCPEntity> recharge1 = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(rechargePose1),
				new ModelPose<RHCPEntity>(mirrorAngles(rechargePose1)));

		IModelPose<RHCPEntity> recharge2 = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(rechargePose2),
				new ModelPose<RHCPEntity>(mirrorAngles(rechargePose2)));

		IModelPose<RHCPEntity> rechargeLoop = new ModelPoseTransition<RHCPEntity>(recharge1, recharge2).setEasing(sw -> {
			float halfSwing = sw < 0.4F ? sw * 20 / 8 : sw > 0.6F ? (1 - sw) * 20 / 8 : 1F;
			return halfSwing * halfSwing * halfSwing;
		});

		actionAnim.putIfAbsent(RHCPRecharge.RECHARGE_POSE, new StandPoseAnimation<RHCPEntity>(this,
				rechargeLoop, new ModelPoseTransitionMultiple.Builder<RHCPEntity>(rechargeLoop).build(idlePose),
				30, Hand.OFF_HAND));

		RotationAngle[] tauntPose1 = new RotationAngle[] {
				RotationAngle.fromDegrees(head, 25F, 110F, 25.5F),
				RotationAngle.fromDegrees(body, 0F, 45F, 0F),
				RotationAngle.fromDegrees(tail, -27F, 0F, 0F),
				RotationAngle.fromDegrees(tailRot, -5F, 10F, 0F),
				RotationAngle.fromDegrees(tailRot2, -5F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot3, 0F, 15F, 0F),
				RotationAngle.fromDegrees(tailRot4, 2.5F, 20F, 0F),
				RotationAngle.fromDegrees(leftArm, -68.5365F, 3.9942F, -58.1966F),
				RotationAngle.fromDegrees(leftArmJoint, -35F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -20F, 90F),
				RotationAngle.fromDegrees(rightArm, 40.0458F, -17.6444F, 7.1442F),
				RotationAngle.fromDegrees(rightArmJoint, -22.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -57.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		};

		RotationAngle[] tauntPose2 = new RotationAngle[] {
				RotationAngle.fromDegrees(head, 25F, 110F, 25.5F),
				RotationAngle.fromDegrees(body, 0F, 45F, 0F),
				RotationAngle.fromDegrees(tail, -27F, 0F, 0F),
				RotationAngle.fromDegrees(tailRot, -5F, -10F, 0F),
				RotationAngle.fromDegrees(tailRot2, -5F, -15F, 0F),
				RotationAngle.fromDegrees(tailRot3, 0F, -15F, 0F),
				RotationAngle.fromDegrees(tailRot4, 2.5F, -20F, 0F),
				RotationAngle.fromDegrees(leftArm, -68.5365F, 3.9942F, -58.1966F),
				RotationAngle.fromDegrees(leftArmJoint, -45F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, 0F, 90F),
				RotationAngle.fromDegrees(rightArm, 40.0458F, -17.6444F, 7.1442F),
				RotationAngle.fromDegrees(rightArmJoint, -22.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -57.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		};

		IModelPose<RHCPEntity> taunt1 = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(tauntPose1),
				new ModelPose<RHCPEntity>(mirrorAngles(tauntPose1)));

		IModelPose<RHCPEntity> taunt2 = new ModelPoseSided<>(
				new ModelPose<RHCPEntity>(tauntPose2),
				new ModelPose<RHCPEntity>(mirrorAngles(tauntPose2)));

		IModelPose<RHCPEntity> tauntLoop = new ModelPoseTransition<RHCPEntity>(taunt1, taunt2).setEasing(sw -> {
			float halfSwing = sw < 0.4F ? sw * 20 / 8 : sw > 0.6F ? (1 - sw) * 20 / 8 : 1F;
			return halfSwing * halfSwing * halfSwing;
		});

		actionAnim.putIfAbsent(RHCPDodge.TAUNT_POSE, new StandPoseAnimation<RHCPEntity>(this,
				tauntLoop, new ModelPoseTransitionMultiple.Builder<RHCPEntity>(tauntLoop).build(idlePose),
				40, Hand.OFF_HAND));

		ModelPose<RHCPEntity> counterattack1 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 0F, 0F),
				RotationAngle.fromDegrees(body, 0F, -15F, 0F),
				RotationAngle.fromDegrees(leftArm, -68.5365F, 3.9942F, -58.1966F),
				RotationAngle.fromDegrees(leftArmJoint, -32.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -20F, 90F),
				RotationAngle.fromDegrees(rightArm, -22.5F, 0F, 22.5F),
				RotationAngle.fromDegrees(rightArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -105F, 0F, -15F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> counterattack2 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 0F, -25F, 0F),
				RotationAngle.fromDegrees(leftArm, -15.52F, 2F, -36.6F),
				RotationAngle.fromDegrees(leftArmJoint, -16.25F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -102.5F, -2.5F, 48.75F),
				RotationAngle.fromDegrees(rightArm, 5.941F, 8.421F, 69.059F),
				RotationAngle.fromDegrees(rightArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -75F, 0F, 0F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> counterattack3 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 0F, -30F, 0F),
				RotationAngle.fromDegrees(leftArm, 37.5F, 0F, -15F),
				RotationAngle.fromDegrees(leftArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -115F, 15F, 7.5F),
				RotationAngle.fromDegrees(rightArm, -85.7155F, 0.1901F, 89.8426F),
				RotationAngle.fromDegrees(rightArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -10F, 0F, 0F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});

		actionAnim.put(RHCPCounterattack.COUNTERATTACK_POSE, new PosedActionAnimation.Builder<RHCPEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ModelPoseTransitionMultiple.Builder<>(taunt1)
						.addPose(0.4285714285714286F, counterattack1)
						.addPose(0.5714285714285714F, counterattack2)
						.addPose(0.8571428571428571F, counterattack3)
						.build(counterattack3))
				.addPose(StandEntityAction.Phase.RECOVERY, new ModelPoseTransition<RHCPEntity>(counterattack3, idlePose))
				.build(idlePose));


		ModelPose<RHCPEntity>blitzAttack1 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 0F, 0F),
				RotationAngle.fromDegrees(body, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, -64.4695F, 11.3125F, 5.3525F),
				RotationAngle.fromDegrees(leftArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -80F, 20F, 0F),
				RotationAngle.fromDegrees(rightArm, 0F, -30F, 25F),
				RotationAngle.fromDegrees(rightArmJoint, 0F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, -61.1136F, 15.5839F, -25.9629F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> blitzAttack2 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, -10F, 0F),
				RotationAngle.fromDegrees(body, 0F, -17.5F, 0F),
				RotationAngle.fromDegrees(leftArm, -65F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -80F, 0F, 0F),
				RotationAngle.fromDegrees(rightArm, -39.2315F, -66.7163F, 88.4349F),
				RotationAngle.fromDegrees(rightForeArm, -148.8864F, 47.9366F, -140.8895F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> blitzAttack3 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, -15F, 0F),
				RotationAngle.fromDegrees(body, 0F, -26.25F, 0F),
				RotationAngle.fromDegrees(leftArm, 3.54F, 3.5333F, -89.8908F),
				RotationAngle.fromDegrees(leftForeArm, -85F, -40F, 45F),
				RotationAngle.fromDegrees(rightArm, -59.02F, -53.62F, 125.78F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 80F, -90F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> blitzAttack4 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, -20F, 0F),
				RotationAngle.fromDegrees(body, 0F, -35F, 0F),
				RotationAngle.fromDegrees(leftArm, 75F, 0F, -90F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -80F, 90F),
				RotationAngle.fromDegrees(rightArm, -78.8136F, -40.5276F, 163.1287F),
				RotationAngle.fromDegrees(rightForeArm, -180F, 0F, -180F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> blitzAttack5 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, -5F, 0F),
				RotationAngle.fromDegrees(body, 0F, 2.5F, 0F),
				RotationAngle.fromDegrees(leftArm, 31.25F, 0F, -90F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -80F, 90F),
				RotationAngle.fromDegrees(rightArm, 9.2665F, -5.1306F, 93.6587F),
				RotationAngle.fromDegrees(rightForeArm, -92.0259F, 29.2531F, -90.963F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> blitzAttack6 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 10F, 0F),
				RotationAngle.fromDegrees(body, 0F, 40F, 0F),
				RotationAngle.fromDegrees(leftArm, -12.5F, 0F, -90F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -80F, 90F),
				RotationAngle.fromDegrees(rightArm, 79.1282F, 19.3597F, 144.9927F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 5F, -90F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> blitzAttack7 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, 60F, 0F),
				RotationAngle.fromDegrees(body, 0F, 50F, 0F),
				RotationAngle.fromDegrees(leftArm, -95F, 0F, -90F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -32.5F, 90F),
				RotationAngle.fromDegrees(rightArm, 64.2845F, 0.1901F, 89.8426F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 80F, -90F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});
		ModelPose<RHCPEntity> blitzAttack8 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(head, 0F, -2.5F, 0F),
				RotationAngle.fromDegrees(body, 0F, 60F, 0F),
				RotationAngle.fromDegrees(leftArm, -70F, 20F, 0F),
				RotationAngle.fromDegrees(leftForeArm, -90F, -20F, 90F),
				RotationAngle.fromDegrees(rightArm, 26.6322F, 3.1053F, 15.4394F),
				RotationAngle.fromDegrees(rightForeArm, -90F, 32.5F, -90F),
				RotationAngle.fromDegrees(leftLeg, -10F, 0F, -2.5F),
				RotationAngle.fromDegrees(leftLowerLeg, 25F, 0F, 0F),
				RotationAngle.fromDegrees(rightLeg, -35F, 0F, 2.5F),
				RotationAngle.fromDegrees(rightLegJoint, 35.1F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 70F, 0F, 0F)
		});

		actionAnim.put(RHCPCounterattack.BLITZ_ATTACK_POSE, new PosedActionAnimation.Builder<RHCPEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ModelPoseTransitionMultiple.Builder<>(taunt1)
						.addPose(0.2307692307692308F, blitzAttack1)
						.addPose(0.3846153846153846F, blitzAttack2)
						.addPose(0.4615384615384615F, blitzAttack3)
						.addPose(0.5384615384615385F, blitzAttack4)
						.addPose(0.6153846153846154F, blitzAttack5)
						.addPose(0.6923076923076923F, blitzAttack6)
						.addPose(0.7692307692307692F, blitzAttack7)
						.build(blitzAttack7))
				.addPose(StandEntityAction.Phase.RECOVERY, new ModelPoseTransitionMultiple.Builder<>(blitzAttack7)
						.addPose(0.05F, blitzAttack8)
						.addPose(0.8F, blitzAttack8)
						.build(idlePose))
				.build(idlePose));

		super.initActionPoses();
	}

	@Override
	public void setupAnim(RHCPEntity entity, float walkAnimPos, float walkAnimSpeed, float ticks, float yRotationOffset, float xRotation) {
		float partialTick = ticks - entity.tickCount;
		StandPoseData poseData = entity.getCurPose(partialTick);
		poseStand(entity, poseData, ticks, yRotationOffset, xRotation);

		if (ClientModSettings.getSettingsReadOnly().standMotionTilt && standIsFloating(entity)) {
			motionTilt(entity, this, ticks);
		}

		if (!standIsFloating(entity) && standInMotion(entity)) {
			walkAnim(entity, walkAnimPos, walkAnimSpeed);
		}

		if (!usesGeckoAnims()) {
			rotateJoint(leftArmJoint, leftForeArm);
			rotateJoint(rightArmJoint, rightForeArm);
			rotateJoint(leftLegJoint, leftLowerLeg);
			rotateJoint(rightLegJoint, rightLowerLeg);
		}
	}

	private void walkAnim(RHCPEntity rhcp, float walkAnimPos, float walkAnimSpeed) {
		boolean combo = rhcp.getCurrentTaskAction() == InitStands.RHCP_COMBO_PUNCH.get();
		boolean heavyAlt = rhcp.getCurrentTaskAction() == InitStands.RHCP_HEAVY_PUNCH.get() && rhcp.getAttackAlt();
		boolean dodge = RHCPDodge.dodge(rhcp);
		boolean counterattack = rhcp.getCurrentTaskAction() == InitStands.RHCP_COUNTERATTACK.get();
		boolean blitz = rhcp.getCurrentTaskAction() == InitStands.RHCP_BLITZ_ATTACK.get();
		if (!(combo && rhcp.getPotency() >= 4) && !dodge) {
			boolean flag = rhcp.getFallFlyingTicks() > 4;

			float f = 1.0F;
			if (flag) {
				f = (float)rhcp.getDeltaMovement().lengthSqr();
				f = f / 0.2F;
				f = f * f * f;
			}

			if (f < 1.0F) {
				f = 1.0F;
			}

			float rightRot = (MathHelper.cos(walkAnimPos * 0.6662F) * 1.4F * walkAnimSpeed / f);
			float leftRot = (MathHelper.cos(walkAnimPos * 0.6662F + (float)Math.PI) * 1.4F * walkAnimSpeed / f) - this.body.xRot;
			rightRot = isShiftKeyDown(rhcp) ? rightRot / 2 : rightRot;
			leftRot = isShiftKeyDown(rhcp) ? leftRot / 2 : leftRot;

			this.rightLeg.xRot = rightRot - this.body.xRot;
			this.rightLowerLeg.xRot = rightRot < 0 ? 0 : rightRot / 4;
			this.leftLeg.xRot = leftRot - this.body.xRot;
			this.leftLowerLeg.xRot = leftRot < 0 ? 0 : leftRot / 4;

//			if(combo || heavyAlt || counterattack || blitz) {
//				this.rightLowerLeg.xRot = 0;
//				this.leftLowerLeg.xRot = 0;
//			}
		}
	}

	@Override
	protected IModelPose<RHCPEntity> initBaseIdlePose() {
		return new ConditionalModelPose<RHCPEntity>()
				.addPose(rhcp -> rhcp == null || standIsFloating(rhcp),
						new ModelPose<RHCPEntity>(new RotationAngle[] {
								RotationAngle.fromDegrees(beakLower, 0, 0, 0),
								RotationAngle.fromDegrees(body, 0, 0, 0),
								RotationAngle.fromDegrees(upperPart, 0, 0, 0),
								RotationAngle.fromDegrees(torso, 0, 0, 0),
								RotationAngle.fromDegrees(tail, -15, 0, 0),
								RotationAngle.fromDegrees(tailRot, -5, 10, 0),
								RotationAngle.fromDegrees(tailRot2, 10, 15, 0),
								RotationAngle.fromDegrees(tailRot3, 10, 15, 0),
								RotationAngle.fromDegrees(tailRot4, 10, 20, 0),
								RotationAngle.fromDegrees(leftArm, -107.5F, 37.5F, -90F),
								RotationAngle.fromDegrees(leftArmJoint, 0, 0, 0),
								RotationAngle.fromDegrees(leftForeArm, -81.6905F, -19.4555F, 49.077F),
								RotationAngle.fromDegrees(rightArm, -107.5F, -37.5F, 90),
								RotationAngle.fromDegrees(rightArmJoint, 0, 0, 0),
								RotationAngle.fromDegrees(rightForeArm, -78.1822F, 16.4737F, -49.5249F),
								RotationAngle.fromDegrees(leftLeg, 0, 0, -2.5F),
								RotationAngle.fromDegrees(leftLegJoint, 0, 0, 0),
								RotationAngle.fromDegrees(leftLowerLeg, 25, 0, 0),
								RotationAngle.fromDegrees(rightLeg, -45, 0, 2.5F),
								RotationAngle.fromDegrees(rightLegJoint, 45.1, 0, 0),
								RotationAngle.fromDegrees(rightLowerLeg, 90, 0, 0)
						}).setAdditionalAnim(HEAD_ROTATION))
				.addPose(rhcp -> rhcp != null && !standIsFloating(rhcp) && !standInMotion(rhcp),
						new ModelPose<RHCPEntity>(new RotationAngle[] {
								RotationAngle.fromDegrees(beakLower, 0, 0, 0),
								RotationAngle.fromDegrees(body, 10, 0, 0),
								RotationAngle.fromDegrees(upperPart, 0, 0, 0),
								RotationAngle.fromDegrees(torso, 0, 0, 0),
								RotationAngle.fromDegrees(tail, -27, 0, 0),
								RotationAngle.fromDegrees(tailRot, -5, 10, 0),
								RotationAngle.fromDegrees(tailRot2, 10, 15, 0),
								RotationAngle.fromDegrees(tailRot3, 10, 15, 0),
								RotationAngle.fromDegrees(tailRot4, 10, 20, 0),
								RotationAngle.fromDegrees(leftArm, 15, 0, -32.5F),
								RotationAngle.fromDegrees(leftArmJoint, 0, 0, 0),
								RotationAngle.fromDegrees(leftForeArm, -90, 50, -60),
								RotationAngle.fromDegrees(rightArm, 15, 0, 32.5F),
								RotationAngle.fromDegrees(rightArmJoint, 0, 0, 0),
								RotationAngle.fromDegrees(rightForeArm, -90, -50, 60),
								RotationAngle.fromDegrees(leftLeg, -20, 0, -10),
								RotationAngle.fromDegrees(leftLegJoint, 0, 0, 0),
								RotationAngle.fromDegrees(leftLowerLeg, 25, 0, 0),
								RotationAngle.fromDegrees(rightLeg, -20, 0, 10),
								RotationAngle.fromDegrees(rightLegJoint, 0, 0, 0),
								RotationAngle.fromDegrees(rightLowerLeg, 25, 0, 0)
						}).setAdditionalAnim(HEAD_ROTATION))
				.addPose(rhcp -> rhcp != null && !standIsFloating(rhcp) && standInMotion(rhcp),
						new ModelPose<RHCPEntity>(new RotationAngle[] {
								RotationAngle.fromDegrees(beakLower, 0, 0, 0),
								RotationAngle.fromDegrees(body, 10, 0, 0),
								RotationAngle.fromDegrees(upperPart, 0, 0, 0),
								RotationAngle.fromDegrees(torso, 0, 0, 0),
								RotationAngle.fromDegrees(tail, -27, 0, 0),
								RotationAngle.fromDegrees(tailRot, -5, 10, 0),
								RotationAngle.fromDegrees(tailRot2, 10, 15, 0),
								RotationAngle.fromDegrees(tailRot3, 10, 15, 0),
								RotationAngle.fromDegrees(tailRot4, 10, 20, 0),
								RotationAngle.fromDegrees(leftArm, 15, 0, -32.5F),
								RotationAngle.fromDegrees(leftArmJoint, 0, 0, 0),
								RotationAngle.fromDegrees(leftForeArm, -90, 50, -60),
								RotationAngle.fromDegrees(rightArm, 15, 0, 32.5F),
								RotationAngle.fromDegrees(rightArmJoint, 0, 0, 0),
								RotationAngle.fromDegrees(rightForeArm, -90, -50, 60),
								RotationAngle.fromDegrees(leftLeg, 10, 0, -5),
								RotationAngle.fromDegrees(leftLegJoint, 0, 0, 0),
								RotationAngle.fromDegrees(leftLowerLeg, 0, 0, 2.5),
								RotationAngle.fromDegrees(rightLeg, 10, 0, 5),
								RotationAngle.fromDegrees(rightLegJoint, 0, 0, 0),
								RotationAngle.fromDegrees(rightLowerLeg, 0, 0, -2.5)
						}).setAdditionalAnim(HEAD_ROTATION));
	}

	@Override
	protected IModelPose<RHCPEntity> initIdlePose2Loop() {
		return new ConditionalModelPose<RHCPEntity>()
				.addPose(rhcp -> rhcp == null || standIsFloating(rhcp),
						new ModelPose<RHCPEntity>(new RotationAngle[] {
								RotationAngle.fromDegrees(tailRot, -5, 30, 0),
								RotationAngle.fromDegrees(tailRot2, 10, 45, 0),
								RotationAngle.fromDegrees(tailRot3, 10, 45, 0),
								RotationAngle.fromDegrees(tailRot4, 10, 60, 0)
						}))
				.addPose(rhcp -> rhcp != null && !standIsFloating(rhcp),
						new ModelPose<RHCPEntity>(new RotationAngle[] {
								RotationAngle.fromDegrees(tailRot, -5, 30, 0),
								RotationAngle.fromDegrees(tailRot2, 10, 45, 0),
								RotationAngle.fromDegrees(tailRot3, 10, 45, 0),
								RotationAngle.fromDegrees(tailRot4, 10, 60, 0),
								RotationAngle.fromDegrees(leftArm, 15, 0, -35),
								RotationAngle.fromDegrees(leftForeArm, -90, 50, -57.5F),
								RotationAngle.fromDegrees(rightArm, 15, 0, 35),
								RotationAngle.fromDegrees(rightForeArm, -90, -50, 57.5F)
						})
				);
	}

	private boolean isShiftKeyDown(RHCPEntity rhcp) {
		return rhcp.getUser() != null && rhcp.getUser().isShiftKeyDown();
	}

	private boolean standIsFloating(RHCPEntity rhcp) {
		return !(rhcp.isManuallyControlled() || rhcp.isRemotePositionFixed()) || rhcp.isNoGravity();
	}

	private boolean standInMotion(RHCPEntity rhcp) {
		return rhcp.getDeltaMovement().x != 0 && rhcp.getDeltaMovement().z != 0;
	}

	@Override
	protected IActionAnimation<RHCPEntity> getActionAnim(RHCPEntity entity, StandPose poseType) {
		if (entity.getPotency() >= 4 && (entity.getCurrentTaskAction() == InitStands.RHCP_COMBO_PUNCH.get() || entity.willHeavyPunchBeFinisher()) &&
				comboAlt.containsKey(poseType)) {
			return comboAlt.get(poseType);
		}
		else if (entity.getAttackAlt() && attackAlt.containsKey(poseType)) {
			return attackAlt.get(poseType);
		}
		return super.getActionAnim(entity, poseType);
	}
}