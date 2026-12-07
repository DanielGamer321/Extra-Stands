package com.danielgamer321.rotp_extra_dg.client.render.entity.model.stand;

import com.danielgamer321.rotp_extra_dg.action.stand.JJFCentrifugalBarrage;
import com.danielgamer321.rotp_extra_dg.action.stand.JJFRecharge;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.JJFEntity;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.client.render.entity.model.stand.HumanoidStandModel;
import com.github.standobyte.jojo.client.render.entity.pose.*;
import com.github.standobyte.jojo.client.render.entity.pose.anim.CopyBipedUserPose;
import com.github.standobyte.jojo.client.render.entity.pose.anim.PosedActionAnimation;
import com.github.standobyte.jojo.entity.stand.StandPose;

import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.HandSide;

// Made with Blockbench 4.8.3
// Exported for Minecraft version 1.15 - 1.16 with Mojang mappings
// Paste this class into your mod and generate all required imports


public class JJFModel extends HumanoidStandModel<JJFEntity> {
	private final ModelRenderer leftCentrifugeA;
	private final ModelRenderer leftCentrifugeB;
	private final ModelRenderer leftCentrifugeC;
	private final ModelRenderer rightCentrifugeA;
	private final ModelRenderer rightCentrifugeB;
	private final ModelRenderer rightCentrifugeC;

