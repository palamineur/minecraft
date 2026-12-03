package com.noctalis.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.noctalis.EclipseGuardian;
import com.noctalis.Noctalis;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Modele du Gardien Eclipse : silhouette humanoide massive,
 * deux cornes, deux ailes et des epaulieres.
 * Texture 64x64 : tete (0,0), corps (16,16), jambe (0,16), bras (40,16),
 * cornes (32,0), aile (0,32), epaulette (32,32).
 */
public class EclipseGuardianModel extends EntityModel<EclipseGuardian> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Noctalis.MODID, "eclipse_guardian"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public EclipseGuardianModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightWing = root.getChild("right_wing");
        this.leftWing = root.getChild("left_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();

        // Tete + cornes
        p.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(32, 0).addBox(-6.0F, -13.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                        .texOffs(32, 0).addBox(4.0F, -13.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Corps
        p.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Bras avec epaulieres
        p.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(32, 32).addBox(-4.5F, -3.5F, -3.0F, 6.0F, 3.0F, 6.0F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        p.addOrReplaceChild("left_arm", CubeListBuilder.create().mirror()
                        .texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(32, 32).addBox(-1.5F, -3.5F, -3.0F, 6.0F, 3.0F, 6.0F),
                PartPose.offset(5.0F, 2.0F, 0.0F));

        // Jambes
        p.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        p.addOrReplaceChild("left_leg", CubeListBuilder.create().mirror()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        // Ailes dans le dos
        p.addOrReplaceChild("right_wing", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.0F, 1.0F, 2.0F, 0.0F, -0.6F, 0.0F));
        p.addOrReplaceChild("left_wing", CubeListBuilder.create().mirror()
                        .texOffs(0, 32).addBox(0.0F, 0.0F, 0.0F, 1.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.0F, 1.0F, 2.0F, 0.0F, 0.6F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EclipseGuardian entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;

        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;

        if (entity.isAggressive()) {
            float shake = Mth.sin(ageInTicks * 0.2F) * 0.08F;
            rightArm.xRot = -1.5F + shake;
            leftArm.xRot = -1.5F - shake;
        } else {
            rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * limbSwingAmount;
            leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
        }

        float flap = Mth.sin(ageInTicks * 0.15F) * 0.25F;
        rightWing.yRot = -0.6F - flap;
        leftWing.yRot = 0.6F + flap;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
