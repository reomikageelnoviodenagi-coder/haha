package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Draws glowing energy shapes (spheres and beams) with colored, see-through quads.
 * Use it with RenderType.lightning(), which adds the colors together so overlapping layers glow.
 * Draw the INNER layers first and the OUTER layers last.
 */
public final class EnergyRender {
    private static final float TWO_PI = (float) (Math.PI * 2.0);

    private EnergyRender() {}

    private static void v(VertexConsumer vc, Matrix4f m, float x, float y, float z, float r, float g, float b, float a) {
        vc.vertex(m, x, y, z).color(r, g, b, a).endVertex();
    }

    /** A quad drawn from both sides so it never disappears because of culling. */
    private static void quad(VertexConsumer vc, Matrix4f m, float r, float g, float b,
                             float x1, float y1, float z1, float a1,
                             float x2, float y2, float z2, float a2,
                             float x3, float y3, float z3, float a3,
                             float x4, float y4, float z4, float a4) {
        v(vc, m, x1, y1, z1, r, g, b, a1);
        v(vc, m, x2, y2, z2, r, g, b, a2);
        v(vc, m, x3, y3, z3, r, g, b, a3);
        v(vc, m, x4, y4, z4, r, g, b, a4);
        v(vc, m, x4, y4, z4, r, g, b, a4);
        v(vc, m, x3, y3, z3, r, g, b, a3);
        v(vc, m, x2, y2, z2, r, g, b, a2);
        v(vc, m, x1, y1, z1, r, g, b, a1);
    }

    public static void sphere(PoseStack pose, VertexConsumer vc, float radius, float r, float g, float b, float a) {
        sphere(pose, vc, radius, r, g, b, a, 8, 14);
    }

    public static void sphere(PoseStack pose, VertexConsumer vc, float radius, float r, float g, float b, float a,
                              int stacks, int slices) {
        Matrix4f m = pose.last().pose();
        for (int i = 0; i < stacks; i++) {
            float lat0 = (float) Math.PI * (-0.5F + (float) i / stacks);
            float lat1 = (float) Math.PI * (-0.5F + (float) (i + 1) / stacks);
            float y0 = Mth.sin(lat0) * radius;
            float y1 = Mth.sin(lat1) * radius;
            float r0 = Mth.cos(lat0) * radius;
            float r1 = Mth.cos(lat1) * radius;
            for (int j = 0; j < slices; j++) {
                float lon0 = TWO_PI * j / slices;
                float lon1 = TWO_PI * (j + 1) / slices;
                float c0 = Mth.cos(lon0);
                float s0 = Mth.sin(lon0);
                float c1 = Mth.cos(lon1);
                float s1 = Mth.sin(lon1);
                quad(vc, m, r, g, b,
                        r0 * c0, y0, r0 * s0, a,
                        r0 * c1, y0, r0 * s1, a,
                        r1 * c1, y1, r1 * s1, a,
                        r1 * c0, y1, r1 * s0, a);
            }
        }
    }

    /** A beam along +Z. Its brightness ripples along its length so it looks like flowing energy. */
    public static void beam(PoseStack pose, VertexConsumer vc, float length, float radius,
                            float r, float g, float b, float a, float age) {
        Matrix4f m = pose.last().pose();
        int rings = Math.max(2, (int) length);
        int sides = 10;
        for (int i = 0; i < rings; i++) {
            float z0 = length * i / rings;
            float z1 = length * (i + 1) / rings;
            float w0 = 0.65F + 0.35F * Mth.sin(z0 * 1.2F - age * 0.9F);
            float w1 = 0.65F + 0.35F * Mth.sin(z1 * 1.2F - age * 0.9F);
            float rad0 = radius * (1.0F + 0.07F * Mth.sin(z0 * 0.8F + age * 1.3F));
            float rad1 = radius * (1.0F + 0.07F * Mth.sin(z1 * 0.8F + age * 1.3F));
            for (int j = 0; j < sides; j++) {
                float a0 = TWO_PI * j / sides;
                float a1 = TWO_PI * (j + 1) / sides;
                quad(vc, m, r, g, b,
                        Mth.cos(a0) * rad0, Mth.sin(a0) * rad0, z0, a * w0,
                        Mth.cos(a1) * rad0, Mth.sin(a1) * rad0, z0, a * w0,
                        Mth.cos(a1) * rad1, Mth.sin(a1) * rad1, z1, a * w1,
                        Mth.cos(a0) * rad1, Mth.sin(a0) * rad1, z1, a * w1);
            }
        }
    }
}