	public JJFModel() {
		super();

		addHumanoidBaseBoxes(null);
		texWidth = 128;
		texHeight = 128;

		head.texOffs(0, 16).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 1.0F, 8.0F, 0.1F, false);
		head.texOffs(28, 6).addBox(3.4F, -4.0F, -4.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(24, 6).addBox(1.1F, -4.0F, -4.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(4, 6).addBox(-2.1F, -4.0F, -4.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(0, 6).addBox(-4.4F, -4.0F, -4.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(0, 4).addBox(-4.4F, -4.0F, -2.1F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(0, 2).addBox(-4.4F, -4.0F, 1.1F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(0, 0).addBox(-4.4F, -4.0F, 3.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(4, 0).addBox(-2.1F, -4.0F, 3.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(24, 0).addBox(1.1F, -4.0F, 3.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(28, 0).addBox(3.4F, -4.0F, 3.4F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(28, 2).addBox(3.4F, -4.0F, 1.1F, 1.0F, 1.0F, 1.0F, -0.2F, false);
		head.texOffs(28, 4).addBox(3.4F, -4.0F, -2.1F, 1.0F, 1.0F, 1.0F, -0.2F, false);

		torso.texOffs(20, 64).addBox(-3.5F, 1.1F, -1.8F, 7.0F, 3.0F, 1.0F, 0.4F, false);
		torso.texOffs(0, 80).addBox(-3.0F, -0.35F, -2.35F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(4, 80).addBox(-0.5F, -0.35F, -2.35F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(8, 80).addBox(2.0F, -0.35F, -2.35F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(12, 80).addBox(3.4F, -0.35F, -1.0F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(16, 80).addBox(3.4F, -0.35F, 1.0F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(0, 82).addBox(1.0F, -0.35F, 1.4F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(4, 82).addBox(-2.0F, -0.35F, 1.4F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(8, 82).addBox(-4.35F, -0.35F, 1.0F, 1.0F, 1.0F, 1.0F, -0.25F, false);
		torso.texOffs(12, 82).addBox(-4.35F, -0.35F, -1.0F, 1.0F, 1.0F, 1.0F, -0.2F, false);

		leftArm.texOffs(49, 102).addBox(-1.9F, -2.1F, -1.5F, 4.0F, 6.0F, 3.0F, 0.1F, false);

		leftForeArm.texOffs(58, 125).addBox(1.35F, 3.125F, -0.5F, 1.0F, 2.0F, 1.0F, -0.001F, false);
		leftForeArm.texOffs(50, 123).addBox(1.1F, 2.925F, -1.5F, 1.0F, 2.0F, 3.0F, 0.099F, false);
		leftForeArm.texOffs(42, 97).addBox(1.5F, 5.1F, -2.0F, 1.0F, 1.0F, 4.0F, -0.2F, true);

		leftCentrifugeA = new ModelRenderer(this);
		leftCentrifugeA.setPos(0.0F, 0.0F, 0.0F);
		leftForeArm.addChild(leftCentrifugeA);
		leftCentrifugeA.texOffs(48, 111).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.249F, false);

		leftCentrifugeB = new ModelRenderer(this);
		leftCentrifugeB.setPos(0.0F, 0.0F, 0.0F);
		leftForeArm.addChild(leftCentrifugeB);
		leftCentrifugeB.texOffs(49, 93).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.249F, false);
		leftCentrifugeB.texOffs(49, 93).addBox(1.0F, 0.25F, -1.45F, 1.0F, 3.0F, 1.0F, 0.249F, false);
		leftCentrifugeB.texOffs(61, 93).addBox(-0.68F, 0.25F, -2.0F, 1.0F, 3.0F, 1.0F, 0.249F, false);
		leftCentrifugeB.texOffs(53, 89).addBox(0.75F, 0.25F, -1.75F, 1.0F, 3.0F, 1.0F, 0.249F, false);
		leftCentrifugeB.texOffs(57, 89).addBox(0.32F, 0.25F, -1.4F, 1.0F, 3.0F, 1.0F, 0.249F, false);

		leftCentrifugeC = new ModelRenderer(this);
		leftCentrifugeC.setPos(0.0F, 0.0F, 0.0F);
		leftForeArm.addChild(leftCentrifugeC);
		leftCentrifugeC.texOffs(49, 82).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.249F, false);
		leftCentrifugeC.texOffs(65, 82).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.449F, false);

		rightArm.texOffs(17, 102).addBox(-2.1F, -2.1F, -1.5F, 4.0F, 6.0F, 3.0F, 0.1F, false);

		rightForeArm.texOffs(26, 125).addBox(-2.35F, 3.125F, -0.5F, 1.0F, 2.0F, 1.0F, -0.001F, false);
		rightForeArm.texOffs(18, 123).addBox(-2.1F, 2.925F, -1.5F, 1.0F, 2.0F, 3.0F, 0.099F, false);
		rightForeArm.texOffs(10, 97).addBox(-2.5F, 5.1F, -2.0F, 1.0F, 1.0F, 4.0F, -0.2F, false);

		rightCentrifugeA = new ModelRenderer(this);
		rightCentrifugeA.setPos(0.0F, 0.0F, 0.0F);
		rightForeArm.addChild(rightCentrifugeA);
		rightCentrifugeA.texOffs(16, 111).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.249F, false);

		rightCentrifugeB = new ModelRenderer(this);
		rightCentrifugeB.setPos(0.0F, 0.0F, 0.0F);
		rightForeArm.addChild(rightCentrifugeB);
		rightCentrifugeB.texOffs(17, 93).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.249F, false);
		rightCentrifugeB.texOffs(17, 93).addBox(-2.0F, 0.25F, -1.45F, 1.0F, 3.0F, 1.0F, 0.249F, false);
		rightCentrifugeB.texOffs(29, 93).addBox(-0.32F, 0.25F, -2.0F, 1.0F, 3.0F, 1.0F, 0.249F, false);
		rightCentrifugeB.texOffs(21, 89).addBox(-1.75F, 0.25F, -1.75F, 1.0F, 3.0F, 1.0F, 0.249F, false);
		rightCentrifugeB.texOffs(25, 89).addBox(-1.32F, 0.25F, -1.4F, 1.0F, 3.0F, 1.0F, 0.249F, false);

		rightCentrifugeC = new ModelRenderer(this);
		rightCentrifugeC.setPos(0.0F, 0.0F, 0.0F);
		rightForeArm.addChild(rightCentrifugeC);
		rightCentrifugeC.texOffs(17, 82).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.249F, false);
		rightCentrifugeC.texOffs(33, 82).addBox(-2.0F, 0.25F, -2.0F, 4.0F, 3.0F, 4.0F, 0.449F, false);

		leftLeg.texOffs(94, 119).addBox(-0.9F, 4.5F, -2.5F, 2.0F, 2.0F, 1.0F, 0.0F, true);

		leftLowerLeg.texOffs(112, 123).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.099F, false);

		rightLeg.texOffs(62, 119).addBox(-1.1F, 4.5F, -2.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);

		rightLowerLeg.texOffs(80, 123).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.099F, false);
	}

	@Override
	public void prepareMobModel(JJFEntity entity, float walkAnimPos, float walkAnimSpeed, float partialTick) {
		super.prepareMobModel(entity, walkAnimPos, walkAnimSpeed, partialTick);
		if (leftCentrifugeA != null) {
			leftCentrifugeA.visible = entity == null || !(entity.itsReloadingL() || (entity.centrifugesRunning() && entity.itsInTwoHandedMode()));
		}
		if (leftCentrifugeB != null) {
			leftCentrifugeB.visible = entity != null && entity.itsReloadingL();
		}
		if (leftCentrifugeC != null) {
			leftCentrifugeC.visible = entity != null && entity.centrifugesRunning() && entity.itsInTwoHandedMode();
		}
		if (rightCentrifugeA != null) {
			rightCentrifugeA.visible = entity == null || !(entity.itsReloadingR() || entity.centrifugesRunning());
		}
		if (rightCentrifugeB != null) {
			rightCentrifugeB.visible = entity != null && entity.itsReloadingR();
		}
		if (rightCentrifugeC != null) {
			rightCentrifugeC.visible = entity != null && entity.centrifugesRunning();
		}
	}

	@Override
	protected RotationAngle[][] initSummonPoseRotations() {
		return new RotationAngle[][] {
				new RotationAngle[] {
						RotationAngle.fromDegrees(head, 5F, -20F, 0F),
						RotationAngle.fromDegrees(body, 10F, -20F, 0F),
						RotationAngle.fromDegrees(upperPart, 0F, 0F, 0F),
						RotationAngle.fromDegrees(leftArm, 5F, 0F, -30F),
						RotationAngle.fromDegrees(leftArmJoint, -52.5F, 0F, 0F),
						RotationAngle.fromDegrees(leftForeArm, -75F, 15F, 90F),
						RotationAngle.fromDegrees(rightArm, -38.6322F, -0.9905F, 20.0543F),
						RotationAngle.fromDegrees(rightArmJoint, -30F, 0F, 0F),
						RotationAngle.fromDegrees(rightForeArm, -84.4266F, 18.6042F, -97.1154F),
						RotationAngle.fromDegrees(leftLeg, -90F, -30F, 0F),
						RotationAngle.fromDegrees(leftLegJoint, -30F, 0F, 0F),
						RotationAngle.fromDegrees(leftLowerLeg, 120F, 0, 0F),
						RotationAngle.fromDegrees(rightLeg, -45F, 10, 0F),
						RotationAngle.fromDegrees(rightLegJoint, -37.5F, 0, 0F),
						RotationAngle.fromDegrees(rightLowerLeg, 105F, 0F, 0F)
				}
		};
	}

	@Override
	protected void initActionPoses() {
		IModelPose<JJFEntity> punchPose1 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, -7.5, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, 35.4483F, -11.2852F, -22.4046F),
				RotationAngle.fromDegrees(leftForeArm, -92.1346F, -47.3775F, 44.3176F),
				RotationAngle.fromDegrees(rightArm, 35.4483F, 11.2852F, 22.4046F),
				RotationAngle.fromDegrees(rightForeArm, -92.1346F, 47.3775F, -44.3176F),
				RotationAngle.fromDegrees(leftLeg, -22.42F, -9.96F, -0.88F),
				RotationAngle.fromDegrees(leftLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 47.56F, 4.42F, 0.23F),
				RotationAngle.fromDegrees(rightLeg, -22.42F, 9.96F, 0.88F),
				RotationAngle.fromDegrees(rightLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 47.56F, -4.42F, -0.23F)
		});
		IModelPose<JJFEntity> punchPose2 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, -10F, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, 36.1408F, -15.3418F, -25.4092F),
				RotationAngle.fromDegrees(leftForeArm, -91.9568F, -42.3807F, 44.0658F),
				RotationAngle.fromDegrees(rightArm, 36.1408F, 15.3418F, 25.4092F),
				RotationAngle.fromDegrees(rightForeArm, -91.9568F, 42.3807F, -44.0658F),
				RotationAngle.fromDegrees(leftLeg, -17.42F, -9.96F, -0.88F),
				RotationAngle.fromDegrees(leftLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 42.56F, 4.42F, 0.23F),
				RotationAngle.fromDegrees(rightLeg, -17.42F, 9.96F, 0.88F),
				RotationAngle.fromDegrees(rightLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 42.56F, -4.42F, -0.23F)
		});
		IModelPose<JJFEntity> punchPose3 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 10F, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, -98.7103F, -1.0975F, -1.1415F),
				RotationAngle.fromDegrees(leftForeArm, -1.135F, -0.9007F, 0.2542F),
				RotationAngle.fromDegrees(rightArm, -98.7103F, 1.0975F, 1.1415F),
				RotationAngle.fromDegrees(rightForeArm, -1.135F, 0.9007F, -0.2542F),
				RotationAngle.fromDegrees(leftLeg, -17.3F, -6.38F, -2F),
				RotationAngle.fromDegrees(leftLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 42.56F, 4.42F, 0.23F),
				RotationAngle.fromDegrees(rightLeg, -28.47F, 4.35F, 3.91F),
				RotationAngle.fromDegrees(rightLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 42.56F, -4.42F, -0.23F)
		});
		IModelPose<JJFEntity> punchPose4 = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 47.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, -136.21F, -1.1F, -1.14F),
				RotationAngle.fromDegrees(leftForeArm, -51.7057F, 88.5476F, -51.4647F),
				RotationAngle.fromDegrees(rightArm, -136.21F, 1.1F, 1.14F),
				RotationAngle.fromDegrees(rightForeArm, -51.7057F, -88.5476F, 51.4647F),
				RotationAngle.fromDegrees(leftLeg, -17.1704F, -2.7982F, -3.1221F),
				RotationAngle.fromDegrees(leftLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 42.7352F, 1.0314F, 3.9113F),
				RotationAngle.fromDegrees(rightLeg, -39.5123F, -1.2645F, 6.9474F),
				RotationAngle.fromDegrees(rightLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 67.6076F, 2.5147F, -3.0886F)
		});

		actionAnim.put(StandPose.HEAVY_ATTACK_FINISHER, new PosedActionAnimation.Builder<JJFEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ModelPoseTransitionMultiple.Builder<>(idlePose)
						.addPose(0.27273F, punchPose1)
						.addPose(0.63636F, punchPose2)
						.addPose(0.81818F, punchPose3)
						.build(punchPose4))
				.addPose(StandEntityAction.Phase.PERFORM, new ModelPoseTransition<>(punchPose4, punchPose4))
				.addPose(StandEntityAction.Phase.RECOVERY, new ModelPoseTransitionMultiple.Builder<>(punchPose4)
						.addPose(0.5F, punchPose4)
						.build(idlePose))
				.build(idlePose));

		RotationAngle[] rechargeRotations = new RotationAngle[] {
				RotationAngle.fromDegrees(head, 18.801F, 33.0408F, 3.6059F),
				RotationAngle.fromDegrees(rightArm, -10.477F, 0.8892F, 4.8935F),
				RotationAngle.fromDegrees(rightForeArm, -50F, 0F, 0F)
		};
		actionAnim.put(JJFRecharge.RECHARGE_POSE, new PosedActionAnimation.Builder<JJFEntity>()
				.addPose(StandEntityAction.Phase.BUTTON_HOLD, new ConditionalModelPose<JJFEntity>()
						.addPose(stand -> !stand.isArmsOnlyMode() && stand.getUser() != null && stand.getUser().getMainArm() == HandSide.RIGHT,
								new ModelPose<JJFEntity>(rechargeRotations))
						.addPose(stand -> !stand.isArmsOnlyMode() && stand.getUser() != null && stand.getUser().getMainArm() == HandSide.LEFT,
								new ModelPose<JJFEntity>(mirrorAngles(rechargeRotations)))
						.addPose(stand -> stand.isArmsOnlyMode(),
								new CopyBipedUserPose<>(this))
				)
				.build(idlePose));

		ModelPose<JJFEntity> rangedPoseA = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(rightArm, -100F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, 0F, 90F, 0F)
		});
		ModelPose<JJFEntity> rangedPoseB = new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(leftArm, -100F, 0F, 0F),
				RotationAngle.fromDegrees(leftForeArm, 0F, 90F, 0F),
				RotationAngle.fromDegrees(rightArm, -100F, 0F, 0F),
				RotationAngle.fromDegrees(rightForeArm, 0F, 90F, 0F)
		});
		actionAnim.put(StandPose.RANGED_ATTACK, new PosedActionAnimation.Builder<JJFEntity>()
				.addPose(StandEntityAction.Phase.WINDUP, new ConditionalModelPose<JJFEntity>()
						.addPose(stand -> !stand.itsInTwoHandedMode(), new ModelPoseTransition<>(rangedPoseA, rangedPoseA))
						.addPose(stand -> stand.itsInTwoHandedMode(), new ModelPoseTransition<>(rangedPoseB, rangedPoseB)))
				.addPose(StandEntityAction.Phase.PERFORM, new ConditionalModelPose<JJFEntity>()
						.addPose(stand -> !stand.itsInTwoHandedMode(), new ModelPoseTransition<>(rangedPoseA, rangedPoseA))
						.addPose(stand -> stand.itsInTwoHandedMode(), new ModelPoseTransition<>(rangedPoseB, rangedPoseB)))
				.build(idlePose));

		actionAnim.put(JJFCentrifugalBarrage.RANGED_BARRAGE, new PosedActionAnimation.Builder<JJFEntity>()
				.addPose(StandEntityAction.Phase.BUTTON_HOLD, new ConditionalModelPose<JJFEntity>()
						.addPose(stand -> !stand.itsInTwoHandedMode(), rangedPoseA)
						.addPose(stand -> stand.itsInTwoHandedMode(), rangedPoseB))
				.build(idlePose));

		super.initActionPoses();
	}

	@Override
	protected ModelPose<JJFEntity> initIdlePose() {
		return new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(body, 10F, 0F, 0F),
				RotationAngle.fromDegrees(upperPart, 0F, 0F, 0F),
				RotationAngle.fromDegrees(torso, 0F, 0F, 0F),
				RotationAngle.fromDegrees(leftArm, -29.7806F, 25.1626F, -40.8218F),
				RotationAngle.fromDegrees(leftForeArm, -48.493F, 45.7605F, 5.3032F),
				RotationAngle.fromDegrees(rightArm, -30.9174F, -26.5632F, 31.4689F),
				RotationAngle.fromDegrees(rightForeArm, -19.8423F, -2.5587F, -7.0524F),
				RotationAngle.fromDegrees(leftLeg, -44.8398F, -19.9802F, -0.9096F),
				RotationAngle.fromDegrees(leftLegJoint, 50F, 0F, 0F),
				RotationAngle.fromDegrees(leftLowerLeg, 85F, 10F, 0F),
				RotationAngle.fromDegrees(rightLeg, -37.4233F, 9.9616F, 0.8804F),
				RotationAngle.fromDegrees(rightLegJoint, 32.5F, 0F, 0F),
				RotationAngle.fromDegrees(rightLowerLeg, 57.5581F, -4.4231F, -0.2344F)
		});
	}

	@Override
	protected ModelPose<JJFEntity> initIdlePose2Loop() {
		return new ModelPose<>(new RotationAngle[] {
				RotationAngle.fromDegrees(leftArm, -29.4596F, 24.8373F, -43.1466F),
				RotationAngle.fromDegrees(rightArm, -30.6586F, -26.1945F, 33.8159F)
		});
	}
}