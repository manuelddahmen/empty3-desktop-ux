/*
 *
 *  *
 *  *  * Copyright (c) 2026. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2026 Manuel Daniel Dahmen
 *  *  *
 *  *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *  *    you may not use this file except in compliance with the License.
 *  *  *    You may obtain a copy of the License at
 *  *  *
 *  *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *  *
 *  *  *    Unless required by applicable law or agreed to in writing, software
 *  *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *  *    See the License for the specific language governing permissions and
 *  *  *    limitations under the License.
 *  *
 *  *
 *
 *

 *
 */

package one.empty3.games;

import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLJPanel;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.awt.AWTGLReadBufferUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkApplicationInfo;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import one.empty3.NativeLookAndFeelSwing;
import one.empty3.library.*;
import one.empty3.library.Polygon;
import one.empty3.library.core.nurbs.ParametricCurve;
import one.empty3.library.core.nurbs.ParametricSurface;
import one.empty3.library.core.tribase.TRIObjetGenerateur;
import one.empty3.libs.Color;
import one.empty3.libs.Image;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Interactive 3D Human Animation and Rendering System.
 * Supports modular anatomical joint tracking, smooth pose transitions with
 * easing,
 * 3D character displacement ands yaw orientation, real-time GUI game
 * controller,
 * and command-line automation REPL.
 */
public class InteractiveHumanRenderer2 {

    // =========================================================================
    // 1. ANATOMICAL SKELETAL JOINT DESCRIPTORS
    // =========================================================================

    public enum JointType {
        HEAD, JAW, NOSE, NECK,
        SHOULDER_L, SHOULDER_R,
        ELBOW_L, ELBOW_R,
        WRIST_L, WRIST_R,
        HAND_L, HAND_R,
        HIP_L, HIP_R,
        KNEE_L, KNEE_R,
        ANKLE_L, ANKLE_R,
        FOOT_L_START, FOOT_L_END,
        FOOT_R_START, FOOT_R_END
    }

    // =========================================================================
    // 2. POSE STATE & MATHEMATICAL INTERPOLATION
    // =========================================================================

    public static class PoseState {
        private final Map<JointType, Point3D> joints = new EnumMap<>(JointType.class);

        public PoseState() {
        }

        public PoseState(Map<JointType, Point3D> initialJoints) {
            if (initialJoints != null) {
                for (Map.Entry<JointType, Point3D> entry : initialJoints.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        joints.put(entry.getKey(), copyPoint(entry.getValue()));
                    }
                }
            }
        }

        public Point3D get(JointType joint) {
            Point3D p = joints.get(joint);
            return p != null ? p : Point3D.O0;
        }

        public void set(JointType joint, Point3D point) {
            if (joint != null && point != null) {
                joints.put(joint, copyPoint(point));
            }
        }

        public boolean has(JointType joint) {
            return joints.containsKey(joint);
        }

        public Map<JointType, Point3D> getJoints() {
            return Collections.unmodifiableMap(joints);
        }

        public PoseState copy() {
            PoseState copy = new PoseState();
            for (Map.Entry<JointType, Point3D> entry : joints.entrySet()) {
                copy.set(entry.getKey(), entry.getValue());
            }
            return copy;
        }

        public static double smoothstep(double t) {
            double clamped = Math.max(0.0, Math.min(1.0, t));
            return clamped * clamped * (3.0 - 2.0 * clamped);
        }

        public static Point3D lerp(Point3D a, Point3D b, double t) {
            if (a == null && b == null)
                return Point3D.O0;
            if (a == null)
                return copyPoint(b);
            if (b == null)
                return copyPoint(a);
            return new Point3D(
                    a.getX() + (b.getX() - a.getX()) * t,
                    a.getY() + (b.getY() - a.getY()) * t,
                    a.getZ() + (b.getZ() - a.getZ()) * t);
        }

        private static Point3D copyPoint(Point3D p) {
            return new Point3D(p.getX(), p.getY(), p.getZ());
        }

        public PoseState interpolate(PoseState target, double t) {
            if (target == null)
                return copy();
            PoseState result = new PoseState();
            for (JointType jt : JointType.values()) {
                Point3D p1 = this.get(jt);
                Point3D p2 = target.get(jt);
                result.set(jt, lerp(p1, p2, t));
            }
            return result;
        }

        public PoseState interpolateSmooth(PoseState target, double t) {
            return interpolate(target, smoothstep(t));
        }

        public PoseState transform(Point3D translation, double yawRadians) {
            PoseState world = new PoseState();
            double cos = Math.cos(yawRadians);
            double sin = Math.sin(yawRadians);
            double tx = translation != null ? translation.getX() : 0.0;
            double ty = translation != null ? translation.getY() : 0.0;
            double tz = translation != null ? translation.getZ() : 0.0;

            for (Map.Entry<JointType, Point3D> entry : joints.entrySet()) {
                Point3D local = entry.getValue();
                double lx = local.getX();
                double ly = local.getY();
                double lz = local.getZ();

                // Rotate around vertical Y axis
                double rx = lx * cos + lz * sin;
                double ry = ly;
                double rz = -lx * sin + lz * cos;

                world.set(entry.getKey(), new Point3D(rx + tx, ry + ty, rz + tz));
            }
            return world;
        }
    }

    // =========================================================================
    // 3. CENTRALIZED POSE LIBRARY (SWEET & NATURAL BIOMECHANICAL MOTION)
    // =========================================================================

    public static class PoseLibrary {

        public static PoseState stand() {
            return stand(0.0);
        }

        public static PoseState stand(double breathPhase) {
            PoseState pose = new PoseState();
            double breath = 0.008 * Math.sin(breathPhase);
            double armRelax = 0.006 * Math.sin(breathPhase - 0.5);

            double yHead = 1.62 + breath;
            double yJaw = 1.54 + breath;
            double yNose = 1.52 + breath;
            double yNeck = 1.44 + breath * 0.8;
            double yShoulders = 1.36 + breath * 0.9;
            double yElbows = 1.08 + breath * 0.5;
            double yWrists = 0.88 + breath * 0.2;
            double yHips = 0.84;
            double yKnees = 0.48;
            double yAnkles = 0.12;

            pose.set(JointType.HEAD, new Point3D(0.0, yHead, 0.0));
            pose.set(JointType.JAW, new Point3D(0.0, yJaw, 0.03));
            pose.set(JointType.NOSE, new Point3D(0.0, yNose, 0.10));
            pose.set(JointType.NECK, new Point3D(0.0, yNeck, 0.0));

            pose.set(JointType.SHOULDER_L, new Point3D(-0.18 - armRelax * 0.3, yShoulders, 0.0));
            pose.set(JointType.SHOULDER_R, new Point3D(0.18 + armRelax * 0.3, yShoulders, 0.0));
            pose.set(JointType.ELBOW_L, new Point3D(-0.24 - armRelax, yElbows, -0.02));
            pose.set(JointType.ELBOW_R, new Point3D(0.24 + armRelax, yElbows, -0.02));
            pose.set(JointType.WRIST_L, new Point3D(-0.26 - armRelax, yWrists, 0.03));
            pose.set(JointType.WRIST_R, new Point3D(0.26 + armRelax, yWrists, 0.03));
            pose.set(JointType.HAND_L, new Point3D(-0.27 - armRelax, yWrists - 0.10, 0.05));
            pose.set(JointType.HAND_R, new Point3D(0.27 + armRelax, yWrists - 0.10, 0.05));

            pose.set(JointType.HIP_L, new Point3D(-0.09, yHips, 0.0));
            pose.set(JointType.HIP_R, new Point3D(0.09, yHips, 0.0));
            pose.set(JointType.KNEE_L, new Point3D(-0.09, yKnees, 0.01));
            pose.set(JointType.KNEE_R, new Point3D(0.09, yKnees, 0.01));
            pose.set(JointType.ANKLE_L, new Point3D(-0.09, yAnkles, 0.0));
            pose.set(JointType.ANKLE_R, new Point3D(0.09, yAnkles, 0.0));
            pose.set(JointType.FOOT_L_START, new Point3D(-0.09, yAnkles - 0.06, -0.05));
            pose.set(JointType.FOOT_L_END, new Point3D(-0.09, yAnkles - 0.08, 0.15));
            pose.set(JointType.FOOT_R_START, new Point3D(0.09, yAnkles - 0.06, -0.05));
            pose.set(JointType.FOOT_R_END, new Point3D(0.09, yAnkles - 0.08, 0.15));

            return pose;
        }

        public static PoseState handsUp() {
            PoseState pose = stand();
            pose.set(JointType.ELBOW_L, new Point3D(-0.22, 1.55, 0.02));
            pose.set(JointType.ELBOW_R, new Point3D(0.22, 1.55, 0.02));
            pose.set(JointType.WRIST_L, new Point3D(-0.24, 1.82, 0.06));
            pose.set(JointType.WRIST_R, new Point3D(0.24, 1.82, 0.06));
            pose.set(JointType.HAND_L, new Point3D(-0.25, 1.95, 0.08));
            pose.set(JointType.HAND_R, new Point3D(0.25, 1.95, 0.08));
            return pose;
        }

        public static PoseState sit() {
            PoseState pose = new PoseState();
            double ySeat = 0.45;
            double thighLength = 0.36;
            double dy = 0.84 - ySeat;

            pose.set(JointType.HEAD, new Point3D(0.0, 1.62 - dy, 0.02));
            pose.set(JointType.JAW, new Point3D(0.0, 1.54 - dy, 0.05));
            pose.set(JointType.NOSE, new Point3D(0.0, 1.52 - dy, 0.12));
            pose.set(JointType.NECK, new Point3D(0.0, 1.44 - dy, 0.01));

            pose.set(JointType.SHOULDER_L, new Point3D(-0.18, 1.36 - dy, 0.0));
            pose.set(JointType.SHOULDER_R, new Point3D(0.18, 1.36 - dy, 0.0));

            pose.set(JointType.ELBOW_L, new Point3D(-0.23, 1.08 - dy + 0.04, 0.12));
            pose.set(JointType.ELBOW_R, new Point3D(0.23, 1.08 - dy + 0.04, 0.12));
            pose.set(JointType.WRIST_L, new Point3D(-0.18, 0.54, 0.25));
            pose.set(JointType.WRIST_R, new Point3D(0.18, 0.54, 0.25));
            pose.set(JointType.HAND_L, new Point3D(-0.15, 0.51, 0.32));
            pose.set(JointType.HAND_R, new Point3D(0.15, 0.51, 0.32));

            pose.set(JointType.HIP_L, new Point3D(-0.09, ySeat, 0.0));
            pose.set(JointType.HIP_R, new Point3D(0.09, ySeat, 0.0));
            pose.set(JointType.KNEE_L, new Point3D(-0.10, ySeat, thighLength));
            pose.set(JointType.KNEE_R, new Point3D(0.10, ySeat, thighLength));
            pose.set(JointType.ANKLE_L, new Point3D(-0.10, 0.12, thighLength + 0.02));
            pose.set(JointType.ANKLE_R, new Point3D(0.10, 0.12, thighLength + 0.02));

            pose.set(JointType.FOOT_L_START, new Point3D(-0.10, 0.06, thighLength - 0.03));
            pose.set(JointType.FOOT_L_END, new Point3D(-0.10, 0.04, thighLength + 0.17));
            pose.set(JointType.FOOT_R_START, new Point3D(0.10, 0.06, thighLength - 0.03));
            pose.set(JointType.FOOT_R_END, new Point3D(0.10, 0.04, thighLength + 0.17));

            return pose;
        }

        public static PoseState lieDown() {
            PoseState stand = stand();
            PoseState lie = new PoseState();
            for (JointType jt : JointType.values()) {
                Point3D p = stand.get(jt);
                lie.set(jt, new Point3D(p.getX(), 0.12 + p.getZ(), p.getY() - 0.80));
            }
            return lie;
        }

        public static PoseState crouch() {
            PoseState pose = new PoseState();
            double yCrouch = 0.35;
            double dy = 0.84 - yCrouch;

            pose.set(JointType.HEAD, new Point3D(0.0, 1.62 - dy + 0.05, 0.15));
            pose.set(JointType.JAW, new Point3D(0.0, 1.54 - dy + 0.05, 0.18));
            pose.set(JointType.NOSE, new Point3D(0.0, 1.52 - dy + 0.05, 0.25));
            pose.set(JointType.NECK, new Point3D(0.0, 1.44 - dy + 0.03, 0.12));

            pose.set(JointType.SHOULDER_L, new Point3D(-0.18, 1.36 - dy + 0.02, 0.10));
            pose.set(JointType.SHOULDER_R, new Point3D(0.18, 1.36 - dy + 0.02, 0.10));

            pose.set(JointType.ELBOW_L, new Point3D(-0.24, 0.65, 0.22));
            pose.set(JointType.ELBOW_R, new Point3D(0.24, 0.65, 0.22));
            pose.set(JointType.WRIST_L, new Point3D(-0.20, 0.42, 0.32));
            pose.set(JointType.WRIST_R, new Point3D(0.20, 0.42, 0.32));
            pose.set(JointType.HAND_L, new Point3D(-0.18, 0.38, 0.36));
            pose.set(JointType.HAND_R, new Point3D(0.18, 0.38, 0.36));

            pose.set(JointType.HIP_L, new Point3D(-0.09, yCrouch, -0.05));
            pose.set(JointType.HIP_R, new Point3D(0.09, yCrouch, -0.05));
            pose.set(JointType.KNEE_L, new Point3D(-0.12, 0.38, 0.28));
            pose.set(JointType.KNEE_R, new Point3D(0.12, 0.38, 0.28));
            pose.set(JointType.ANKLE_L, new Point3D(-0.09, 0.10, 0.0));
            pose.set(JointType.ANKLE_R, new Point3D(0.09, 0.10, 0.0));

            pose.set(JointType.FOOT_L_START, new Point3D(-0.09, 0.06, -0.05));
            pose.set(JointType.FOOT_L_END, new Point3D(-0.09, 0.04, 0.15));
            pose.set(JointType.FOOT_R_START, new Point3D(0.09, 0.06, -0.05));
            pose.set(JointType.FOOT_R_END, new Point3D(0.09, 0.04, 0.15));

            return pose;
        }

        /**
         * Sweet, natural human walking gait with pelvic sway, double-frequency vertical
         * bobbing,
         * counter-rotating shoulders, smooth knee flexion, and foot swing clearance.
         */
        public static PoseState walk(double t) {
            PoseState pose = new PoseState();

            double sinT = Math.sin(t);
            double cosT = Math.cos(t);
            double sinOpp = -sinT;
            double cosOpp = -cosT;

            // Gentle vertical bounce twice per stride cycle + subtle lateral weight shift
            double bob = 0.022 * Math.sin(2.0 * t - Math.PI * 0.25);
            double swayX = 0.018 * cosT;
            double forwardLean = 0.025;

            // Head & Neck (softly stabilized with tiny natural nod)
            pose.set(JointType.HEAD, new Point3D(swayX * 0.5, 1.62 + bob * 0.85, forwardLean));
            pose.set(JointType.JAW, new Point3D(swayX * 0.5, 1.54 + bob * 0.85, forwardLean + 0.03));
            pose.set(JointType.NOSE, new Point3D(swayX * 0.5, 1.52 + bob * 0.85, forwardLean + 0.10));
            pose.set(JointType.NECK, new Point3D(swayX * 0.65, 1.44 + bob * 0.9, forwardLean * 0.8));

            // Shoulders counter-rotate gently opposite to hips
            double shoulderTwist = 0.032 * sinT;
            pose.set(JointType.SHOULDER_L,
                    new Point3D(-0.18 + swayX * 0.7, 1.36 + bob - 0.008 * sinT, -shoulderTwist + forwardLean * 0.6));
            pose.set(JointType.SHOULDER_R,
                    new Point3D(0.18 + swayX * 0.7, 1.36 + bob + 0.008 * sinT, shoulderTwist + forwardLean * 0.6));

            // Pelvis / Hips rotate with the advancing leg
            double hipTwist = 0.025 * sinT;
            pose.set(JointType.HIP_L, new Point3D(-0.09 + swayX, 0.84 + bob + 0.010 * sinT, hipTwist));
            pose.set(JointType.HIP_R, new Point3D(0.09 + swayX, 0.84 + bob - 0.010 * sinT, -hipTwist));

            // Left Leg gait (cosT > 0 is forward swing phase; cosT < 0 is stance push-off)
            double strideL = 0.23 * sinT;
            double liftL = Math.max(0.0, cosT) * 0.065 + Math.max(0.0, -sinT) * 0.025;
            double kneeForwardL = strideL * 0.78 + Math.max(0.0, cosT) * 0.08;
            double kneeHeightL = 0.48 + bob + Math.max(0.0, cosT) * 0.04;
            pose.set(JointType.KNEE_L, new Point3D(-0.09 + swayX * 0.5, kneeHeightL, kneeForwardL));
            pose.set(JointType.ANKLE_L, new Point3D(-0.09 + swayX * 0.3, 0.12 + liftL, strideL - 0.02));
            double toeTiltL = 0.015 * sinT;
            pose.set(JointType.FOOT_L_START, new Point3D(-0.09 + swayX * 0.3, 0.06 + liftL - toeTiltL, strideL - 0.07));
            pose.set(JointType.FOOT_L_END, new Point3D(-0.09 + swayX * 0.3, 0.04 + liftL + toeTiltL, strideL + 0.13));

            // Right Leg gait (opposite phase)
            double strideR = 0.23 * sinOpp;
            double liftR = Math.max(0.0, cosOpp) * 0.065 + Math.max(0.0, -sinOpp) * 0.025;
            double kneeForwardR = strideR * 0.78 + Math.max(0.0, cosOpp) * 0.08;
            double kneeHeightR = 0.48 + bob + Math.max(0.0, cosOpp) * 0.04;
            pose.set(JointType.KNEE_R, new Point3D(0.09 + swayX * 0.5, kneeHeightR, kneeForwardR));
            pose.set(JointType.ANKLE_R, new Point3D(0.09 + swayX * 0.3, 0.12 + liftR, strideR - 0.02));
            double toeTiltR = 0.015 * sinOpp;
            pose.set(JointType.FOOT_R_START, new Point3D(0.09 + swayX * 0.3, 0.06 + liftR - toeTiltR, strideR - 0.07));
            pose.set(JointType.FOOT_R_END, new Point3D(0.09 + swayX * 0.3, 0.04 + liftR + toeTiltR, strideR + 0.13));

            // Sweet relaxed arm pendulum with natural elbow bend on forward swing
            double armSwingL = 0.18 * sinOpp;
            double elbowBendL = Math.max(0.0, sinOpp) * 0.07;
            pose.set(JointType.ELBOW_L, new Point3D(-0.24 + swayX * 0.5, 1.08 + bob, armSwingL * 0.75 - 0.01));
            pose.set(JointType.WRIST_L, new Point3D(-0.25 + swayX * 0.4, 0.88 + bob + elbowBendL * 0.6,
                    armSwingL * 1.35 + elbowBendL + 0.03));
            pose.set(JointType.HAND_L, new Point3D(-0.26 + swayX * 0.4, 0.78 + bob + elbowBendL * 0.7,
                    armSwingL * 1.50 + elbowBendL + 0.05));

            double armSwingR = 0.18 * sinT;
            double elbowBendR = Math.max(0.0, sinT) * 0.07;
            pose.set(JointType.ELBOW_R, new Point3D(0.24 + swayX * 0.5, 1.08 + bob, armSwingR * 0.75 - 0.01));
            pose.set(JointType.WRIST_R, new Point3D(0.25 + swayX * 0.4, 0.88 + bob + elbowBendR * 0.6,
                    armSwingR * 1.35 + elbowBendR + 0.03));
            pose.set(JointType.HAND_R, new Point3D(0.26 + swayX * 0.4, 0.78 + bob + elbowBendR * 0.7,
                    armSwingR * 1.50 + elbowBendR + 0.05));

            return pose;
        }

        public static PoseState run(double t) {
            PoseState stand = stand();
            PoseState pose = new PoseState();

            double sinT = Math.sin(t);
            double cosT = Math.cos(t);
            double sinOpp = -sinT;
            double cosOpp = -cosT;

            double bounce = 0.055 * Math.sin(2.0 * t - Math.PI * 0.2);
            double swayX = 0.022 * cosT;
            double lean = 0.09;

            pose.set(JointType.HEAD, stand.get(JointType.HEAD).plus(new Point3D(swayX * 0.4, bounce, lean + 0.04)));
            pose.set(JointType.JAW, stand.get(JointType.JAW).plus(new Point3D(swayX * 0.4, bounce, lean + 0.06)));
            pose.set(JointType.NOSE, stand.get(JointType.NOSE).plus(new Point3D(swayX * 0.4, bounce, lean + 0.08)));
            pose.set(JointType.NECK, stand.get(JointType.NECK).plus(new Point3D(swayX * 0.6, bounce, lean + 0.03)));

            double shoulderTwist = 0.05 * sinT;
            pose.set(JointType.SHOULDER_L,
                    stand.get(JointType.SHOULDER_L).plus(new Point3D(swayX * 0.7, bounce, lean - shoulderTwist)));
            pose.set(JointType.SHOULDER_R,
                    stand.get(JointType.SHOULDER_R).plus(new Point3D(swayX * 0.7, bounce, lean + shoulderTwist)));

            double swing = 0.38 * sinT;
            double swingOpp = 0.38 * sinOpp;

            pose.set(JointType.HIP_L, stand.get(JointType.HIP_L).plus(new Point3D(swayX, bounce, 0.03 * sinT)));
            pose.set(JointType.HIP_R, stand.get(JointType.HIP_R).plus(new Point3D(swayX, bounce, -0.03 * sinT)));

            double kneeLiftL = Math.max(0.0, cosT) * 0.10 + Math.max(0.0, sinT) * 0.05;
            double heelKickL = Math.max(0.0, -sinT) * 0.16 + Math.max(0.0, cosT) * 0.08;
            pose.set(JointType.KNEE_L,
                    new Point3D(-0.09 + swayX * 0.5, 0.48 + bounce + kneeLiftL, swing * 0.85 + lean));
            pose.set(JointType.ANKLE_L,
                    new Point3D(-0.09 + swayX * 0.3, 0.13 + bounce + heelKickL, swing - heelKickL * 0.45));
            pose.set(JointType.FOOT_L_START,
                    new Point3D(-0.09 + swayX * 0.3, 0.07 + bounce + heelKickL, swing - heelKickL * 0.45 - 0.05));
            pose.set(JointType.FOOT_L_END,
                    new Point3D(-0.09 + swayX * 0.3, 0.05 + bounce + heelKickL, swing - heelKickL * 0.45 + 0.15));

            double kneeLiftR = Math.max(0.0, cosOpp) * 0.10 + Math.max(0.0, sinOpp) * 0.05;
            double heelKickR = Math.max(0.0, -sinOpp) * 0.16 + Math.max(0.0, cosOpp) * 0.08;
            pose.set(JointType.KNEE_R,
                    new Point3D(0.09 + swayX * 0.5, 0.48 + bounce + kneeLiftR, swingOpp * 0.85 + lean));
            pose.set(JointType.ANKLE_R,
                    new Point3D(0.09 + swayX * 0.3, 0.13 + bounce + heelKickR, swingOpp - heelKickR * 0.45));
            pose.set(JointType.FOOT_R_START,
                    new Point3D(0.09 + swayX * 0.3, 0.07 + bounce + heelKickR, swingOpp - heelKickR * 0.45 - 0.05));
            pose.set(JointType.FOOT_R_END,
                    new Point3D(0.09 + swayX * 0.3, 0.05 + bounce + heelKickR, swingOpp - heelKickR * 0.45 + 0.15));

            pose.set(JointType.ELBOW_L, new Point3D(-0.24 + swayX * 0.5, 1.13 + bounce, swingOpp * 0.75 + lean));
            pose.set(JointType.WRIST_L,
                    new Point3D(-0.22 + swayX * 0.4, 1.22 + bounce + 0.04 * sinOpp, swingOpp * 0.78 + lean + 0.18));
            pose.set(JointType.HAND_L,
                    new Point3D(-0.20 + swayX * 0.4, 1.24 + bounce + 0.05 * sinOpp, swingOpp * 0.80 + lean + 0.24));

            pose.set(JointType.ELBOW_R, new Point3D(0.24 + swayX * 0.5, 1.13 + bounce, swing * 0.75 + lean));
            pose.set(JointType.WRIST_R,
                    new Point3D(0.22 + swayX * 0.4, 1.22 + bounce + 0.04 * sinT, swing * 0.78 + lean + 0.18));
            pose.set(JointType.HAND_R,
                    new Point3D(0.20 + swayX * 0.4, 1.24 + bounce + 0.05 * sinT, swing * 0.80 + lean + 0.24));

            return pose;
        }

        public static PoseState getPose(String name) {
            return getPose(name, 0.0);
        }

        public static PoseState getPose(String name, double cycleTime) {
            if (name == null)
                return stand(cycleTime * 0.4);
            String clean = name.trim().toLowerCase().replaceAll("[_\\-\\s]", "");
            switch (clean) {
                case "stand":
                case "debout":
                case "1":
                    return stand(cycleTime * 0.4);
                case "handsup":
                case "mainsenlair":
                case "2":
                    return handsUp();
                case "sit":
                case "assis":
                case "3":
                    return sit();
                case "liedown":
                case "couche":
                case "4":
                    return lieDown();
                case "walk":
                case "marche":
                case "5":
                    return walk(cycleTime);
                case "run":
                case "course":
                case "6":
                    return run(cycleTime);
                case "crouch":
                case "accroupi":
                    return crouch();
                default:
                    return stand(cycleTime * 0.4);
            }
        }

        public static boolean isCyclic(String name) {
            if (name == null)
                return false;
            String clean = name.trim().toLowerCase().replaceAll("[_\\-\\s]", "");
            return clean.equals("walk") || clean.equals("marche") || clean.equals("5")
                    || clean.equals("run") || clean.equals("course") || clean.equals("6")
                    || clean.equals("stand") || clean.equals("debout") || clean.equals("1");
        }
    }

    // =========================================================================
    // 4. UNIVERSAL POSE TRANSITION CONTROLLER
    // =========================================================================

    public static class PoseTransitionController {
        private PoseState currentPose = PoseLibrary.stand();
        private PoseState sourcePose = PoseLibrary.stand();
        private PoseState targetPose = PoseLibrary.stand();

        private String currentPoseName = "stand";
        private String targetPoseName = "stand";

        private double transitionDuration = 0.0;
        private double transitionElapsed = 0.0;
        private boolean isTransitioning = false;
        private Runnable completionCallback = null;

        private double cycleTime = 0.0;
        private double cycleSpeed = 4.2; // Radians per second for walk/run cycles

        public synchronized void setPose(PoseState pose) {
            this.currentPose = (pose != null) ? pose.copy() : PoseLibrary.stand();
            this.sourcePose = this.currentPose.copy();
            this.targetPose = this.currentPose.copy();
            this.isTransitioning = false;
            this.transitionElapsed = 0.0;
            this.completionCallback = null;
        }

        public synchronized void setPose(String poseName) {
            this.currentPoseName = poseName;
            this.targetPoseName = poseName;
            setPose(PoseLibrary.getPose(poseName, cycleTime));
        }

        public synchronized void transitionTo(PoseState target, double durationSeconds) {
            transitionTo(target, durationSeconds, null);
        }

        public synchronized void transitionTo(PoseState target, double durationSeconds, Runnable onComplete) {
            if (target == null)
                return;
            this.sourcePose = this.currentPose.copy();
            this.targetPose = target.copy();
            this.transitionDuration = Math.max(0.001, durationSeconds);
            this.transitionElapsed = 0.0;
            this.isTransitioning = true;
            this.completionCallback = onComplete;
        }

        public synchronized void transitionTo(String poseName, double durationSeconds) {
            transitionTo(poseName, durationSeconds, null);
        }

        public synchronized void transitionTo(String poseName, double durationSeconds, Runnable onComplete) {
            if (poseName == null)
                return;
            if (isTransitioning && poseName.equalsIgnoreCase(targetPoseName)) {
                return;
            }
            if (!isTransitioning && poseName.equalsIgnoreCase(currentPoseName)) {
                return;
            }
            this.sourcePose = this.currentPose.copy();
            this.targetPoseName = poseName;
            this.targetPose = PoseLibrary.getPose(poseName, cycleTime);
            this.transitionDuration = Math.max(0.001, durationSeconds);
            this.transitionElapsed = 0.0;
            this.isTransitioning = true;
            this.completionCallback = onComplete;
        }

        public synchronized void update(double deltaTimeSeconds) {
            if (PoseLibrary.isCyclic(targetPoseName) || PoseLibrary.isCyclic(currentPoseName)) {
                cycleTime += cycleSpeed * deltaTimeSeconds;
                if (cycleTime > Math.PI * 2000.0) {
                    cycleTime = cycleTime % (Math.PI * 2.0);
                }
            }

            if (isTransitioning) {
                transitionElapsed += deltaTimeSeconds;
                double t = Math.min(1.0, transitionElapsed / transitionDuration);

                if (PoseLibrary.isCyclic(targetPoseName)) {
                    targetPose = PoseLibrary.getPose(targetPoseName, cycleTime);
                }

                currentPose = sourcePose.interpolateSmooth(targetPose, t);

                if (t >= 1.0) {
                    isTransitioning = false;
                    currentPoseName = targetPoseName;
                    currentPose = targetPose.copy();
                    Runnable callback = this.completionCallback;
                    this.completionCallback = null;
                    if (callback != null) {
                        try {
                            callback.run();
                        } catch (Exception e) {
                            System.err.println("Transition callback error: " + e.getMessage());
                        }
                    }
                }
            } else if (PoseLibrary.isCyclic(currentPoseName)) {
                currentPose = PoseLibrary.getPose(currentPoseName, cycleTime);
            }
        }

        public synchronized PoseState getCurrentPose() {
            return currentPose.copy();
        }

        public synchronized boolean isTransitioning() {
            return isTransitioning;
        }

        public synchronized double getTransitionProgress() {
            if (!isTransitioning || transitionDuration <= 0.0)
                return 1.0;
            return Math.min(1.0, transitionElapsed / transitionDuration);
        }

        public synchronized String getCurrentPoseName() {
            return currentPoseName;
        }

        public synchronized String getTargetPoseName() {
            return targetPoseName;
        }

        public synchronized void setCycleSpeed(double speed) {
            this.cycleSpeed = speed;
        }

        public synchronized double getCycleSpeed() {
            return cycleSpeed;
        }
    }

    // =========================================================================
    // 5. CHARACTER CONTROLLER (SWEET INERTIA, COLLISION & AUTO-NAVIGATION)
    // =========================================================================

    public static class CharacterController {
        private Point3D position = new Point3D(0.0, 0.0, -0.5);
        private double yaw = 0.0; // Heading angle in radians (0 = facing +Z towards the house)
        private double moveSpeed = 1.65; // Sweet natural walk speed (units/sec)
        private double turnSpeed = Math.PI * 0.85; // Smooth turning rate (radians/sec)

        // Smooth velocity states for sweet acceleration / deceleration
        private double currentForwardSpeed = 0.0;
        private double currentStrafeSpeed = 0.0;
        private double currentTurnSpeed = 0.0;

        // Environment & Door state
        private boolean collisionEnabled = true;
        private boolean doorOpen = true;
        private double doorOpenAngle = Math.toRadians(82.0); // Target open angle

        // Autonomous Waypoint Navigation (for "enter house", "walk to garden", "sit",
        // etc.)
        private final Queue<Point3D> navWaypoints = new ArrayDeque<>();
        private Double navTargetYaw = null;
        private String navCompletionPose = null;
        private String activeActivityLabel = "Free Roam";

        public CharacterController() {
        }

        public CharacterController(Point3D position, double yaw) {
            if (position != null)
                this.position = position;
            this.yaw = yaw;
        }

        public synchronized Point3D getPosition() {
            return new Point3D(position.getX(), position.getY(), position.getZ());
        }

        public synchronized void setPosition(Point3D position) {
            if (position != null) {
                this.position = new Point3D(position.getX(), position.getY(), position.getZ());
                this.currentForwardSpeed = 0.0;
                this.currentStrafeSpeed = 0.0;
            }
        }

        public synchronized double getYaw() {
            return yaw;
        }

        public synchronized void setYaw(double yaw) {
            this.yaw = normalizeAngle(yaw);
        }

        public synchronized double getYawDegrees() {
            return Math.toDegrees(yaw);
        }

        public synchronized void setYawDegrees(double deg) {
            this.yaw = normalizeAngle(Math.toRadians(deg));
        }

        public synchronized void moveForward(double distance) {
            double dx = distance * Math.sin(yaw);
            double dz = distance * Math.cos(yaw);
            applyDisplacement(dx, dz);
        }

        public synchronized void moveBackward(double distance) {
            moveForward(-distance);
        }

        public synchronized void strafe(double distance) {
            double dx = distance * Math.cos(yaw);
            double dz = -distance * Math.sin(yaw);
            applyDisplacement(dx, dz);
        }

        public synchronized void applyDisplacement(double dx, double dz) {
            if (!collisionEnabled) {
                position = position.plus(new Point3D(dx, 0.0, dz));
                return;
            }
            // Slide smoothly along walls by testing X and Z axes independently
            double curX = position.getX();
            double curY = position.getY();
            double curZ = position.getZ();

            double nextX = curX + dx;
            if (!HouseAndGardenGeometry.isBlocked(nextX, curZ, doorOpen)) {
                curX = nextX;
            }
            double nextZ = curZ + dz;
            if (!HouseAndGardenGeometry.isBlocked(curX, nextZ, doorOpen)) {
                curZ = nextZ;
            }
            position = new Point3D(curX, curY, curZ);
        }

        /**
         * Updates character motion smoothly with inertia/damping and optional
         * autonomous navigation.
         *
         * @return current horizontal speed magnitude (units/sec)
         */
        public synchronized double updateSmoothMotion(
                double targetForwardInput,
                double targetStrafeInput,
                double targetTurnInput,
                double speedMultiplier,
                double dt,
                PoseTransitionController animator) {

            // Animate door swing smoothly
            double targetDoorAngle = doorOpen ? Math.toRadians(82.0) : 0.0;
            doorOpenAngle += (targetDoorAngle - doorOpenAngle) * Math.min(1.0, dt * 5.0);

            boolean manualInput = Math.abs(targetForwardInput) > 1e-3
                    || Math.abs(targetStrafeInput) > 1e-3
                    || Math.abs(targetTurnInput) > 1e-3;

            if (manualInput && !navWaypoints.isEmpty()) {
                cancelNavigation();
            }

            if (!navWaypoints.isEmpty()) {
                return updateAutoNavigation(dt, animator);
            } else if (navTargetYaw != null) {
                double diff = normalizeAngle(navTargetYaw - yaw);
                if (Math.abs(diff) > 0.04) {
                    double step = Math.signum(diff) * Math.min(Math.abs(diff), turnSpeed * 1.1 * dt);
                    turn(step);
                } else {
                    yaw = normalizeAngle(navTargetYaw);
                    navTargetYaw = null;
                    if (navCompletionPose != null && animator != null) {
                        animator.transitionTo(navCompletionPose, 0.65);
                        navCompletionPose = null;
                    }
                }
            }

            double desiredForward = targetForwardInput * moveSpeed * speedMultiplier;
            double desiredStrafe = targetStrafeInput * moveSpeed * 0.8 * speedMultiplier;
            double desiredTurn = targetTurnInput * turnSpeed;

            // Sweet exponential damping (gentle start and soft stop)
            double velBlend = 1.0 - Math.exp(-7.5 * dt);
            double turnBlend = 1.0 - Math.exp(-9.0 * dt);

            currentForwardSpeed += (desiredForward - currentForwardSpeed) * velBlend;
            currentStrafeSpeed += (desiredStrafe - currentStrafeSpeed) * velBlend;
            currentTurnSpeed += (desiredTurn - currentTurnSpeed) * turnBlend;

            if (Math.abs(currentForwardSpeed) < 0.01)
                currentForwardSpeed = 0.0;
            if (Math.abs(currentStrafeSpeed) < 0.01)
                currentStrafeSpeed = 0.0;
            if (Math.abs(currentTurnSpeed) < 0.005)
                currentTurnSpeed = 0.0;

            if (Math.abs(currentTurnSpeed) > 0.0) {
                turn(currentTurnSpeed * dt);
            }

            double dx = (currentForwardSpeed * Math.sin(yaw) + currentStrafeSpeed * Math.cos(yaw)) * dt;
            double dz = (currentForwardSpeed * Math.cos(yaw) - currentStrafeSpeed * Math.sin(yaw)) * dt;
            if (Math.abs(dx) > 1e-5 || Math.abs(dz) > 1e-5) {
                applyDisplacement(dx, dz);
            }

            return Math.hypot(currentForwardSpeed, currentStrafeSpeed);
        }

        private double updateAutoNavigation(double dt, PoseTransitionController animator) {
            Point3D target = navWaypoints.peek();
            if (target == null)
                return 0.0;

            double dx = target.getX() - position.getX();
            double dz = target.getZ() - position.getZ();
            double dist = Math.hypot(dx, dz);

            if (dist < 0.14) {
                position = new Point3D(target.getX(), position.getY(), target.getZ());
                navWaypoints.poll();
                if (navWaypoints.isEmpty()) {
                    currentForwardSpeed = 0.0;
                    currentStrafeSpeed = 0.0;
                    if (navTargetYaw == null && navCompletionPose != null && animator != null) {
                        animator.transitionTo(navCompletionPose, 0.65);
                        navCompletionPose = null;
                    } else if (animator != null) {
                        animator.transitionTo("stand", 0.45);
                    }
                    return 0.0;
                }
                target = navWaypoints.peek();
                dx = target.getX() - position.getX();
                dz = target.getZ() - position.getZ();
                dist = Math.hypot(dx, dz);
            }

            double desiredYaw = Math.atan2(dx, dz);
            double angleDiff = normalizeAngle(desiredYaw - yaw);

            // Smoothly steer towards waypoint
            double maxTurn = turnSpeed * 1.4 * dt;
            if (Math.abs(angleDiff) > maxTurn) {
                turn(Math.signum(angleDiff) * maxTurn);
            } else {
                yaw = desiredYaw;
            }

            // Slow down gently when turning sharply or approaching final target
            double turnFactor = Math.max(0.25, Math.cos(Math.min(Math.PI * 0.5, Math.abs(angleDiff))));
            double approachFactor = (navWaypoints.size() == 1 && dist < 0.7) ? Math.max(0.35, dist / 0.7) : 1.0;
            double desiredSpeed = moveSpeed * 0.95 * turnFactor * approachFactor;

            double blend = 1.0 - Math.exp(-6.5 * dt);
            currentForwardSpeed += (desiredSpeed - currentForwardSpeed) * blend;

            // temporarily disable wall block if passing through doorway
            if (!doorOpen && Math.abs(position.getZ() - HouseAndGardenGeometry.HOUSE_Z_MIN) < 1.2) {
                doorOpen = true;
            }
            moveForward(currentForwardSpeed * dt);
            return currentForwardSpeed;
        }

        public synchronized void cancelNavigation() {
            navWaypoints.clear();
            navTargetYaw = null;
            navCompletionPose = null;
            activeActivityLabel = "Free Roam";
        }

        public synchronized boolean isNavigating() {
            return !navWaypoints.isEmpty() || navTargetYaw != null;
        }

        public synchronized String getActiveActivityLabel() {
            return activeActivityLabel;
        }

        /**
         * Smoothly guides the character into the house through the front door.
         */
        public synchronized void walkIntoHouse() {
            navWaypoints.clear();
            doorOpen = true;
            activeActivityLabel = "Entering House";
            if (!isInsideHouse()) {
                // Align with garden path before doorway, then walk inside
                if (position.getZ() < HouseAndGardenGeometry.HOUSE_Z_MIN - 0.6 || Math.abs(position.getX()) > 0.45) {
                    navWaypoints.add(new Point3D(0.0, 0.0, 2.4));
                }
                navWaypoints.add(new Point3D(0.0, 0.0, 4.3));
            }
            navWaypoints.add(new Point3D(0.0, 0.0, 6.2));
            navTargetYaw = 0.0;
            navCompletionPose = "stand";
        }

        /**
         * Smoothly guides the character out of the house into the sunny garden.
         */
        public synchronized void walkIntoGarden() {
            navWaypoints.clear();
            doorOpen = true;
            activeActivityLabel = "Strolling in Garden";
            if (isInsideHouse()) {
                navWaypoints.add(new Point3D(0.0, 0.0, 4.3));
                navWaypoints.add(new Point3D(0.0, 0.0, 2.5));
            }
            navWaypoints.add(new Point3D(0.0, 0.0, -0.4));
            navTargetYaw = Math.PI; // Face toward garden view
            navCompletionPose = "stand";
        }

        /**
         * Walks to either the living room sofa (if inside) or garden bench (if outside)
         * and sits down.
         */
        public synchronized void walkAndSit() {
            navWaypoints.clear();
            doorOpen = true;
            if (isInsideHouse()) {
                activeActivityLabel = "Sitting on House Sofa";
                navWaypoints.add(new Point3D(0.0, 0.0, 6.2));
                navWaypoints.add(new Point3D(1.85, 0.0, 6.2));
                navTargetYaw = -Math.PI * 0.5; // Face left into living room from sofa
                navCompletionPose = "sit";
            } else if (isInsideHotel()) {
                activeActivityLabel = "Sitting in Hotel Lobby";
                navWaypoints.add(new Point3D(0.0, 0.0, -48.5));
                navWaypoints.add(new Point3D(5.2, 0.0, -49.0));
                navTargetYaw = -Math.PI * 0.5;
                navCompletionPose = "sit";
            } else {
                activeActivityLabel = "Sitting on Garden Bench";
                navWaypoints.add(new Point3D(0.0, 0.0, 0.5));
                navWaypoints.add(new Point3D(-1.95, 0.0, 0.5));
                navTargetYaw = Math.PI * 0.5; // Face right toward garden path & pond
                navCompletionPose = "sit";
            }
        }

        /**
         * Smoothly guides the character out to the Village Main Street sidewalk.
         */
        public synchronized void walkToVillage() {
            navWaypoints.clear();
            doorOpen = true;
            activeActivityLabel = "Walking to Village Sidewalk";
            if (isInsideHouse()) {
                navWaypoints.add(new Point3D(0.0, 0.0, 4.3));
                navWaypoints.add(new Point3D(0.0, 0.0, 2.0));
            } else if (position.getZ() < -10.0) {
                navWaypoints.add(new Point3D(2.8, 0.0, -43.0));
                navWaypoints.add(new Point3D(2.8, 0.0, -9.0));
            }
            navWaypoints.add(new Point3D(0.0, 0.0, -4.4));
            navWaypoints.add(new Point3D(-6.5, 0.0, -4.4));
            navTargetYaw = Math.PI;
            navCompletionPose = "stand";
        }

        /**
         * Smoothly guides the character along the sidewalk and down the long Hotel
         * Avenue
         * into the Grand Hotel lobby where people work.
         */
        public synchronized void walkToHotel() {
            navWaypoints.clear();
            doorOpen = true;
            activeActivityLabel = "Commuting to Grand Hotel";
            if (isInsideHouse()) {
                navWaypoints.add(new Point3D(0.0, 0.0, 4.3));
                navWaypoints.add(new Point3D(0.0, 0.0, 1.5));
            }
            if (position.getZ() > -4.4) {
                navWaypoints.add(new Point3D(0.0, 0.0, -4.4));
            }
            if (position.getZ() > -9.0) {
                navWaypoints.add(new Point3D(2.8, 0.0, -8.8));
            }
            if (position.getZ() > -43.0) {
                navWaypoints.add(new Point3D(2.8, 0.0, -26.0));
                navWaypoints.add(new Point3D(2.8, 0.0, -43.2));
            }
            navWaypoints.add(new Point3D(0.0, 0.0, -43.5));
            navWaypoints.add(new Point3D(0.0, 0.0, -49.5));
            navTargetYaw = Math.PI; // Face reception desk inside Grand Hotel
            navCompletionPose = "stand";
        }

        public synchronized boolean isInsideHouse() {
            return HouseAndGardenGeometry.isInsideHouse(position.getX(), position.getZ());
        }

        public synchronized boolean isInsideHotel() {
            return HouseAndGardenGeometry.isInsideHotel(position.getX(), position.getZ());
        }

        public synchronized String getCurrentZoneName() {
            return HouseAndGardenGeometry.getZoneName(position.getX(), position.getZ());
        }

        public synchronized boolean isDoorOpen() {
            return doorOpen;
        }

        public synchronized void setDoorOpen(boolean open) {
            this.doorOpen = open;
        }

        public synchronized void toggleDoor() {
            this.doorOpen = !this.doorOpen;
        }

        public synchronized double getDoorOpenAngle() {
            return doorOpenAngle;
        }

        public synchronized void turn(double angleDeltaRadians) {
            this.yaw = normalizeAngle(this.yaw + angleDeltaRadians);
        }

        public synchronized void turnLeft(double angleDeltaRadians) {
            turn(-Math.abs(angleDeltaRadians));
        }

        public synchronized void turnRight(double angleDeltaRadians) {
            turn(Math.abs(angleDeltaRadians));
        }

        public synchronized void turnDegrees(double degrees) {
            turn(Math.toRadians(degrees));
        }

        public synchronized PoseState getWorldPose(PoseState localPose) {
            if (localPose == null)
                return new PoseState();
            return localPose.transform(position, yaw);
        }

        public synchronized double getMoveSpeed() {
            return moveSpeed;
        }

        public synchronized void setMoveSpeed(double moveSpeed) {
            this.moveSpeed = moveSpeed;
        }

        public synchronized double getTurnSpeed() {
            return turnSpeed;
        }

        public synchronized void setTurnSpeed(double turnSpeed) {
            this.turnSpeed = turnSpeed;
        }

        public synchronized boolean isCollisionEnabled() {
            return collisionEnabled;
        }

        public synchronized void setCollisionEnabled(boolean collisionEnabled) {
            this.collisionEnabled = collisionEnabled;
        }

        private static double normalizeAngle(double angle) {
            while (angle > Math.PI)
                angle -= Math.PI * 2.0;
            while (angle < -Math.PI)
                angle += Math.PI * 2.0;
            return angle;
        }
    }

    // =========================================================================
    // 6. GEOMETRY BUILDER & SCENE RENDERER (HUMAN + HOUSE & GARDEN)
    // =========================================================================

    public static class HumanAppearance {
        public final ColorTexture skin;
        public final ColorTexture hair;
        public final ColorTexture shirt;
        public final ColorTexture pants;
        public final ColorTexture shoes;

        public HumanAppearance(ColorTexture skin, ColorTexture hair, ColorTexture shirt, ColorTexture pants,
                ColorTexture shoes) {
            this.skin = skin;
            this.hair = hair;
            this.shirt = shirt;
            this.pants = pants;
            this.shoes = shoes;
        }
    }

    public static class HumanBodyGeometry {
        public static final ColorTexture skinTex = new ColorTexture(Color.newCol(0.92f, 0.76f, 0.65f));
        public static final ColorTexture hairTex = new ColorTexture(Color.newCol(0.20f, 0.12f, 0.08f));
        public static final ColorTexture eyeWhiteTex = new ColorTexture(Color.newCol(0.95f, 0.95f, 0.95f));
        public static final ColorTexture irisTex = new ColorTexture(Color.newCol(0.15f, 0.35f, 0.60f));
        public static final ColorTexture shirtTex = new ColorTexture(Color.newCol(0.85f, 0.15f, 0.15f));
        public static final ColorTexture pantsTex = new ColorTexture(Color.newCol(0.12f, 0.25f, 0.45f));
        public static final ColorTexture shoeTex = new ColorTexture(Color.newCol(0.15f, 0.15f, 0.15f));

        public static final HumanAppearance DEFAULT_APPEARANCE = new HumanAppearance(
                skinTex, hairTex, shirtTex, pantsTex, shoeTex);

        public static void drawToScene(Scene scene, PoseState pose) {
            drawToScene(scene, pose, DEFAULT_APPEARANCE);
        }

        public static void drawToScene(Scene scene, PoseState pose, HumanAppearance app) {
            if (scene == null || pose == null)
                return;
            HumanAppearance a = (app != null) ? app : DEFAULT_APPEARANCE;
            ColorTexture cSkin = a.skin != null ? a.skin : skinTex;
            ColorTexture cHair = a.hair != null ? a.hair : hairTex;
            ColorTexture cShirt = a.shirt != null ? a.shirt : shirtTex;
            ColorTexture cPants = a.pants != null ? a.pants : pantsTex;
            ColorTexture cShoe = a.shoes != null ? a.shoes : shoeTex;

            Point3D head = pose.get(JointType.HEAD);
            Point3D jaw = pose.get(JointType.JAW);
            Point3D nose = pose.get(JointType.NOSE);
            Point3D neck = pose.get(JointType.NECK);

            Point3D shoulderL = pose.get(JointType.SHOULDER_L);
            Point3D shoulderR = pose.get(JointType.SHOULDER_R);
            Point3D elbowL = pose.get(JointType.ELBOW_L);
            Point3D elbowR = pose.get(JointType.ELBOW_R);
            Point3D wristL = pose.get(JointType.WRIST_L);
            Point3D wristR = pose.get(JointType.WRIST_R);
            Point3D handL = pose.get(JointType.HAND_L);
            Point3D handR = pose.get(JointType.HAND_R);

            Point3D hipL = pose.get(JointType.HIP_L);
            Point3D hipR = pose.get(JointType.HIP_R);
            Point3D kneeL = pose.get(JointType.KNEE_L);
            Point3D kneeR = pose.get(JointType.KNEE_R);
            Point3D ankleL = pose.get(JointType.ANKLE_L);
            Point3D ankleR = pose.get(JointType.ANKLE_R);
            Point3D footLStart = pose.get(JointType.FOOT_L_START);
            Point3D footLEnd = pose.get(JointType.FOOT_L_END);
            Point3D footRStart = pose.get(JointType.FOOT_R_START);
            Point3D footREnd = pose.get(JointType.FOOT_R_END);

            // Compute head orientation frame (Forward, Up, Right)
            Point3D fwd = nose.moins(head);
            Point3D up = head.moins(neck);
            if (fwd.norme() > 1e-4) {
                fwd = fwd.norme1();
            } else {
                fwd = new Point3D(0.0, 0.0, 1.0);
            }
            if (up.norme() > 1e-4) {
                up = up.norme1();
            } else {
                up = new Point3D(0.0, 1.0, 0.0);
            }
            Point3D right = up.prodVect(fwd);
            if (right.norme() > 1e-4) {
                right = right.norme1();
            } else {
                right = new Point3D(1.0, 0.0, 0.0);
            }

            // Head & Jaw & Nose
            addSphere(scene, head, 0.10, cSkin);
            addSphere(scene, jaw, 0.08, cSkin);
            addSphere(scene, nose, 0.015, cSkin);

            // Hair (oriented with head)
            addSphere(scene, head.plus(up.mult(0.08)).plus(fwd.mult(-0.02)), 0.085, cHair);
            addSphere(scene, head.plus(right.mult(-0.06)).plus(up.mult(0.04)).plus(fwd.mult(-0.05)), 0.07, cHair);
            addSphere(scene, head.plus(right.mult(0.06)).plus(up.mult(0.04)).plus(fwd.mult(-0.05)), 0.07, cHair);
            addSphere(scene, head.plus(fwd.mult(-0.08)), 0.08, cHair);

            // Eyes
            Point3D eyeL = jaw.plus(right.mult(-0.035)).plus(up.mult(0.03)).plus(fwd.mult(0.06));
            Point3D irisL = jaw.plus(right.mult(-0.035)).plus(up.mult(0.03)).plus(fwd.mult(0.072));
            Point3D eyeR = jaw.plus(right.mult(0.035)).plus(up.mult(0.03)).plus(fwd.mult(0.06));
            Point3D irisR = jaw.plus(right.mult(0.035)).plus(up.mult(0.03)).plus(fwd.mult(0.072));

            addSphere(scene, eyeL, 0.015, eyeWhiteTex);
            addSphere(scene, irisL, 0.007, irisTex);
            addSphere(scene, eyeR, 0.015, eyeWhiteTex);
            addSphere(scene, irisR, 0.007, irisTex);

            // Neck & Torso
            addCylinder(scene, head.plus(up.mult(-0.12)), neck, 0.05, cSkin);

            Point3D chestCenter = neck.plus(up.mult(-0.15));
            addSphere(scene, chestCenter, 0.18, cShirt);
            addSphere(scene, neck.plus(right.mult(-0.07)).plus(up.mult(-0.13)).plus(fwd.mult(0.11)), 0.08, cShirt);
            addSphere(scene, neck.plus(right.mult(0.07)).plus(up.mult(-0.13)).plus(fwd.mult(0.11)), 0.08, cShirt);
            addSphere(scene, shoulderL, 0.075, cShirt);
            addSphere(scene, shoulderR, 0.075, cShirt);

            Point3D pelvisCenter = hipL.plus(hipR).mult(0.5);
            Point3D bellyCenter = pelvisCenter.plus(up.mult(0.18)).plus(fwd.mult(-0.01));
            addSphere(scene, bellyCenter, 0.16, cShirt);
            addSphere(scene, pelvisCenter, 0.17, cPants);

            // Left Arm
            Point3D armDirL = elbowL.moins(shoulderL);
            Point3D armMidL = shoulderL.plus(armDirL.mult(0.4));
            addCylinder(scene, shoulderL, armMidL, 0.05, cShirt);
            addCylinder(scene, armMidL, elbowL, 0.04, cSkin);
            addSphere(scene, shoulderL.plus(armDirL.mult(0.5)), 0.045, cSkin);
            addSphere(scene, elbowL, 0.042, cSkin);
            addCylinder(scene, elbowL, wristL, 0.035, cSkin);
            addSphere(scene, handL, 0.04, cSkin);

            // Right Arm
            Point3D armDirR = elbowR.moins(shoulderR);
            Point3D armMidR = shoulderR.plus(armDirR.mult(0.4));
            addCylinder(scene, shoulderR, armMidR, 0.05, cShirt);
            addCylinder(scene, armMidR, elbowR, 0.04, cSkin);
            addSphere(scene, shoulderR.plus(armDirR.mult(0.5)), 0.045, cSkin);
            addSphere(scene, elbowR, 0.042, cSkin);
            addCylinder(scene, elbowR, wristR, 0.035, cSkin);
            addSphere(scene, handR, 0.04, cSkin);

            // Left Leg
            addCylinder(scene, hipL, kneeL, 0.085, cPants);
            addSphere(scene, kneeL, 0.065, cSkin);
            addCylinder(scene, kneeL, ankleL, 0.055, cSkin);
            addSphere(scene, kneeL.plus(ankleL.moins(kneeL).mult(0.3)).plus(fwd.mult(-0.02)), 0.065, cSkin);
            addSphere(scene, ankleL, 0.045, cSkin);

            // Right Leg
            addCylinder(scene, hipR, kneeR, 0.085, cPants);
            addSphere(scene, kneeR, 0.065, cSkin);
            addCylinder(scene, kneeR, ankleR, 0.055, cSkin);
            addSphere(scene, kneeR.plus(ankleR.moins(kneeR).mult(0.3)).plus(fwd.mult(-0.02)), 0.065, cSkin);
            addSphere(scene, ankleR, 0.045, cSkin);

            // Shoes
            addCylinder(scene, footLStart, footLEnd, 0.05, cShoe);
            addCylinder(scene, footRStart, footREnd, 0.05, cShoe);
        }

        private static void addSphere(Scene s, Point3D pos, double radius, ColorTexture tex) {
            Sphere sphere = new Sphere(pos, radius);
            sphere.setIncrU(0.1);
            sphere.setIncrV(0.1);
            sphere.texture(tex);
            s.add(sphere);
        }

        private static void addCylinder(Scene s, Point3D start, Point3D end, double radius, ColorTexture tex) {
            Cylinder cylinder = new Cylinder(start, end, radius);
            cylinder.setIncrU(0.1);
            cylinder.setIncrV(0.1);
            cylinder.texture(tex);
            s.add(cylinder);
        }
    }

    // =========================================================================
    // 6B. HOUSE & GARDEN 3D ENVIRONMENT BUILDER
    // =========================================================================

    public static class HouseAndGardenGeometry {
        // House spatial bounds
        public static final double HOUSE_X_MIN = -3.8;
        public static final double HOUSE_X_MAX = 3.8;
        public static final double HOUSE_Z_MIN = 3.5;
        public static final double HOUSE_Z_MAX = 9.8;
        public static final double WALL_HEIGHT = 2.6;
        public static final double ROOF_PEAK_Y = 3.85;
        public static final double DOOR_HALF_WIDTH = 0.65;
        public static final double DOOR_HEIGHT = 2.15;

        // Palette textures
        public static final ColorTexture skyTex = new ColorTexture(Color.newCol(0.55f, 0.78f, 0.96f));
        public static final ColorTexture grassTex = new ColorTexture(Color.newCol(0.28f, 0.58f, 0.24f));
        public static final ColorTexture grassBorderTex = new ColorTexture(Color.newCol(0.23f, 0.50f, 0.20f));
        public static final ColorTexture pathStoneTex = new ColorTexture(Color.newCol(0.68f, 0.66f, 0.62f));
        public static final ColorTexture steppingStoneTex = new ColorTexture(Color.newCol(0.76f, 0.74f, 0.70f));

        public static final ColorTexture wallExtTex = new ColorTexture(Color.newCol(0.94f, 0.89f, 0.78f));
        public static final ColorTexture wallBaseTex = new ColorTexture(Color.newCol(0.55f, 0.50f, 0.45f));
        public static final ColorTexture roofTex = new ColorTexture(Color.newCol(0.72f, 0.26f, 0.18f));
        public static final ColorTexture gableTex = new ColorTexture(Color.newCol(0.88f, 0.82f, 0.70f));
        public static final ColorTexture chimneyTex = new ColorTexture(Color.newCol(0.58f, 0.24f, 0.20f));

        public static final ColorTexture floorWoodTex = new ColorTexture(Color.newCol(0.62f, 0.43f, 0.26f));
        public static final ColorTexture porchTex = new ColorTexture(Color.newCol(0.60f, 0.56f, 0.52f));
        public static final ColorTexture matTex = new ColorTexture(Color.newCol(0.52f, 0.22f, 0.16f));
        public static final ColorTexture rugTex = new ColorTexture(Color.newCol(0.22f, 0.42f, 0.58f));

        public static final ColorTexture woodDarkTex = new ColorTexture(Color.newCol(0.38f, 0.24f, 0.13f));
        public static final ColorTexture woodWarmTex = new ColorTexture(Color.newCol(0.54f, 0.35f, 0.18f));
        public static final ColorTexture doorBrassTex = new ColorTexture(Color.newCol(0.90f, 0.75f, 0.20f));
        public static final ColorTexture fenceTex = new ColorTexture(Color.newCol(0.85f, 0.82f, 0.75f));

        public static final ColorTexture trunkTex = new ColorTexture(Color.newCol(0.42f, 0.26f, 0.14f));
        public static final ColorTexture leavesDarkTex = new ColorTexture(Color.newCol(0.16f, 0.46f, 0.18f));
        public static final ColorTexture leavesBrightTex = new ColorTexture(Color.newCol(0.24f, 0.62f, 0.24f));
        public static final ColorTexture flowerRedTex = new ColorTexture(Color.newCol(0.92f, 0.20f, 0.25f));
        public static final ColorTexture flowerYellowTex = new ColorTexture(Color.newCol(0.96f, 0.82f, 0.15f));
        public static final ColorTexture flowerPinkTex = new ColorTexture(Color.newCol(0.94f, 0.45f, 0.72f));
        public static final ColorTexture pondWaterTex = new ColorTexture(Color.newCol(0.22f, 0.58f, 0.82f));

        public static final ColorTexture sofaTex = new ColorTexture(Color.newCol(0.25f, 0.48f, 0.42f));
        public static final ColorTexture bedSheetTex = new ColorTexture(Color.newCol(0.88f, 0.35f, 0.38f));
        public static final ColorTexture pillowTex = new ColorTexture(Color.newCol(0.96f, 0.96f, 0.98f));

        // Village Roads, Sidewalks, Houses, Cars & Grand Hotel Textures
        public static final ColorTexture asphaltTex = new ColorTexture(Color.newCol(0.22f, 0.23f, 0.26f));
        public static final ColorTexture roadLineTex = new ColorTexture(Color.newCol(0.95f, 0.95f, 0.92f));
        public static final ColorTexture roadYellowTex = new ColorTexture(Color.newCol(0.95f, 0.78f, 0.18f));
        public static final ColorTexture sidewalkTex = new ColorTexture(Color.newCol(0.75f, 0.75f, 0.73f));
        public static final ColorTexture curbTex = new ColorTexture(Color.newCol(0.58f, 0.58f, 0.56f));
        public static final ColorTexture lampPostTex = new ColorTexture(Color.newCol(0.18f, 0.20f, 0.22f));
        public static final ColorTexture lampGlowTex = new ColorTexture(Color.newCol(1.00f, 0.94f, 0.68f));

        // Neighboring cottage & Grand Hotel palette
        public static final ColorTexture cottagePeachTex = new ColorTexture(Color.newCol(0.95f, 0.80f, 0.68f));
        public static final ColorTexture cottageSageTex = new ColorTexture(Color.newCol(0.78f, 0.88f, 0.78f));
        public static final ColorTexture cottageOchreTex = new ColorTexture(Color.newCol(0.94f, 0.85f, 0.62f));
        public static final ColorTexture cottageCreamTex = new ColorTexture(Color.newCol(0.96f, 0.93f, 0.84f));
        public static final ColorTexture roofSlateTex = new ColorTexture(Color.newCol(0.28f, 0.36f, 0.48f));
        public static final ColorTexture roofBrownTex = new ColorTexture(Color.newCol(0.45f, 0.26f, 0.16f));
        public static final ColorTexture roofBurgundyTex = new ColorTexture(Color.newCol(0.58f, 0.16f, 0.22f));

        // Grand Hotel constants & palette
        public static final double HOTEL_X_MIN = -9.0;
        public static final double HOTEL_X_MAX = 9.0;
        public static final double HOTEL_Z_FRONT = -44.5; // Front facade facing +Z toward the avenue
        public static final double HOTEL_Z_BACK = -55.0;
        public static final double HOTEL_HEIGHT = 6.0;
        public static final double HOTEL_DOOR_HALF_W = 1.25;

        public static final ColorTexture hotelFacadeTex = new ColorTexture(Color.newCol(0.93f, 0.90f, 0.84f));
        public static final ColorTexture hotelTrimTex = new ColorTexture(Color.newCol(0.76f, 0.68f, 0.54f));
        public static final ColorTexture hotelRoofTex = new ColorTexture(Color.newCol(0.24f, 0.30f, 0.38f));
        public static final ColorTexture hotelCarpetTex = new ColorTexture(Color.newCol(0.72f, 0.12f, 0.16f));
        public static final ColorTexture hotelFloorTex = new ColorTexture(Color.newCol(0.86f, 0.84f, 0.80f));
        public static final ColorTexture hotelGlassTex = new ColorTexture(Color.newCol(0.52f, 0.76f, 0.92f));
        public static final ColorTexture hotelGoldTex = new ColorTexture(Color.newCol(0.92f, 0.76f, 0.22f));
        public static final ColorTexture monitorDarkTex = new ColorTexture(Color.newCol(0.14f, 0.16f, 0.20f));
        public static final ColorTexture monitorScreenTex = new ColorTexture(Color.newCol(0.30f, 0.72f, 0.95f));

        public static boolean isInsideHouse(double x, double z) {
            return x > HOUSE_X_MIN + 0.15 && x < HOUSE_X_MAX - 0.15
                    && z > HOUSE_Z_MIN + 0.10 && z < HOUSE_Z_MAX - 0.15;
        }

        public static boolean isInsideHotel(double x, double z) {
            return x > HOTEL_X_MIN + 0.20 && x < HOTEL_X_MAX - 0.20
                    && z < HOTEL_Z_FRONT - 0.10 && z > HOTEL_Z_BACK + 0.20;
        }

        public static String getZoneName(double x, double z) {
            if (isInsideHouse(x, z)) {
                return "Inside House";
            }
            if (isInsideHotel(x, z)) {
                return "Grand Hotel Lobby (Workplace)";
            }
            if (Math.abs(x) <= 3.0 && z <= -41.5 && z >= HOTEL_Z_FRONT - 0.2) {
                return "Grand Hotel Forecourt";
            }
            if (Math.abs(x) <= 1.3 && z >= 2.3 && z <= HOUSE_Z_MIN + 0.2) {
                return "Front Porch / Doorway";
            }
            if (Math.abs(x) <= 0.9 && z >= -3.9 && z < 2.3) {
                return "Garden Path";
            }
            if (z >= -5.0 && z <= -3.9 || (z >= -9.3 && z <= -8.2 && Math.abs(x) >= 2.2)) {
                return "Village Sidewalk";
            }
            if (z > -8.2 && z < -5.0) {
                return "Village Main Street";
            }
            if (z < -9.3 && z > HOTEL_Z_FRONT) {
                if (Math.abs(x) >= 2.2 && Math.abs(x) <= 3.6) {
                    return "Hotel Avenue Sidewalk";
                }
                if (Math.abs(x) < 2.2) {
                    return "Grand Hotel Avenue";
                }
            }
            return "Village & Garden";
        }

        /**
         * Collision check against house walls, village cottages, and Grand Hotel walls.
         */
        public static boolean isBlocked(double x, double z, boolean doorOpen) {
            double r = 0.26; // Character collision radius

            // Expanded Village & Hotel World outer boundary
            if (x < -27.5 || x > 27.5 || z < HOTEL_Z_BACK + 0.3 || z > 12.5) {
                return true;
            }

            // Main House Front Wall (Z = HOUSE_Z_MIN = 3.5) with doorway at X in [-0.65,
            // 0.65]
            if (Math.abs(z - HOUSE_Z_MIN) < r && x >= HOUSE_X_MIN - r && x <= HOUSE_X_MAX + r) {
                boolean inDoorway = Math.abs(x) < (DOOR_HALF_WIDTH - 0.15);
                if (!inDoorway || !doorOpen) {
                    return true;
                }
            }

            // Main House Back Wall (Z = HOUSE_Z_MAX = 9.8) with back doorway at X in
            // [-0.65, 0.65]
            if (Math.abs(z - HOUSE_Z_MAX) < r && x >= HOUSE_X_MIN - r && x <= HOUSE_X_MAX + r) {
                boolean inBackDoorway = Math.abs(x) < (DOOR_HALF_WIDTH - 0.15);
                if (!inBackDoorway) {
                    return true;
                }
            }

            // Main House Left & Right Walls
            if (Math.abs(x - HOUSE_X_MIN) < r && z >= HOUSE_Z_MIN - r && z <= HOUSE_Z_MAX + r) {
                return true;
            }
            if (Math.abs(x - HOUSE_X_MAX) < r && z >= HOUSE_Z_MIN - r && z <= HOUSE_Z_MAX + r) {
                return true;
            }

            // Dining table obstacle inside main house (left side)
            if (x > -2.85 && x < -1.55 && z > 5.55 && z < 6.85) {
                return true;
            }

            // Neighboring Village Cottages (solid exterior footprints)
            // West Cottage 1: X in [-13.6, -7.8], Z in [3.5, 9.0]
            if (x > -13.6 - r && x < -7.8 + r && z > 3.5 - r && z < 9.0 + r) {
                return true;
            }
            // East Cottage 2: X in [7.8, 13.6], Z in [3.5, 9.0]
            if (x > 7.8 - r && x < 13.6 + r && z > 3.5 - r && z < 9.0 + r) {
                return true;
            }
            // South-West Cottage 3: X in [-13.6, -7.8], Z in [-16.0, -10.8]
            if (x > -13.6 - r && x < -7.8 + r && z > -16.0 - r && z < -10.8 + r) {
                return true;
            }
            // South-East Bakery House 4: X in [7.8, 13.6], Z in [-16.0, -10.8]
            if (x > 7.8 - r && x < 13.6 + r && z > -16.0 - r && z < -10.8 + r) {
                return true;
            }

            // Grand Hotel Front Wall (Z = HOTEL_Z_FRONT = -44.5) with wide double entrance
            // at X in [-1.25, 1.25]
            if (Math.abs(z - HOTEL_Z_FRONT) < r && x >= HOTEL_X_MIN - r && x <= HOTEL_X_MAX + r) {
                boolean inHotelDoor = Math.abs(x) < (HOTEL_DOOR_HALF_W - 0.15);
                if (!inHotelDoor) {
                    return true;
                }
            }
            // Grand Hotel Back & Side Walls
            if (Math.abs(z - HOTEL_Z_BACK) < r && x >= HOTEL_X_MIN - r && x <= HOTEL_X_MAX + r) {
                return true;
            }
            if (Math.abs(x - HOTEL_X_MIN) < r && z >= HOTEL_Z_BACK - r && z <= HOTEL_Z_FRONT + r) {
                return true;
            }
            if (Math.abs(x - HOTEL_X_MAX) < r && z >= HOTEL_Z_BACK - r && z <= HOTEL_Z_FRONT + r) {
                return true;
            }
            // Grand Hotel Reception Desk obstacle (X in [-2.4, 2.4], Z in [-52.0, -51.0])
            if (x > -2.5 && x < 2.5 && z > -52.1 && z < -50.9) {
                return true;
            }

            return false;
        }

        public static void drawToScene(Scene scene) {
            drawToScene(scene, Math.toRadians(82.0), true);
        }

        public static void drawToScene(Scene scene, double doorOpenAngleRadians, boolean drawRoof) {
            if (scene == null)
                return;
            scene.texture(skyTex);

            // 1. Garden Lawn & Paths
            drawGardenGround(scene);

            // 2. Village Roads, Sidewalks, Streetlamps & Long Avenue to the Grand Hotel
            drawVillageRoadsAndSidewalks(scene);

            // 3. Garden Trees, Bushes, Flower Beds, Bench, Pond & Fence
            drawGardenProps(scene);

            // 4. Main House Floor, Porch, Walls, Windows & Animated Door
            drawHouseStructure(scene, doorOpenAngleRadians, drawRoof);

            // 5. Main House Interior Furniture (Table, Chairs, Sofa, Rug, Bed)
            drawHouseFurniture(scene);

            // 6. Neighboring Village Houses along the Village Main Street
            drawVillageHouses(scene, drawRoof);

            // 7. The Grand Hotel & Workplace Lobby at the end of the Hotel Avenue
            drawGrandHotel(scene, drawRoof);

            // 8. Living Village Population (NPC Villagers & Hotel Workers) and Road Traffic
            // (Cars)
            VillagePopulationAndTraffic.INSTANCE.drawToScene(scene);
        }

        private static void drawGardenGround(Scene scene) {
            // Tiled lawn quads for crisp perspective and frustum clipping
            double[] xs = { -10.0, -4.0, 4.0, 10.0 };
            double[] zs = { -8.0, -2.0, 3.5, 10.0, 13.0 };
            for (int i = 0; i < xs.length - 1; i++) {
                for (int j = 0; j < zs.length - 1; j++) {
                    ColorTexture tex = ((i + j) % 2 == 0) ? grassTex : grassBorderTex;
                    addQuad(scene,
                            new Point3D(xs[i], 0.0, zs[j]),
                            new Point3D(xs[i + 1], 0.0, zs[j]),
                            new Point3D(xs[i + 1], 0.0, zs[j + 1]),
                            new Point3D(xs[i], 0.0, zs[j + 1]),
                            tex, 0.5);
                }
            }

            // Stone Garden Path leading from front gate (Z = -4.0) to Front Porch (Z = 2.7)
            addQuad(scene,
                    new Point3D(-0.70, 0.012, -4.0),
                    new Point3D(0.70, 0.012, -4.0),
                    new Point3D(0.70, 0.012, 2.7),
                    new Point3D(-0.70, 0.012, 2.7),
                    pathStoneTex, 0.5);

            // Decorative stepping stones along the path
            for (double z = -3.5; z <= 2.1; z += 0.8) {
                addQuad(scene,
                        new Point3D(-0.48, 0.018, z),
                        new Point3D(0.48, 0.018, z),
                        new Point3D(0.48, 0.018, z + 0.52),
                        new Point3D(-0.48, 0.018, z + 0.52),
                        steppingStoneTex, 1.0);
            }

            // Front Porch platform
            addQuad(scene,
                    new Point3D(-1.35, 0.022, 2.65),
                    new Point3D(1.35, 0.022, 2.65),
                    new Point3D(1.35, 0.022, HOUSE_Z_MIN),
                    new Point3D(-1.35, 0.022, HOUSE_Z_MIN),
                    porchTex, 1.0);
        }

        private static void drawGardenProps(Scene scene) {
            // Trees around the garden
            drawTree(scene, -4.8, -1.8, 2.3, 0.95);
            drawTree(scene, 4.8, -1.6, 2.4, 1.00);
            drawTree(scene, -5.6, 2.4, 2.6, 1.10);
            drawTree(scene, 5.6, 2.6, 2.5, 1.05);
            drawTree(scene, -5.2, 10.6, 2.5, 1.00);
            drawTree(scene, 5.2, 10.6, 2.5, 1.00);

            // Flower beds along the garden path and in front of the house windows
            drawFlowerBush(scene, -1.15, -1.5, flowerRedTex);
            drawFlowerBush(scene, 1.15, -1.5, flowerYellowTex);
            drawFlowerBush(scene, -1.15, 1.0, flowerPinkTex);
            drawFlowerBush(scene, 1.15, 1.0, flowerRedTex);

            // Under front windows
            drawFlowerBush(scene, -2.1, 3.05, flowerYellowTex);
            drawFlowerBush(scene, -2.7, 3.05, flowerPinkTex);
            drawFlowerBush(scene, 2.1, 3.05, flowerRedTex);
            drawFlowerBush(scene, 2.7, 3.05, flowerYellowTex);

            // Garden Bench on the left lawn (X = -2.35, Z = 0.5) facing +X toward the path
            drawGardenBench(scene, -2.35, 0.5);

            // Decorative Garden Pond on the right lawn (X = 2.5, Z = 0.5)
            drawGardenPond(scene, 2.5, 0.5);

            // Low wooden garden fence along front (Z = -4.0) with open gate at X in [-1.0,
            // 1.0]
            drawFenceSegment(scene, -6.0, -4.0, -1.0, -4.0, 5);
            drawFenceSegment(scene, 1.0, -4.0, 6.0, -4.0, 5);
        }

        private static void drawTree(Scene scene, double x, double z, double trunkHeight, double canopyScale) {
            addCylinder(scene,
                    new Point3D(x, 0.0, z),
                    new Point3D(x, trunkHeight * 0.72, z),
                    0.16 * canopyScale, trunkTex);
            addSphere(scene, new Point3D(x, trunkHeight, z), 0.72 * canopyScale, leavesDarkTex);
            addSphere(scene, new Point3D(x - 0.35 * canopyScale, trunkHeight - 0.15, z + 0.25 * canopyScale),
                    0.52 * canopyScale, leavesBrightTex);
            addSphere(scene, new Point3D(x + 0.35 * canopyScale, trunkHeight - 0.12, z - 0.20 * canopyScale),
                    0.52 * canopyScale, leavesBrightTex);
            addSphere(scene, new Point3D(x, trunkHeight + 0.45 * canopyScale, z), 0.48 * canopyScale, leavesBrightTex);
        }

        private static void drawFlowerBush(Scene scene, double x, double z, ColorTexture blossomTex) {
            addSphere(scene, new Point3D(x, 0.18, z), 0.24, leavesDarkTex);
            addSphere(scene, new Point3D(x - 0.12, 0.15, z + 0.08), 0.18, leavesBrightTex);
            addSphere(scene, new Point3D(x + 0.12, 0.15, z - 0.06), 0.18, leavesBrightTex);
            // Blossoms
            addSphere(scene, new Point3D(x, 0.36, z + 0.04), 0.065, blossomTex);
            addSphere(scene, new Point3D(x - 0.11, 0.30, z - 0.05), 0.055, blossomTex);
            addSphere(scene, new Point3D(x + 0.11, 0.31, z + 0.06), 0.055, blossomTex);
        }

        private static void drawGardenBench(Scene scene, double cx, double cz) {
            double seatY = 0.44;
            double halfLen = 0.65;
            double halfDepth = 0.22;
            // Seat plank
            addQuad(scene,
                    new Point3D(cx - halfDepth, seatY, cz - halfLen),
                    new Point3D(cx + halfDepth, seatY, cz - halfLen),
                    new Point3D(cx + halfDepth, seatY, cz + halfLen),
                    new Point3D(cx - halfDepth, seatY, cz + halfLen),
                    woodWarmTex, 1.0);
            // Backrest plank (on the -X side so sitter faces +X toward garden path)
            addQuad(scene,
                    new Point3D(cx - halfDepth, seatY, cz - halfLen),
                    new Point3D(cx - halfDepth, seatY + 0.42, cz - halfLen),
                    new Point3D(cx - halfDepth, seatY + 0.42, cz + halfLen),
                    new Point3D(cx - halfDepth, seatY, cz + halfLen),
                    woodDarkTex, 1.0);
            // 4 legs
            addCylinder(scene, new Point3D(cx - 0.18, 0.0, cz - 0.55), new Point3D(cx - 0.18, seatY + 0.42, cz - 0.55),
                    0.04, woodDarkTex);
            addCylinder(scene, new Point3D(cx - 0.18, 0.0, cz + 0.55), new Point3D(cx - 0.18, seatY + 0.42, cz + 0.55),
                    0.04, woodDarkTex);
            addCylinder(scene, new Point3D(cx + 0.18, 0.0, cz - 0.55), new Point3D(cx + 0.18, seatY, cz - 0.55), 0.04,
                    woodDarkTex);
            addCylinder(scene, new Point3D(cx + 0.18, 0.0, cz + 0.55), new Point3D(cx + 0.18, seatY, cz + 0.55), 0.04,
                    woodDarkTex);
        }

        private static void drawGardenPond(Scene scene, double cx, double cz) {
            double rx = 0.85;
            double rz = 0.65;
            addQuad(scene,
                    new Point3D(cx - rx, 0.02, cz - rz),
                    new Point3D(cx + rx, 0.02, cz - rz),
                    new Point3D(cx + rx, 0.02, cz + rz),
                    new Point3D(cx - rx, 0.02, cz + rz),
                    pondWaterTex, 1.0);
            // Border stones around pond
            for (int i = 0; i < 12; i++) {
                double ang = (Math.PI * 2.0 * i) / 12.0;
                double sx = cx + Math.cos(ang) * (rx + 0.08);
                double sz = cz + Math.sin(ang) * (rz + 0.08);
                addSphere(scene, new Point3D(sx, 0.06, sz), 0.14, pathStoneTex);
            }
        }

        private static void drawFenceSegment(Scene scene, double x1, double z1, double x2, double z2, int posts) {
            for (int i = 0; i <= posts; i++) {
                double t = (double) i / posts;
                double px = x1 + (x2 - x1) * t;
                double pz = z1 + (z2 - z1) * t;
                addCylinder(scene, new Point3D(px, 0.0, pz), new Point3D(px, 0.72, pz), 0.045, fenceTex);
                addSphere(scene, new Point3D(px, 0.75, pz), 0.055, fenceTex);
            }
            addCylinder(scene, new Point3D(x1, 0.28, z1), new Point3D(x2, 0.28, z2), 0.028, fenceTex);
            addCylinder(scene, new Point3D(x1, 0.56, z1), new Point3D(x2, 0.56, z2), 0.028, fenceTex);
        }

        private static void drawHouseStructure(Scene scene, double doorOpenAngle, boolean drawRoof) {
            // Interior Hardwood Floor
            addQuad(scene,
                    new Point3D(HOUSE_X_MIN, 0.02, HOUSE_Z_MIN),
                    new Point3D(HOUSE_X_MAX, 0.02, HOUSE_Z_MIN),
                    new Point3D(HOUSE_X_MAX, 0.02, HOUSE_Z_MAX),
                    new Point3D(HOUSE_X_MIN, 0.02, HOUSE_Z_MAX),
                    floorWoodTex, 0.5);

            // Entrance Welcome Mat
            addQuad(scene,
                    new Point3D(-0.55, 0.03, HOUSE_Z_MIN + 0.08),
                    new Point3D(0.55, 0.03, HOUSE_Z_MIN + 0.08),
                    new Point3D(0.55, 0.03, HOUSE_Z_MIN + 0.78),
                    new Point3D(-0.55, 0.03, HOUSE_Z_MIN + 0.78),
                    matTex, 1.0);

            // ---- FRONT WALL (Z = HOUSE_Z_MIN = 3.5) ----
            // Left of left window (-3.8 to -2.8)
            addWallZ(scene, HOUSE_X_MIN, -2.8, 0.0, WALL_HEIGHT, HOUSE_Z_MIN, wallExtTex);
            // Below & above left window (-2.8 to -1.4, window Y in [0.85, 1.85])
            addWallZ(scene, -2.8, -1.4, 0.0, 0.85, HOUSE_Z_MIN, wallExtTex);
            addWallZ(scene, -2.8, -1.4, 1.85, WALL_HEIGHT, HOUSE_Z_MIN, wallExtTex);
            drawWindowFrameZ(scene, -2.8, -1.4, 0.85, 1.85, HOUSE_Z_MIN);
            // Between left window and doorway (-1.4 to -0.65)
            addWallZ(scene, -1.4, -DOOR_HALF_WIDTH, 0.0, WALL_HEIGHT, HOUSE_Z_MIN, wallExtTex);
            // Above front doorway (-0.65 to 0.65, Y in [2.15, 2.6])
            addWallZ(scene, -DOOR_HALF_WIDTH, DOOR_HALF_WIDTH, DOOR_HEIGHT, WALL_HEIGHT, HOUSE_Z_MIN, wallExtTex);
            // Between doorway and right window (0.65 to 1.4)
            addWallZ(scene, DOOR_HALF_WIDTH, 1.4, 0.0, WALL_HEIGHT, HOUSE_Z_MIN, wallExtTex);
            // Below & above right window (1.4 to 2.8, window Y in [0.85, 1.85])
            addWallZ(scene, 1.4, 2.8, 0.0, 0.85, HOUSE_Z_MIN, wallExtTex);
            addWallZ(scene, 1.4, 2.8, 1.85, WALL_HEIGHT, HOUSE_Z_MIN, wallExtTex);
            drawWindowFrameZ(scene, 1.4, 2.8, 0.85, 1.85, HOUSE_Z_MIN);
            // Right of right window (2.8 to 3.8)
            addWallZ(scene, 2.8, HOUSE_X_MAX, 0.0, WALL_HEIGHT, HOUSE_Z_MIN, wallExtTex);

            // Front Door Frame & Swinging Wooden Door (hinged at X = -0.65, Z = 3.5)
            addCylinder(scene, new Point3D(-DOOR_HALF_WIDTH, 0.0, HOUSE_Z_MIN),
                    new Point3D(-DOOR_HALF_WIDTH, DOOR_HEIGHT, HOUSE_Z_MIN), 0.045, woodDarkTex);
            addCylinder(scene, new Point3D(DOOR_HALF_WIDTH, 0.0, HOUSE_Z_MIN),
                    new Point3D(DOOR_HALF_WIDTH, DOOR_HEIGHT, HOUSE_Z_MIN), 0.045, woodDarkTex);
            addCylinder(scene, new Point3D(-DOOR_HALF_WIDTH, DOOR_HEIGHT, HOUSE_Z_MIN),
                    new Point3D(DOOR_HALF_WIDTH, DOOR_HEIGHT, HOUSE_Z_MIN), 0.045, woodDarkTex);

            double doorWidth = DOOR_HALF_WIDTH * 2.0 - 0.04;
            double doorEndX = -DOOR_HALF_WIDTH + doorWidth * Math.cos(doorOpenAngle);
            double doorEndZ = HOUSE_Z_MIN + doorWidth * Math.sin(doorOpenAngle);
            addQuad(scene,
                    new Point3D(-DOOR_HALF_WIDTH, 0.02, HOUSE_Z_MIN),
                    new Point3D(doorEndX, 0.02, doorEndZ),
                    new Point3D(doorEndX, DOOR_HEIGHT - 0.03, doorEndZ),
                    new Point3D(-DOOR_HALF_WIDTH, DOOR_HEIGHT - 0.03, HOUSE_Z_MIN),
                    woodWarmTex, 1.0);
            // Brass doorknob
            double knobX = -DOOR_HALF_WIDTH + (doorWidth * 0.86) * Math.cos(doorOpenAngle);
            double knobZ = HOUSE_Z_MIN + (doorWidth * 0.86) * Math.sin(doorOpenAngle);
            addSphere(scene, new Point3D(knobX, 1.02, knobZ), 0.035, doorBrassTex);

            // ---- BACK WALL (Z = HOUSE_Z_MAX = 9.8) ----
            addWallZ(scene, HOUSE_X_MIN, -2.6, 0.0, WALL_HEIGHT, HOUSE_Z_MAX, wallExtTex);
            addWallZ(scene, -2.6, -1.3, 0.0, 0.85, HOUSE_Z_MAX, wallExtTex);
            addWallZ(scene, -2.6, -1.3, 1.85, WALL_HEIGHT, HOUSE_Z_MAX, wallExtTex);
            drawWindowFrameZ(scene, -2.6, -1.3, 0.85, 1.85, HOUSE_Z_MAX);
            addWallZ(scene, -1.3, -DOOR_HALF_WIDTH, 0.0, WALL_HEIGHT, HOUSE_Z_MAX, wallExtTex);
            addWallZ(scene, -DOOR_HALF_WIDTH, DOOR_HALF_WIDTH, DOOR_HEIGHT, WALL_HEIGHT, HOUSE_Z_MAX, wallExtTex);
            addWallZ(scene, DOOR_HALF_WIDTH, 1.3, 0.0, WALL_HEIGHT, HOUSE_Z_MAX, wallExtTex);
            addWallZ(scene, 1.3, 2.6, 0.0, 0.85, HOUSE_Z_MAX, wallExtTex);
            addWallZ(scene, 1.3, 2.6, 1.85, WALL_HEIGHT, HOUSE_Z_MAX, wallExtTex);
            drawWindowFrameZ(scene, 1.3, 2.6, 0.85, 1.85, HOUSE_Z_MAX);
            addWallZ(scene, 2.6, HOUSE_X_MAX, 0.0, WALL_HEIGHT, HOUSE_Z_MAX, wallExtTex);

            // ---- LEFT WALL (X = HOUSE_X_MIN = -3.8) with side window ----
            addWallX(scene, HOUSE_X_MIN, HOUSE_Z_MIN, 5.5, 0.0, WALL_HEIGHT, wallExtTex);
            addWallX(scene, HOUSE_X_MIN, 5.5, 7.6, 0.0, 0.85, wallExtTex);
            addWallX(scene, HOUSE_X_MIN, 5.5, 7.6, 1.85, WALL_HEIGHT, wallExtTex);
            drawWindowFrameX(scene, HOUSE_X_MIN, 5.5, 7.6, 0.85, 1.85);
            addWallX(scene, HOUSE_X_MIN, 7.6, HOUSE_Z_MAX, 0.0, WALL_HEIGHT, wallExtTex);

            // ---- RIGHT WALL (X = HOUSE_X_MAX = 3.8) with side window ----
            addWallX(scene, HOUSE_X_MAX, HOUSE_Z_MIN, 5.5, 0.0, WALL_HEIGHT, wallExtTex);
            addWallX(scene, HOUSE_X_MAX, 5.5, 7.6, 0.0, 0.85, wallExtTex);
            addWallX(scene, HOUSE_X_MAX, 5.5, 7.6, 1.85, WALL_HEIGHT, wallExtTex);
            drawWindowFrameX(scene, HOUSE_X_MAX, 5.5, 7.6, 0.85, 1.85);
            addWallX(scene, HOUSE_X_MAX, 7.6, HOUSE_Z_MAX, 0.0, WALL_HEIGHT, wallExtTex);

            // Corner pillars for crisp architectural definition
            addCylinder(scene, new Point3D(HOUSE_X_MIN, 0.0, HOUSE_Z_MIN),
                    new Point3D(HOUSE_X_MIN, WALL_HEIGHT, HOUSE_Z_MIN), 0.06, wallBaseTex);
            addCylinder(scene, new Point3D(HOUSE_X_MAX, 0.0, HOUSE_Z_MIN),
                    new Point3D(HOUSE_X_MAX, WALL_HEIGHT, HOUSE_Z_MIN), 0.06, wallBaseTex);
            addCylinder(scene, new Point3D(HOUSE_X_MIN, 0.0, HOUSE_Z_MAX),
                    new Point3D(HOUSE_X_MIN, WALL_HEIGHT, HOUSE_Z_MAX), 0.06, wallBaseTex);
            addCylinder(scene, new Point3D(HOUSE_X_MAX, 0.0, HOUSE_Z_MAX),
                    new Point3D(HOUSE_X_MAX, WALL_HEIGHT, HOUSE_Z_MAX), 0.06, wallBaseTex);

            // ---- PITCHED ROOF & GABLES ----
            if (drawRoof) {
                double eaveX = 0.28;
                double eaveZ = 0.28;
                // Left roof slope
                addQuad(scene,
                        new Point3D(HOUSE_X_MIN - eaveX, WALL_HEIGHT - 0.05, HOUSE_Z_MIN - eaveZ),
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MIN - eaveZ),
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MAX + eaveZ),
                        new Point3D(HOUSE_X_MIN - eaveX, WALL_HEIGHT - 0.05, HOUSE_Z_MAX + eaveZ),
                        roofTex, 0.5);
                // Right roof slope
                addQuad(scene,
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MIN - eaveZ),
                        new Point3D(HOUSE_X_MAX + eaveX, WALL_HEIGHT - 0.05, HOUSE_Z_MIN - eaveZ),
                        new Point3D(HOUSE_X_MAX + eaveX, WALL_HEIGHT - 0.05, HOUSE_Z_MAX + eaveZ),
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MAX + eaveZ),
                        roofTex, 0.5);
                // Front & Back Gables (triangular quads)
                addQuad(scene,
                        new Point3D(HOUSE_X_MIN, WALL_HEIGHT, HOUSE_Z_MIN),
                        new Point3D(HOUSE_X_MAX, WALL_HEIGHT, HOUSE_Z_MIN),
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MIN),
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MIN),
                        gableTex, 1.0);
                addQuad(scene,
                        new Point3D(HOUSE_X_MIN, WALL_HEIGHT, HOUSE_Z_MAX),
                        new Point3D(HOUSE_X_MAX, WALL_HEIGHT, HOUSE_Z_MAX),
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MAX),
                        new Point3D(0.0, ROOF_PEAK_Y, HOUSE_Z_MAX),
                        gableTex, 1.0);
                // Chimney
                addCylinder(scene, new Point3D(2.1, WALL_HEIGHT + 0.3, 7.8), new Point3D(2.1, ROOF_PEAK_Y + 0.45, 7.8),
                        0.24, chimneyTex);
            }
        }

        private static void drawHouseFurniture(Scene scene) {
            // 1. Dining Table & Chairs on Left Side (X = -2.2, Z = 6.2)
            double tx = -2.2;
            double tz = 6.2;
            double tableY = 0.74;
            addQuad(scene,
                    new Point3D(tx - 0.55, tableY, tz - 0.55),
                    new Point3D(tx + 0.55, tableY, tz - 0.55),
                    new Point3D(tx + 0.55, tableY, tz + 0.55),
                    new Point3D(tx - 0.55, tableY, tz + 0.55),
                    woodWarmTex, 1.0);
            addCylinder(scene, new Point3D(tx - 0.45, 0.02, tz - 0.45), new Point3D(tx - 0.45, tableY, tz - 0.45),
                    0.035, woodDarkTex);
            addCylinder(scene, new Point3D(tx + 0.45, 0.02, tz - 0.45), new Point3D(tx + 0.45, tableY, tz - 0.45),
                    0.035, woodDarkTex);
            addCylinder(scene, new Point3D(tx - 0.45, 0.02, tz + 0.45), new Point3D(tx - 0.45, tableY, tz + 0.45),
                    0.035, woodDarkTex);
            addCylinder(scene, new Point3D(tx + 0.45, 0.02, tz + 0.45), new Point3D(tx + 0.45, tableY, tz + 0.45),
                    0.035, woodDarkTex);

            // Chair next to dining table
            drawChair(scene, tx + 0.85, tz, true);

            // 2. Living Room Woven Rug & Sofa on Right Side (X = 2.1, Z = 6.2)
            addQuad(scene,
                    new Point3D(0.75, 0.03, 5.0),
                    new Point3D(3.15, 0.03, 5.0),
                    new Point3D(3.15, 0.03, 7.4),
                    new Point3D(0.75, 0.03, 7.4),
                    rugTex, 1.0);

            double sx = 2.45;
            double sz = 6.2;
            double sofaSeatY = 0.44;
            // Sofa seat
            addQuad(scene,
                    new Point3D(sx - 0.45, sofaSeatY, sz - 0.85),
                    new Point3D(sx + 0.35, sofaSeatY, sz - 0.85),
                    new Point3D(sx + 0.35, sofaSeatY, sz + 0.85),
                    new Point3D(sx - 0.45, sofaSeatY, sz + 0.85),
                    sofaTex, 1.0);
            // Sofa front skirt
            addQuad(scene,
                    new Point3D(sx - 0.45, 0.03, sz - 0.85),
                    new Point3D(sx - 0.45, sofaSeatY, sz - 0.85),
                    new Point3D(sx - 0.45, sofaSeatY, sz + 0.85),
                    new Point3D(sx - 0.45, 0.03, sz + 0.85),
                    sofaTex, 1.0);
            // Sofa backrest
            addQuad(scene,
                    new Point3D(sx + 0.32, sofaSeatY, sz - 0.85),
                    new Point3D(sx + 0.32, sofaSeatY + 0.48, sz - 0.85),
                    new Point3D(sx + 0.32, sofaSeatY + 0.48, sz + 0.85),
                    new Point3D(sx + 0.32, sofaSeatY, sz + 0.85),
                    sofaTex, 1.0);
            // Sofa armrests
            addCylinder(scene, new Point3D(sx - 0.42, sofaSeatY + 0.14, sz - 0.85),
                    new Point3D(sx + 0.32, sofaSeatY + 0.14, sz - 0.85), 0.11, sofaTex);
            addCylinder(scene, new Point3D(sx - 0.42, sofaSeatY + 0.14, sz + 0.85),
                    new Point3D(sx + 0.32, sofaSeatY + 0.14, sz + 0.85), 0.11, sofaTex);

            // 3. Cozy Bed in Back-Left Corner (X = -2.3, Z = 8.4)
            double bx = -2.3;
            double bz = 8.4;
            double bedY = 0.38;
            addQuad(scene,
                    new Point3D(bx - 0.95, bedY, bz - 0.55),
                    new Point3D(bx + 0.95, bedY, bz - 0.55),
                    new Point3D(bx + 0.95, bedY, bz + 0.55),
                    new Point3D(bx - 0.95, bedY, bz + 0.55),
                    bedSheetTex, 1.0);
            // Pillow
            addCylinder(scene, new Point3D(bx - 0.72, bedY + 0.08, bz - 0.35),
                    new Point3D(bx - 0.72, bedY + 0.08, bz + 0.35), 0.12, pillowTex);
        }

        private static void drawChair(Scene scene, double cx, double cz, boolean faceLeft) {
            double seatY = 0.44;
            double s = 0.22;
            addQuad(scene,
                    new Point3D(cx - s, seatY, cz - s),
                    new Point3D(cx + s, seatY, cz - s),
                    new Point3D(cx + s, seatY, cz + s),
                    new Point3D(cx - s, seatY, cz + s),
                    woodWarmTex, 1.0);
            double backX = faceLeft ? cx + s : cx - s;
            addQuad(scene,
                    new Point3D(backX, seatY, cz - s),
                    new Point3D(backX, seatY + 0.42, cz - s),
                    new Point3D(backX, seatY + 0.42, cz + s),
                    new Point3D(backX, seatY, cz + s),
                    woodDarkTex, 1.0);
            addCylinder(scene, new Point3D(cx - s, 0.02, cz - s), new Point3D(cx - s, seatY, cz - s), 0.025,
                    woodDarkTex);
            addCylinder(scene, new Point3D(cx + s, 0.02, cz - s), new Point3D(cx + s, seatY, cz - s), 0.025,
                    woodDarkTex);
            addCylinder(scene, new Point3D(cx - s, 0.02, cz + s), new Point3D(cx - s, seatY, cz + s), 0.025,
                    woodDarkTex);
            addCylinder(scene, new Point3D(cx + s, 0.02, cz + s), new Point3D(cx + s, seatY, cz + s), 0.025,
                    woodDarkTex);
        }

        private static void addWallZ(Scene scene, double x1, double x2, double y1, double y2, double z,
                ColorTexture tex) {
            addQuad(scene,
                    new Point3D(x1, y1, z),
                    new Point3D(x2, y1, z),
                    new Point3D(x2, y2, z),
                    new Point3D(x1, y2, z),
                    tex, 0.5);
        }

        private static void addWallX(Scene scene, double x, double z1, double z2, double y1, double y2,
                ColorTexture tex) {
            addQuad(scene,
                    new Point3D(x, y1, z1),
                    new Point3D(x, y1, z2),
                    new Point3D(x, y2, z2),
                    new Point3D(x, y2, z1),
                    tex, 0.5);
        }

        private static void drawWindowFrameZ(Scene scene, double x1, double x2, double y1, double y2, double z) {
            double r = 0.032;
            double xm = 0.5 * (x1 + x2);
            double ym = 0.5 * (y1 + y2);
            addCylinder(scene, new Point3D(x1, y1, z), new Point3D(x2, y1, z), r + 0.01, woodDarkTex);
            addCylinder(scene, new Point3D(x1, y2, z), new Point3D(x2, y2, z), r, woodDarkTex);
            addCylinder(scene, new Point3D(x1, y1, z), new Point3D(x1, y2, z), r, woodDarkTex);
            addCylinder(scene, new Point3D(x2, y1, z), new Point3D(x2, y2, z), r, woodDarkTex);
            // Cross mullions
            addCylinder(scene, new Point3D(xm, y1, z), new Point3D(xm, y2, z), r * 0.6, woodWarmTex);
            addCylinder(scene, new Point3D(x1, ym, z), new Point3D(x2, ym, z), r * 0.6, woodWarmTex);
        }

        private static void drawWindowFrameX(Scene scene, double x, double z1, double z2, double y1, double y2) {
            double r = 0.032;
            double zm = 0.5 * (z1 + z2);
            double ym = 0.5 * (y1 + y2);
            addCylinder(scene, new Point3D(x, y1, z1), new Point3D(x, y1, z2), r + 0.01, woodDarkTex);
            addCylinder(scene, new Point3D(x, y2, z1), new Point3D(x, y2, z2), r, woodDarkTex);
            addCylinder(scene, new Point3D(x, y1, z1), new Point3D(x, y2, z1), r, woodDarkTex);
            addCylinder(scene, new Point3D(x, y1, z2), new Point3D(x, y2, z2), r, woodDarkTex);
            addCylinder(scene, new Point3D(x, y1, zm), new Point3D(x, y2, zm), r * 0.6, woodWarmTex);
            addCylinder(scene, new Point3D(x, ym, z1), new Point3D(x, ym, z2), r * 0.6, woodWarmTex);
        }

        private static void drawVillageRoadsAndSidewalks(Scene scene) {
            // Extended village grass grounds (West, East, and South along the Hotel Avenue)
            addQuad(scene, new Point3D(-28.0, -0.005, -20.0), new Point3D(-10.0, -0.005, -20.0),
                    new Point3D(-10.0, -0.005, 13.0), new Point3D(-28.0, -0.005, 13.0), grassBorderTex, 1.0);
            addQuad(scene, new Point3D(10.0, -0.005, -20.0), new Point3D(28.0, -0.005, -20.0),
                    new Point3D(28.0, -0.005, 13.0), new Point3D(10.0, -0.005, 13.0), grassBorderTex, 1.0);
            addQuad(scene, new Point3D(-18.0, -0.005, -57.0), new Point3D(18.0, -0.005, -57.0),
                    new Point3D(18.0, -0.005, -8.0), new Point3D(-18.0, -0.005, -8.0), grassTex, 1.0);

            // 1. EAST-WEST VILLAGE MAIN STREET (Z in [-8.2, -5.0], X in [-27.0, 27.0])
            double roadY = 0.014;
            double[] rx = { -27.0, -14.0, -4.0, 4.0, 14.0, 27.0 };
            for (int i = 0; i < rx.length - 1; i++) {
                addQuad(scene,
                        new Point3D(rx[i], roadY, -8.2),
                        new Point3D(rx[i + 1], roadY, -8.2),
                        new Point3D(rx[i + 1], roadY, -5.0),
                        new Point3D(rx[i], roadY, -5.0),
                        asphaltTex, 1.0);
            }

            // Dashed center lane lines along Village Main Street (Z = -6.6)
            for (double x = -25.5; x <= 24.5; x += 3.0) {
                if (Math.abs(x) < 2.2)
                    continue; // Leave intersection clear
                addQuad(scene,
                        new Point3D(x, roadY + 0.004, -6.66),
                        new Point3D(x + 1.4, roadY + 0.004, -6.66),
                        new Point3D(x + 1.4, roadY + 0.004, -6.54),
                        new Point3D(x, roadY + 0.004, -6.54),
                        roadLineTex, 1.0);
            }

            // Pedestrian Zebra Crosswalk in front of the main garden gate (X in [-0.8,
            // 0.8], Z in [-8.0, -5.2])
            for (double z = -7.9; z <= -5.4; z += 0.52) {
                addQuad(scene,
                        new Point3D(-0.85, roadY + 0.005, z),
                        new Point3D(0.85, roadY + 0.005, z),
                        new Point3D(0.85, roadY + 0.005, z + 0.28),
                        new Point3D(-0.85, roadY + 0.005, z + 0.28),
                        roadLineTex, 1.0);
            }

            // 2. NORTH & SOUTH VILLAGE SIDEWALKS (Z in [-5.0, -3.9] and Z in [-9.3, -8.2])
            double swY = 0.036;
            for (int i = 0; i < rx.length - 1; i++) {
                // North sidewalk
                addQuad(scene,
                        new Point3D(rx[i], swY, -5.0),
                        new Point3D(rx[i + 1], swY, -5.0),
                        new Point3D(rx[i + 1], swY, -3.9),
                        new Point3D(rx[i], swY, -3.9),
                        sidewalkTex, 1.0);
                // Curb edge
                addQuad(scene,
                        new Point3D(rx[i], 0.01, -5.0),
                        new Point3D(rx[i + 1], 0.01, -5.0),
                        new Point3D(rx[i + 1], swY, -5.0),
                        new Point3D(rx[i], swY, -5.0),
                        curbTex, 1.0);
            }
            // South sidewalk (West of Hotel Avenue: X in [-27.0, -2.2], East of Hotel
            // Avenue: X in [2.2, 27.0])
            addQuad(scene, new Point3D(-27.0, swY, -9.3), new Point3D(-2.2, swY, -9.3),
                    new Point3D(-2.2, swY, -8.2), new Point3D(-27.0, swY, -8.2), sidewalkTex, 1.0);
            addQuad(scene, new Point3D(2.2, swY, -9.3), new Point3D(27.0, swY, -9.3),
                    new Point3D(27.0, swY, -8.2), new Point3D(2.2, swY, -8.2), sidewalkTex, 1.0);

            // 3. LONG ROAD TO THE GRAND HOTEL (Hotel Avenue: X in [-2.2, 2.2], Z in [-44.5,
            // -8.2])
            double[] az = { -44.5, -35.0, -26.0, -17.0, -8.2 };
            for (int j = 0; j < az.length - 1; j++) {
                // Asphalt roadway
                addQuad(scene,
                        new Point3D(-2.2, roadY, az[j]),
                        new Point3D(2.2, roadY, az[j]),
                        new Point3D(2.2, roadY, az[j + 1]),
                        new Point3D(-2.2, roadY, az[j + 1]),
                        asphaltTex, 1.0);
                // West Avenue Sidewalk (X in [-3.4, -2.2])
                addQuad(scene,
                        new Point3D(-3.4, swY, az[j]),
                        new Point3D(-2.2, swY, az[j]),
                        new Point3D(-2.2, swY, az[j + 1]),
                        new Point3D(-3.4, swY, az[j + 1]),
                        sidewalkTex, 1.0);
                // East Avenue Sidewalk (X in [2.2, 3.4])
                addQuad(scene,
                        new Point3D(2.2, swY, az[j]),
                        new Point3D(3.4, swY, az[j]),
                        new Point3D(3.4, swY, az[j + 1]),
                        new Point3D(2.2, swY, az[j + 1]),
                        sidewalkTex, 1.0);
            }

            // Hotel Forecourt / Drop-Off Plaza in front of Grand Hotel (X in [-6.8, 6.8], Z
            // in [-44.5, -40.5])
            addQuad(scene,
                    new Point3D(-6.8, roadY + 0.002, -44.5),
                    new Point3D(6.8, roadY + 0.002, -44.5),
                    new Point3D(6.8, roadY + 0.002, -40.5),
                    new Point3D(-6.8, roadY + 0.002, -40.5),
                    asphaltTex, 1.0);

            // Dashed yellow/white center line along the long Hotel Avenue (X = 0.0, Z in
            // [-40.0, -9.5])
            for (double z = -39.5; z <= -10.5; z += 3.2) {
                addQuad(scene,
                        new Point3D(-0.07, roadY + 0.004, z),
                        new Point3D(0.07, roadY + 0.004, z),
                        new Point3D(0.07, roadY + 0.004, z + 1.6),
                        new Point3D(-0.07, roadY + 0.004, z + 1.6),
                        roadYellowTex, 1.0);
            }

            // Zebra Crosswalk at the Grand Hotel Entrance (Z in [-43.8, -42.6], X in [-2.0,
            // 2.0])
            for (double x = -1.8; x <= 1.5; x += 0.55) {
                addQuad(scene,
                        new Point3D(x, roadY + 0.006, -43.8),
                        new Point3D(x + 0.30, roadY + 0.006, -43.8),
                        new Point3D(x + 0.30, roadY + 0.006, -42.6),
                        new Point3D(x, roadY + 0.006, -42.6),
                        roadLineTex, 1.0);
            }

            // Ornamental Streetlamps & Avenue Trees along Village Street and Hotel Avenue
            double[] streetLampXs = { -15.0, -7.2, 7.2, 15.0 };
            for (double lx : streetLampXs) {
                drawStreetLamp(scene, lx, -4.15);
                drawStreetLamp(scene, lx, -9.05);
            }
            for (double lz = -13.5; lz >= -38.5; lz -= 8.0) {
                drawStreetLamp(scene, -3.2, lz);
                drawStreetLamp(scene, 3.2, lz);
                drawTree(scene, -4.6, lz - 3.5, 2.35, 0.92);
                drawTree(scene, 4.6, lz - 3.5, 2.35, 0.92);
            }
        }

        private static void drawStreetLamp(Scene scene, double x, double z) {
            addCylinder(scene, new Point3D(x, 0.0, z), new Point3D(x, 2.45, z), 0.045, lampPostTex);
            addSphere(scene, new Point3D(x, 2.55, z), 0.14, lampGlowTex);
        }

        private static void drawVillageHouses(Scene scene, boolean drawRoof) {
            // 1. West Cottage (X in [-13.6, -7.8], Z in [3.5, 9.0], facing South toward Z =
            // 3.5)
            drawNeighborCottage(scene, -13.6, -7.8, 3.5, 9.0, true, cottagePeachTex, roofSlateTex, drawRoof);
            // Path from West Cottage front door (X = -10.7, Z = 3.5) to North Sidewalk (Z =
            // -3.9)
            addQuad(scene, new Point3D(-11.2, 0.012, -3.9), new Point3D(-10.2, 0.012, -3.9),
                    new Point3D(-10.2, 0.012, 3.5), new Point3D(-11.2, 0.012, 3.5), pathStoneTex, 1.0);

            // 2. East Cottage (X in [7.8, 13.6], Z in [3.5, 9.0], facing South toward Z =
            // 3.5)
            drawNeighborCottage(scene, 7.8, 13.6, 3.5, 9.0, true, cottageSageTex, roofBrownTex, drawRoof);
            // Path from East Cottage front door (X = 10.7, Z = 3.5) to North Sidewalk (Z =
            // -3.9)
            addQuad(scene, new Point3D(10.2, 0.012, -3.9), new Point3D(11.2, 0.012, -3.9),
                    new Point3D(11.2, 0.012, 3.5), new Point3D(10.2, 0.012, 3.5), pathStoneTex, 1.0);

            // 3. South-West Village House (X in [-13.6, -7.8], Z in [-16.0, -10.8], facing
            // North toward Z = -10.8)
            drawNeighborCottage(scene, -13.6, -7.8, -16.0, -10.8, false, cottageOchreTex, roofTex, drawRoof);
            addQuad(scene, new Point3D(-11.2, 0.012, -10.8), new Point3D(-10.2, 0.012, -10.8),
                    new Point3D(-10.2, 0.012, -9.3), new Point3D(-11.2, 0.012, -9.3), pathStoneTex, 1.0);

            // 4. South-East Village Bakery / House (X in [7.8, 13.6], Z in [-16.0, -10.8],
            // facing North toward Z = -10.8)
            drawNeighborCottage(scene, 7.8, 13.6, -16.0, -10.8, false, cottageCreamTex, roofBurgundyTex, drawRoof);
            addQuad(scene, new Point3D(10.2, 0.012, -10.8), new Point3D(11.2, 0.012, -10.8),
                    new Point3D(11.2, 0.012, -9.3), new Point3D(10.2, 0.012, -9.3), pathStoneTex, 1.0);
        }

        private static void drawNeighborCottage(Scene scene, double xMin, double xMax, double zMin, double zMax,
                boolean doorOnSouthWall, ColorTexture wallTex, ColorTexture rTex,
                boolean drawRoof) {
            double h = 2.55;
            double peakY = 3.70;
            double xMid = 0.5 * (xMin + xMax);
            double zDoor = doorOnSouthWall ? zMin : zMax;
            double zBack = doorOnSouthWall ? zMax : zMin;
            double dir = doorOnSouthWall ? -0.02 : 0.02;

            // Front, Back, Left, Right Walls
            addWallZ(scene, xMin, xMax, 0.0, h, zMin, wallTex);
            addWallZ(scene, xMin, xMax, 0.0, h, zMax, wallTex);
            addWallX(scene, xMin, zMin, zMax, 0.0, h, wallTex);
            addWallX(scene, xMax, zMin, zMax, 0.0, h, wallTex);

            // Wooden Door & 2 Front Windows on facade
            addWallZ(scene, xMid - 0.52, xMid + 0.52, 0.02, 2.05, zDoor + dir, woodWarmTex);
            addSphere(scene, new Point3D(xMid + 0.36, 1.0, zDoor + dir * 2.0), 0.035, doorBrassTex);

            addWallZ(scene, xMin + 0.65, xMin + 1.65, 0.90, 1.75, zDoor + dir, hotelGlassTex);
            drawWindowFrameZ(scene, xMin + 0.65, xMin + 1.65, 0.90, 1.75, zDoor + dir * 1.5);
            addWallZ(scene, xMax - 1.65, xMax - 0.65, 0.90, 1.75, zDoor + dir, hotelGlassTex);
            drawWindowFrameZ(scene, xMax - 1.65, xMax - 0.65, 0.90, 1.75, zDoor + dir * 1.5);

            if (drawRoof) {
                double eave = 0.24;
                addQuad(scene,
                        new Point3D(xMin - eave, h - 0.04, zMin - eave),
                        new Point3D(xMid, peakY, zMin - eave),
                        new Point3D(xMid, peakY, zMax + eave),
                        new Point3D(xMin - eave, h - 0.04, zMax + eave),
                        rTex, 1.0);
                addQuad(scene,
                        new Point3D(xMid, peakY, zMin - eave),
                        new Point3D(xMax + eave, h - 0.04, zMin - eave),
                        new Point3D(xMax + eave, h - 0.04, zMax + eave),
                        new Point3D(xMid, peakY, zMax + eave),
                        rTex, 1.0);
                addQuad(scene, new Point3D(xMin, h, zDoor), new Point3D(xMax, h, zDoor),
                        new Point3D(xMid, peakY, zDoor), new Point3D(xMid, peakY, zDoor), gableTex, 1.0);
                addQuad(scene, new Point3D(xMin, h, zBack), new Point3D(xMax, h, zBack),
                        new Point3D(xMid, peakY, zBack), new Point3D(xMid, peakY, zBack), gableTex, 1.0);
                addCylinder(scene, new Point3D(xMid + 1.4, h + 0.2, 0.5 * (zMin + zMax)),
                        new Point3D(xMid + 1.4, peakY + 0.35, 0.5 * (zMin + zMax)), 0.20, chimneyTex);
            }
        }

        private static void drawGrandHotel(Scene scene, boolean drawRoof) {
            // 1. Hotel Lobby Marble Floor & Red Carpet Entrance Runner
            addQuad(scene,
                    new Point3D(HOTEL_X_MIN, 0.02, HOTEL_Z_BACK),
                    new Point3D(HOTEL_X_MAX, 0.02, HOTEL_Z_BACK),
                    new Point3D(HOTEL_X_MAX, 0.02, HOTEL_Z_FRONT),
                    new Point3D(HOTEL_X_MIN, 0.02, HOTEL_Z_FRONT),
                    hotelFloorTex, 1.0);
            addQuad(scene,
                    new Point3D(-1.35, 0.032, -51.2),
                    new Point3D(1.35, 0.032, -51.2),
                    new Point3D(1.35, 0.032, -42.0),
                    new Point3D(-1.35, 0.032, -42.0),
                    hotelCarpetTex, 1.0);

            // 2. Grand Hotel Front Facade (Z = HOTEL_Z_FRONT = -44.5) with open Double
            // Entrance at X in [-1.25, 1.25]
            addWallZ(scene, HOTEL_X_MIN, -HOTEL_DOOR_HALF_W, 0.0, HOTEL_HEIGHT, HOTEL_Z_FRONT, hotelFacadeTex);
            addWallZ(scene, HOTEL_DOOR_HALF_W, HOTEL_X_MAX, 0.0, HOTEL_HEIGHT, HOTEL_Z_FRONT, hotelFacadeTex);
            addWallZ(scene, -HOTEL_DOOR_HALF_W, HOTEL_DOOR_HALF_W, 2.65, HOTEL_HEIGHT, HOTEL_Z_FRONT, hotelFacadeTex);

            // Horizontal architectural cornice bands between the 3 stories
            addWallZ(scene, HOTEL_X_MIN - 0.08, HOTEL_X_MAX + 0.08, 2.05, 2.20, HOTEL_Z_FRONT + 0.03, hotelTrimTex);
            addWallZ(scene, HOTEL_X_MIN - 0.08, HOTEL_X_MAX + 0.08, 4.00, 4.15, HOTEL_Z_FRONT + 0.03, hotelTrimTex);
            addWallZ(scene, HOTEL_X_MIN - 0.12, HOTEL_X_MAX + 0.12, HOTEL_HEIGHT - 0.25, HOTEL_HEIGHT + 0.15,
                    HOTEL_Z_FRONT + 0.04, hotelTrimTex);

            // Golden "GRAND HOTEL" Sign Banner above the 3rd floor
            addWallZ(scene, -3.6, 3.6, HOTEL_HEIGHT + 0.15, HOTEL_HEIGHT + 0.95, HOTEL_Z_FRONT + 0.05, roofBurgundyTex);
            addWallZ(scene, -3.3, 3.3, HOTEL_HEIGHT + 0.30, HOTEL_HEIGHT + 0.80, HOTEL_Z_FRONT + 0.08, hotelGoldTex);

            // Multi-story Windows across the Grand Hotel Front Facade
            double[] winXs = { -7.6, -5.2, -2.9, 1.7, 4.0, 6.4 };
            double[] floorYs = { 0.75, 2.55, 4.45 };
            for (double fy : floorYs) {
                for (double wx : winXs) {
                    addWallZ(scene, wx, wx + 1.2, fy, fy + 1.05, HOTEL_Z_FRONT + 0.025, hotelGlassTex);
                    drawWindowFrameZ(scene, wx, wx + 1.2, fy, fy + 1.05, HOTEL_Z_FRONT + 0.04);
                }
            }
            // Center upper-floor balcony windows above main entrance
            addWallZ(scene, -0.95, 0.95, 2.85, 3.80, HOTEL_Z_FRONT + 0.025, hotelGlassTex);
            addWallZ(scene, -0.95, 0.95, 4.45, 5.45, HOTEL_Z_FRONT + 0.025, hotelGlassTex);

            // Grand Entrance Porte-Cochère Canopy (X in [-2.6, 2.6], Z in [-44.5, -41.6], Y
            // = 2.75)
            addQuad(scene,
                    new Point3D(-2.6, 2.75, HOTEL_Z_FRONT),
                    new Point3D(2.6, 2.75, HOTEL_Z_FRONT),
                    new Point3D(2.6, 2.75, -41.6),
                    new Point3D(-2.6, 2.75, -41.6),
                    roofBurgundyTex, 1.0);
            addCylinder(scene, new Point3D(-2.35, 0.0, -41.85), new Point3D(-2.35, 2.75, -41.85), 0.11, hotelTrimTex);
            addCylinder(scene, new Point3D(2.35, 0.0, -41.85), new Point3D(2.35, 2.75, -41.85), 0.11, hotelTrimTex);

            // 3. Hotel Back & Side Walls + Optional Roof
            addWallZ(scene, HOTEL_X_MIN, HOTEL_X_MAX, 0.0, HOTEL_HEIGHT, HOTEL_Z_BACK, hotelFacadeTex);
            addWallX(scene, HOTEL_X_MIN, HOTEL_Z_BACK, HOTEL_Z_FRONT, 0.0, HOTEL_HEIGHT, hotelFacadeTex);
            addWallX(scene, HOTEL_X_MAX, HOTEL_Z_BACK, HOTEL_Z_FRONT, 0.0, HOTEL_HEIGHT, hotelFacadeTex);
            if (drawRoof) {
                addQuad(scene,
                        new Point3D(HOTEL_X_MIN - 0.2, HOTEL_HEIGHT, HOTEL_Z_BACK - 0.2),
                        new Point3D(HOTEL_X_MAX + 0.2, HOTEL_HEIGHT, HOTEL_Z_BACK - 0.2),
                        new Point3D(HOTEL_X_MAX + 0.2, HOTEL_HEIGHT, HOTEL_Z_FRONT + 0.2),
                        new Point3D(HOTEL_X_MIN - 0.2, HOTEL_HEIGHT, HOTEL_Z_FRONT + 0.2),
                        hotelRoofTex, 1.0);
            }

            // 4. Grand Hotel Interior Workplace Furniture (Reception Desk, Computers,
            // Office Desks & Lounge)
            // Central Reception Counter (X in [-2.4, 2.4], Z in [-51.8, -51.1], Y = 0.95)
            addWallZ(scene, -2.4, 2.4, 0.02, 0.95, -51.1, woodDarkTex);
            addQuad(scene,
                    new Point3D(-2.45, 0.96, -51.85),
                    new Point3D(2.45, 0.96, -51.85),
                    new Point3D(2.45, 0.96, -51.05),
                    new Point3D(-2.45, 0.96, -51.05),
                    hotelTrimTex, 1.0);
            // Reception Computer Monitors
            drawComputerMonitor(scene, -1.1, 0.96, -51.45);
            drawComputerMonitor(scene, 1.1, 0.96, -51.45);

            // Employee Office Workstations on West Side of Lobby (X = -5.6, Z = -48.5 and Z
            // = -51.5)
            drawOfficeWorkstation(scene, -5.6, -48.5);
            drawOfficeWorkstation(scene, -5.6, -51.5);

            // Lobby Lounge Sofa on East Side (X = 5.8, Z = -49.0)
            addQuad(scene,
                    new Point3D(5.1, 0.44, -50.2),
                    new Point3D(6.1, 0.44, -50.2),
                    new Point3D(6.1, 0.44, -47.8),
                    new Point3D(5.1, 0.44, -47.8),
                    sofaTex, 1.0);
            addWallX(scene, 6.1, -50.2, -47.8, 0.02, 0.92, sofaTex);
        }

        private static void drawOfficeWorkstation(Scene scene, double cx, double cz) {
            double deskY = 0.75;
            addQuad(scene,
                    new Point3D(cx - 0.85, deskY, cz - 0.45),
                    new Point3D(cx + 0.85, deskY, cz - 0.45),
                    new Point3D(cx + 0.85, deskY, cz + 0.45),
                    new Point3D(cx - 0.85, deskY, cz + 0.45),
                    woodWarmTex, 1.0);
            addCylinder(scene, new Point3D(cx - 0.75, 0.02, cz - 0.38), new Point3D(cx - 0.75, deskY, cz - 0.38), 0.035,
                    woodDarkTex);
            addCylinder(scene, new Point3D(cx + 0.75, 0.02, cz - 0.38), new Point3D(cx + 0.75, deskY, cz - 0.38), 0.035,
                    woodDarkTex);
            addCylinder(scene, new Point3D(cx - 0.75, 0.02, cz + 0.38), new Point3D(cx - 0.75, deskY, cz + 0.38), 0.035,
                    woodDarkTex);
            addCylinder(scene, new Point3D(cx + 0.75, 0.02, cz + 0.38), new Point3D(cx + 0.75, deskY, cz + 0.38), 0.035,
                    woodDarkTex);
            drawComputerMonitor(scene, cx, deskY, cz - 0.10);
            drawChair(scene, cx, cz + 0.65, false);
        }

        private static void drawComputerMonitor(Scene scene, double x, double deskY, double z) {
            addCylinder(scene, new Point3D(x, deskY, z), new Point3D(x, deskY + 0.14, z), 0.03, monitorDarkTex);
            addWallZ(scene, x - 0.26, x + 0.26, deskY + 0.12, deskY + 0.44, z, monitorDarkTex);
            addWallZ(scene, x - 0.23, x + 0.23, deskY + 0.15, deskY + 0.41, z + 0.015, monitorScreenTex);
        }

        private static void addQuad(Scene s, Point3D p1, Point3D p2, Point3D p3, Point3D p4, ColorTexture tex,
                double incr) {
            one.empty3.library.Polygon poly = new one.empty3.library.Polygon(new Point3D[] { p1, p2, p3, p4 }, tex);
            poly.setIncrU(incr);
            poly.setIncrV(incr);
            s.add(poly);
        }

        private static void addSphere(Scene s, Point3D pos, double radius, ColorTexture tex) {
            Sphere sphere = new Sphere(pos, radius);
            sphere.setIncrU(0.15);
            sphere.setIncrV(0.15);
            sphere.texture(tex);
            s.add(sphere);
        }

        private static void addCylinder(Scene s, Point3D start, Point3D end, double radius, ColorTexture tex) {
            Cylinder cylinder = new Cylinder(start, end, radius);
            cylinder.setIncrU(0.15);
            cylinder.setIncrV(0.15);
            cylinder.texture(tex);
            s.add(cylinder);
        }
    }

    // =========================================================================
    // 6C. VILLAGE POPULATION (OTHER PEOPLE / WORKERS) & ROAD TRAFFIC (CARS)
    // =========================================================================

    public static class VillagePopulationAndTraffic {
        // Car textures (declared before INSTANCE so static initialization populates
        // them first)
        private static final ColorTexture carRedTex = new ColorTexture(Color.newCol(0.84f, 0.16f, 0.18f));
        private static final ColorTexture carBlueTex = new ColorTexture(Color.newCol(0.16f, 0.42f, 0.78f));
        private static final ColorTexture carTaxiYellowTex = new ColorTexture(Color.newCol(0.95f, 0.78f, 0.14f));
        private static final ColorTexture carSilverTex = new ColorTexture(Color.newCol(0.76f, 0.79f, 0.82f));
        private static final ColorTexture carEmeraldTex = new ColorTexture(Color.newCol(0.14f, 0.52f, 0.36f));
        private static final ColorTexture carGlassTex = new ColorTexture(Color.newCol(0.55f, 0.78f, 0.92f));
        private static final ColorTexture tireDarkTex = new ColorTexture(Color.newCol(0.14f, 0.14f, 0.15f));
        private static final ColorTexture headlightTex = new ColorTexture(Color.newCol(1.00f, 0.98f, 0.80f));
        private static final ColorTexture taillightTex = new ColorTexture(Color.newCol(0.92f, 0.12f, 0.12f));

        public static final VillagePopulationAndTraffic INSTANCE = new VillagePopulationAndTraffic();

        public static class NpcPerson {
            public final String name;
            public final String role;
            public final HumanAppearance appearance;
            public final Point3D[] waypoints;
            public final String destinationPose;
            public final double pauseAtEndSeconds;
            public final double walkSpeed;

            private int currentWaypointIndex = 0;
            private boolean forwardDirection = true;
            private Point3D position;
            private double yaw;
            private double cyclePhase;
            private double pauseTimer = 0.0;
            private String activePose = "walk";

            public NpcPerson(String name, String role, HumanAppearance appearance,
                    Point3D[] waypoints, double initialYaw, double walkSpeed,
                    String destinationPose, double pauseAtEndSeconds, double phaseOffset) {
                this.name = name;
                this.role = role;
                this.appearance = appearance;
                this.waypoints = waypoints;
                this.position = waypoints[0];
                this.yaw = initialYaw;
                this.walkSpeed = walkSpeed;
                this.destinationPose = destinationPose;
                this.pauseAtEndSeconds = pauseAtEndSeconds;
                this.cyclePhase = phaseOffset;
                if (waypoints.length == 1) {
                    this.activePose = destinationPose;
                }
            }

            public void update(double dt) {
                cyclePhase += dt * 4.4;
                if (waypoints.length <= 1) {
                    activePose = destinationPose;
                    return;
                }
                if (pauseTimer > 0.0) {
                    pauseTimer -= dt;
                    activePose = destinationPose;
                    return;
                }

                int nextIdx = forwardDirection ? (currentWaypointIndex + 1) : (currentWaypointIndex - 1);
                if (nextIdx < 0 || nextIdx >= waypoints.length) {
                    forwardDirection = !forwardDirection;
                    pauseTimer = pauseAtEndSeconds;
                    activePose = destinationPose;
                    return;
                }

                Point3D target = waypoints[nextIdx];
                double dx = target.getX() - position.getX();
                double dz = target.getZ() - position.getZ();
                double dist = Math.hypot(dx, dz);

                if (dist < 0.15) {
                    position = target;
                    currentWaypointIndex = nextIdx;
                    if (currentWaypointIndex == waypoints.length - 1 || currentWaypointIndex == 0) {
                        forwardDirection = !forwardDirection;
                        pauseTimer = pauseAtEndSeconds;
                        activePose = destinationPose;
                    }
                    return;
                }

                activePose = "walk";
                yaw = Math.atan2(dx, dz);
                double step = Math.min(dist, walkSpeed * dt);
                position = new Point3D(
                        position.getX() + (dx / dist) * step,
                        position.getY(),
                        position.getZ() + (dz / dist) * step);
            }

            public void drawToScene(Scene scene) {
                PoseState localPose;
                if ("sit".equalsIgnoreCase(activePose)) {
                    localPose = PoseLibrary.sit();
                } else if ("hands_up".equalsIgnoreCase(activePose)) {
                    localPose = PoseLibrary.handsUp();
                } else if ("stand".equalsIgnoreCase(activePose)) {
                    localPose = PoseLibrary.stand(cyclePhase * 0.4);
                } else {
                    localPose = PoseLibrary.walk(cyclePhase);
                }
                PoseState worldPose = localPose.transform(position, yaw);
                HumanBodyGeometry.drawToScene(scene, worldPose, appearance);
            }
        }

        public static class CarVehicle {
            public final String label;
            public final ColorTexture bodyTex;
            public final Point3D[] route;
            public final double speed;
            private int routeIdx = 0;
            private Point3D position;
            private double yaw;

            public CarVehicle(String label, ColorTexture bodyTex, Point3D[] route, double speed, int startIdx) {
                this.label = label;
                this.bodyTex = bodyTex;
                this.route = route;
                this.speed = speed;
                this.routeIdx = Math.max(0, Math.min(route.length - 1, startIdx));
                this.position = route[this.routeIdx];
                if (route.length > 1) {
                    Point3D next = route[(this.routeIdx + 1) % route.length];
                    this.yaw = Math.atan2(next.getX() - position.getX(), next.getZ() - position.getZ());
                }
            }

            public void update(double dt) {
                if (route.length <= 1 || speed <= 0.0)
                    return;
                int nextIdx = (routeIdx + 1) % route.length;
                Point3D target = route[nextIdx];
                double dx = target.getX() - position.getX();
                double dz = target.getZ() - position.getZ();
                double dist = Math.hypot(dx, dz);

                if (dist < 0.25) {
                    position = target;
                    routeIdx = nextIdx;
                    // Teleport cleanly when wrapping end-to-end on straight road segments
                    if (routeIdx == route.length - 1 && route.length == 2) {
                        routeIdx = 0;
                        position = route[0];
                    }
                    return;
                }

                yaw = Math.atan2(dx, dz);
                double step = Math.min(dist, speed * dt);
                position = new Point3D(
                        position.getX() + (dx / dist) * step,
                        position.getY(),
                        position.getZ() + (dz / dist) * step);
            }

            public void drawToScene(Scene scene) {
                drawCarModel(scene, position, yaw, bodyTex);
            }
        }

        private final List<NpcPerson> npcs = new ArrayList<>();
        private final List<CarVehicle> cars = new ArrayList<>();

        public VillagePopulationAndTraffic() {
            initPopulationAndTraffic();
        }

        private void initPopulationAndTraffic() {
            ColorTexture skinLight = new ColorTexture(Color.newCol(0.94f, 0.79f, 0.68f));
            ColorTexture skinWarm = new ColorTexture(Color.newCol(0.84f, 0.64f, 0.48f));
            ColorTexture skinTan = new ColorTexture(Color.newCol(0.72f, 0.52f, 0.38f));

            ColorTexture hairBlonde = new ColorTexture(Color.newCol(0.85f, 0.68f, 0.28f));
            ColorTexture hairBlack = new ColorTexture(Color.newCol(0.12f, 0.12f, 0.14f));
            ColorTexture hairAuburn = new ColorTexture(Color.newCol(0.52f, 0.22f, 0.14f));
            ColorTexture hairBrown = new ColorTexture(Color.newCol(0.28f, 0.18f, 0.11f));

            ColorTexture suitNavy = new ColorTexture(Color.newCol(0.14f, 0.22f, 0.42f));
            ColorTexture shirtWhite = new ColorTexture(Color.newCol(0.94f, 0.95f, 0.97f));
            ColorTexture jacketEmerald = new ColorTexture(Color.newCol(0.16f, 0.58f, 0.38f));
            ColorTexture sweaterGold = new ColorTexture(Color.newCol(0.88f, 0.64f, 0.16f));
            ColorTexture topViolet = new ColorTexture(Color.newCol(0.58f, 0.26f, 0.68f));
            ColorTexture shirtTeal = new ColorTexture(Color.newCol(0.18f, 0.56f, 0.66f));
            ColorTexture pantsCharcoal = new ColorTexture(Color.newCol(0.20f, 0.22f, 0.25f));
            ColorTexture pantsKhaki = new ColorTexture(Color.newCol(0.68f, 0.60f, 0.44f));

            // 1. Clara — Grand Hotel Receptionist (working behind the hotel reception desk)
            npcs.add(new NpcPerson(
                    "Clara", "Hotel Receptionist",
                    new HumanAppearance(skinLight, hairBlonde, suitNavy, pantsCharcoal, HumanBodyGeometry.shoeTex),
                    new Point3D[] {
                            new Point3D(-0.8, 0.0, -52.3),
                            new Point3D(0.8, 0.0, -52.3)
                    },
                    0.0, 0.85, "stand", 4.0, 0.5));

            // 2. Marc — Hotel Office Specialist (seated/working at the Grand Hotel
            // workstation)
            npcs.add(new NpcPerson(
                    "Marc", "Hotel Operations Manager",
                    new HumanAppearance(skinWarm, hairBlack, shirtWhite, pantsCharcoal, HumanBodyGeometry.shoeTex),
                    new Point3D[] {
                            new Point3D(-5.6, 0.0, -47.85),
                            new Point3D(-5.6, 0.0, -50.85)
                    },
                    Math.PI, 1.15, "sit", 5.5, 1.3));

            // 3. Sophie — Commuter walking from East Village Cottage down the long Hotel
            // Avenue to work at the Hotel
            npcs.add(new NpcPerson(
                    "Sophie", "Hotel Commuter",
                    new HumanAppearance(skinLight, hairAuburn, jacketEmerald, pantsCharcoal, HumanBodyGeometry.shoeTex),
                    new Point3D[] {
                            new Point3D(3.0, 0.0, -4.4),
                            new Point3D(2.8, 0.0, -9.0),
                            new Point3D(2.8, 0.0, -25.0),
                            new Point3D(2.8, 0.0, -43.2),
                            new Point3D(0.8, 0.0, -43.2),
                            new Point3D(0.8, 0.0, -49.5)
                    },
                    Math.PI, 1.55, "stand", 3.5, 2.1));

            // 4. Lucas — Commuter walking along West Hotel Avenue Sidewalk between Village
            // & Hotel Forecourt
            npcs.add(new NpcPerson(
                    "Lucas", "Hotel Concierge",
                    new HumanAppearance(skinTan, hairBlack, sweaterGold, HumanBodyGeometry.pantsTex,
                            HumanBodyGeometry.shoeTex),
                    new Point3D[] {
                            new Point3D(-2.8, 0.0, -14.0),
                            new Point3D(-2.8, 0.0, -42.5),
                            new Point3D(-1.2, 0.0, -43.2),
                            new Point3D(-1.2, 0.0, -48.5)
                    },
                    Math.PI, 1.48, "stand", 3.0, 0.9));

            // 5. Emma — Village Resident strolling along the North Sidewalk in front of the
            // houses
            npcs.add(new NpcPerson(
                    "Emma", "Village Resident",
                    new HumanAppearance(skinLight, hairBrown, topViolet, pantsKhaki, HumanBodyGeometry.shoeTex),
                    new Point3D[] {
                            new Point3D(-3.2, 0.0, -4.4),
                            new Point3D(9.5, 0.0, -4.4),
                            new Point3D(-10.5, 0.0, -4.4)
                    },
                    Math.PI * 0.5, 1.32, "stand", 2.5, 1.7));

            // 6. Antoine — Neighbor walking along the South Sidewalk & Village Bakery
            npcs.add(new NpcPerson(
                    "Antoine", "Village Baker",
                    new HumanAppearance(skinWarm, hairBrown, shirtTeal, pantsCharcoal, HumanBodyGeometry.shoeTex),
                    new Point3D[] {
                            new Point3D(4.2, 0.0, -8.75),
                            new Point3D(11.5, 0.0, -8.75),
                            new Point3D(10.7, 0.0, -10.4)
                    },
                    -Math.PI * 0.5, 1.25, "stand", 3.0, 2.8));

            // Cars on the Village Main Street & Grand Hotel Avenue
            // Car 1: Red Sedan driving Eastbound on Village Main Street (Z = -5.8)
            cars.add(new CarVehicle(
                    "Village Red Sedan", carRedTex,
                    new Point3D[] {
                            new Point3D(-24.0, 0.0, -5.8),
                            new Point3D(24.0, 0.0, -5.8)
                    },
                    4.2, 0));

            // Car 2: Blue Compact driving Westbound on Village Main Street (Z = -7.4)
            cars.add(new CarVehicle(
                    "Village Blue Compact", carBlueTex,
                    new Point3D[] {
                            new Point3D(24.0, 0.0, -7.4),
                            new Point3D(-24.0, 0.0, -7.4)
                    },
                    3.8, 0));

            // Car 3: Yellow Hotel Taxi looping along the long Grand Hotel Avenue between
            // Village and Grand Hotel
            cars.add(new CarVehicle(
                    "Grand Hotel Taxi", carTaxiYellowTex,
                    new Point3D[] {
                            new Point3D(-1.1, 0.0, -9.5),
                            new Point3D(-1.1, 0.0, -41.5),
                            new Point3D(1.1, 0.0, -41.5),
                            new Point3D(1.1, 0.0, -9.5)
                    },
                    4.6, 0));

            // Car 4: Silver Executive Car commuting on the Hotel Avenue (opposite phase)
            cars.add(new CarVehicle(
                    "Hotel Commuter Sedan", carSilverTex,
                    new Point3D[] {
                            new Point3D(-1.1, 0.0, -9.5),
                            new Point3D(-1.1, 0.0, -41.5),
                            new Point3D(1.1, 0.0, -41.5),
                            new Point3D(1.1, 0.0, -9.5)
                    },
                    4.6, 2));

            // Car 5: Parked Emerald Green Hotel VIP Car in the Grand Hotel Forecourt
            cars.add(new CarVehicle(
                    "Hotel VIP Car", carEmeraldTex,
                    new Point3D[] {
                            new Point3D(4.8, 0.0, -42.4)
                    },
                    0.0, 0));
        }

        public synchronized void update(double dt) {
            for (NpcPerson npc : npcs) {
                npc.update(dt);
            }
            for (CarVehicle car : cars) {
                car.update(dt);
            }
        }

        public synchronized void drawToScene(Scene scene) {
            for (NpcPerson npc : npcs) {
                npc.drawToScene(scene);
            }
            for (CarVehicle car : cars) {
                car.drawToScene(scene);
            }
        }

        private static Point3D localToWorld(Point3D origin, double cosYaw, double sinYaw, double lx, double ly,
                double lz) {
            double wx = origin.getX() + lx * cosYaw + lz * sinYaw;
            double wy = origin.getY() + ly;
            double wz = origin.getZ() - lx * sinYaw + lz * cosYaw;
            return new Point3D(wx, wy, wz);
        }

        private static void drawCarModel(Scene scene, Point3D pos, double yaw, ColorTexture bodyTex) {
            double cos = Math.cos(yaw);
            double sin = Math.sin(yaw);

            double hw = 0.68; // Half width
            double hl = 1.45; // Half length
            double yBot = 0.18;
            double yMid = 0.62;
            double yTop = 1.05;

            // Lower Chassis Box (p0..p3 bottom, p4..p7 beltline)
            Point3D bFL = localToWorld(pos, cos, sin, -hw, yBot, hl);
            Point3D bFR = localToWorld(pos, cos, sin, hw, yBot, hl);
            Point3D bBR = localToWorld(pos, cos, sin, hw, yBot, -hl);
            Point3D bBL = localToWorld(pos, cos, sin, -hw, yBot, -hl);

            Point3D mFL = localToWorld(pos, cos, sin, -hw, yMid, hl);
            Point3D mFR = localToWorld(pos, cos, sin, hw, yMid, hl);
            Point3D mBR = localToWorld(pos, cos, sin, hw, yMid, -hl);
            Point3D mBL = localToWorld(pos, cos, sin, -hw, yMid, -hl);

            HouseAndGardenGeometry.addQuad(scene, bFL, mFL, mBL, bBL, bodyTex, 1.0); // Left side
            HouseAndGardenGeometry.addQuad(scene, bFR, bBR, mBR, mFR, bodyTex, 1.0); // Right side
            HouseAndGardenGeometry.addQuad(scene, bFL, bFR, mFR, mFL, bodyTex, 1.0); // Front bumper/grille
            HouseAndGardenGeometry.addQuad(scene, bBL, bBR, mBR, mBL, bodyTex, 1.0); // Rear bumper
            HouseAndGardenGeometry.addQuad(scene, mFL, mFR, mBR, mBL, bodyTex, 1.0); // Hood & trunk deck

            // Cabin / Greenhouse (windshield, side windows, roof)
            double cw = 0.58;
            Point3D cBaseFL = localToWorld(pos, cos, sin, -cw, yMid, 0.55);
            Point3D cBaseFR = localToWorld(pos, cos, sin, cw, yMid, 0.55);
            Point3D cBaseBR = localToWorld(pos, cos, sin, cw, yMid, -0.75);
            Point3D cBaseBL = localToWorld(pos, cos, sin, -cw, yMid, -0.75);

            Point3D cTopFL = localToWorld(pos, cos, sin, -cw * 0.9, yTop, 0.25);
            Point3D cTopFR = localToWorld(pos, cos, sin, cw * 0.9, yTop, 0.25);
            Point3D cTopBR = localToWorld(pos, cos, sin, cw * 0.9, yTop, -0.55);
            Point3D cTopBL = localToWorld(pos, cos, sin, -cw * 0.9, yTop, -0.55);

            HouseAndGardenGeometry.addQuad(scene, cTopFL, cTopFR, cTopBR, cTopBL, bodyTex, 1.0); // Roof
            HouseAndGardenGeometry.addQuad(scene, cBaseFL, cBaseFR, cTopFR, cTopFL, carGlassTex, 1.0); // Front
                                                                                                       // windshield
            HouseAndGardenGeometry.addQuad(scene, cBaseBL, cBaseBR, cTopBR, cTopBL, carGlassTex, 1.0); // Rear window
            HouseAndGardenGeometry.addQuad(scene, cBaseFL, cTopFL, cTopBL, cBaseBL, carGlassTex, 1.0); // Left windows
            HouseAndGardenGeometry.addQuad(scene, cBaseFR, cBaseBR, cTopBR, cTopFR, carGlassTex, 1.0); // Right windows

            // 4 Wheels
            double wheelZFront = 0.88;
            double wheelZBack = -0.88;
            double wheelY = 0.22;
            HouseAndGardenGeometry.addCylinder(scene,
                    localToWorld(pos, cos, sin, -hw - 0.06, wheelY, wheelZFront),
                    localToWorld(pos, cos, sin, -hw + 0.08, wheelY, wheelZFront), 0.22, tireDarkTex);
            HouseAndGardenGeometry.addCylinder(scene,
                    localToWorld(pos, cos, sin, hw - 0.08, wheelY, wheelZFront),
                    localToWorld(pos, cos, sin, hw + 0.06, wheelY, wheelZFront), 0.22, tireDarkTex);
            HouseAndGardenGeometry.addCylinder(scene,
                    localToWorld(pos, cos, sin, -hw - 0.06, wheelY, wheelZBack),
                    localToWorld(pos, cos, sin, -hw + 0.08, wheelY, wheelZBack), 0.22, tireDarkTex);
            HouseAndGardenGeometry.addCylinder(scene,
                    localToWorld(pos, cos, sin, hw - 0.08, wheelY, wheelZBack),
                    localToWorld(pos, cos, sin, hw + 0.06, wheelY, wheelZBack), 0.22, tireDarkTex);

            // Headlights & Taillights
            HouseAndGardenGeometry.addSphere(scene, localToWorld(pos, cos, sin, -0.46, 0.44, hl + 0.02), 0.075,
                    headlightTex);
            HouseAndGardenGeometry.addSphere(scene, localToWorld(pos, cos, sin, 0.46, 0.44, hl + 0.02), 0.075,
                    headlightTex);
            HouseAndGardenGeometry.addSphere(scene, localToWorld(pos, cos, sin, -0.46, 0.44, -hl - 0.02), 0.075,
                    taillightTex);
            HouseAndGardenGeometry.addSphere(scene, localToWorld(pos, cos, sin, 0.46, 0.44, -hl - 0.02), 0.075,
                    taillightTex);
        }
    }

    // =========================================================================
    // 7. BACKWARD-COMPATIBLE HUMANBODY FACADE
    // =========================================================================

    public static class HumanBody {
        public Point3D head, jaw, nose, neck;
        public Point3D shoulderLeft, shoulderRight;
        public Point3D elbowLeft, elbowRight;
        public Point3D wristLeft, wristRight;
        public Point3D handLeft, handRight;
        public Point3D hipLeft, hipRight;
        public Point3D kneeLeft, kneeRight;
        public Point3D ankleLeft, ankleRight;
        public Point3D footLeftStart, footLeftEnd;
        public Point3D footRightStart, footRightEnd;

        public HumanBody() {
            poseStand();
        }

        public void poseStand() {
            applyPose(PoseLibrary.stand());
        }

        public void poseHandsInTheAir() {
            applyPose(PoseLibrary.handsUp());
        }

        public void poseSit() {
            applyPose(PoseLibrary.sit());
        }

        public void poseLieDown() {
            applyPose(PoseLibrary.lieDown());
        }

        public void poseCrouch() {
            applyPose(PoseLibrary.crouch());
        }

        public void poseWalk(double t) {
            applyPose(PoseLibrary.walk(t));
        }

        public void poseRun(double t) {
            applyPose(PoseLibrary.run(t));
        }

        public void poseGetUp(double t) {
            PoseState lie = PoseLibrary.lieDown();
            PoseState stand = PoseLibrary.stand();
            applyPose(lie.interpolate(stand, t));
        }

        public PoseState toPoseState() {
            PoseState pose = new PoseState();
            pose.set(JointType.HEAD, head);
            pose.set(JointType.JAW, jaw);
            pose.set(JointType.NOSE, nose);
            pose.set(JointType.NECK, neck);

            pose.set(JointType.SHOULDER_L, shoulderLeft);
            pose.set(JointType.SHOULDER_R, shoulderRight);
            pose.set(JointType.ELBOW_L, elbowLeft);
            pose.set(JointType.ELBOW_R, elbowRight);
            pose.set(JointType.WRIST_L, wristLeft);
            pose.set(JointType.WRIST_R, wristRight);
            pose.set(JointType.HAND_L, handLeft);
            pose.set(JointType.HAND_R, handRight);

            pose.set(JointType.HIP_L, hipLeft);
            pose.set(JointType.HIP_R, hipRight);
            pose.set(JointType.KNEE_L, kneeLeft);
            pose.set(JointType.KNEE_R, kneeRight);
            pose.set(JointType.ANKLE_L, ankleLeft);
            pose.set(JointType.ANKLE_R, ankleRight);
            pose.set(JointType.FOOT_L_START, footLeftStart);
            pose.set(JointType.FOOT_L_END, footLeftEnd);
            pose.set(JointType.FOOT_R_START, footRightStart);
            pose.set(JointType.FOOT_R_END, footRightEnd);
            return pose;
        }

        public void applyPose(PoseState pose) {
            if (pose == null)
                return;
            head = pose.get(JointType.HEAD);
            jaw = pose.get(JointType.JAW);
            nose = pose.get(JointType.NOSE);
            neck = pose.get(JointType.NECK);

            shoulderLeft = pose.get(JointType.SHOULDER_L);
            shoulderRight = pose.get(JointType.SHOULDER_R);
            elbowLeft = pose.get(JointType.ELBOW_L);
            elbowRight = pose.get(JointType.ELBOW_R);
            wristLeft = pose.get(JointType.WRIST_L);
            wristRight = pose.get(JointType.WRIST_R);
            handLeft = pose.get(JointType.HAND_L);
            handRight = pose.get(JointType.HAND_R);

            hipLeft = pose.get(JointType.HIP_L);
            hipRight = pose.get(JointType.HIP_R);
            kneeLeft = pose.get(JointType.KNEE_L);
            kneeRight = pose.get(JointType.KNEE_R);
            ankleLeft = pose.get(JointType.ANKLE_L);
            ankleRight = pose.get(JointType.ANKLE_R);
            footLeftStart = pose.get(JointType.FOOT_L_START);
            footLeftEnd = pose.get(JointType.FOOT_L_END);
            footRightStart = pose.get(JointType.FOOT_R_START);
            footRightEnd = pose.get(JointType.FOOT_R_END);
        }

        public void drawToScene(Scene scene) {
            HumanBodyGeometry.drawToScene(scene, toPoseState());
        }
    }

    // =========================================================================
    // 8. TRIPLE GAME SCENE RENDERING MODELS:
    // MODEL 1: ZBufferImpl + Scene (Empty3 Software Rasterizer)
    // MODEL 2: OpenGL (JOGL) + Scene (JOGL Hardware GL2/GLU)
    // MODEL 3: LWJGL (OpenGL / Vulkan) + Scene (LWJGL 3 GLFW/GL30 + Vulkan GPU)
    // =========================================================================

    public enum RenderBackendType {
        ZBUFFER_SCENE("1. ZBufferImpl + Scene"),
        JOGL_OPENGL_SCENE("2. OpenGL (JOGL) + Scene"),
        LWJGL_SCENE("3. LWJGL (OpenGL / Vulkan) + Scene");

        private final String displayName;

        RenderBackendType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public RenderBackendType next() {
            switch (this) {
                case ZBUFFER_SCENE:
                    return JOGL_OPENGL_SCENE;
                case JOGL_OPENGL_SCENE:
                    return LWJGL_SCENE;
                case LWJGL_SCENE:
                default:
                    return ZBUFFER_SCENE;
            }
        }

        public static RenderBackendType fromString(String value) {
            if (value == null)
                return ZBUFFER_SCENE;
            String clean = value.trim().toLowerCase().replaceAll("[_\\-\\s]", "");
            switch (clean) {
                case "3":
                case "lwjgl":
                case "lwjgl3":
                case "vulkan":
                case "vk":
                case "lwjglvulkan":
                case "lwjglopengl":
                case "lwjglscene":
                case "model3":
                    return LWJGL_SCENE;
                case "2":
                case "jogl":
                case "opengl":
                case "gl":
                case "joglopengl":
                case "joglscene":
                case "model2":
                    return JOGL_OPENGL_SCENE;
                case "1":
                case "zbuffer":
                case "zbufferimpl":
                case "zbufferscene":
                case "model1":
                default:
                    return ZBUFFER_SCENE;
            }
        }
    }

    /**
     * Common rendering contract for Empty3 3D games operating on a {@link Scene}.
     */
    public interface GameSceneRenderer {
        RenderBackendType getBackendType();

        BufferedImage renderScene(Scene scene, Camera camera, int width, int height);

        default Image renderSceneToEmpty3Image(Scene scene, Camera camera, int width, int height) {
            BufferedImage bi = renderScene(scene, camera, width, height);
            return bi != null ? new Image(bi) : new Image(width, height);
        }

        default void dispose() {
        }
    }

    /**
     * MODEL 1: Software 3D Renderer based on {@link ZBufferImpl} and {@link Scene}.
     * Configured to match camera frustum, eye-space depth testing, and polygon
     * rasterization with JOGL OpenGL.
     */
    public static class ZBufferSceneRenderer implements GameSceneRenderer {
        @Override
        public RenderBackendType getBackendType() {
            return RenderBackendType.ZBUFFER_SCENE;
        }

        @Override
        public BufferedImage renderScene(Scene scene, Camera camera, int width, int height) {
            int w = Math.max(1, width);
            int h = Math.max(1, height);
            if (scene == null) {
                return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            }
            Camera baseCam = (camera != null) ? camera : scene.cameraActive();
            if (baseCam == null) {
                baseCam = new Camera(new Point3D(0.0, 1.5, -3.5), new Point3D(0.0, 0.9, 0.5), Point3D.Y);
            }

            Point3D eye = baseCam.getEye() != null ? baseCam.getEye() : new Point3D(0.0, 1.5, -3.5);
            Point3D lookAt = baseCam.getLookat() != null ? baseCam.getLookat() : Point3D.O0;
            Point3D up = (baseCam.getVerticale() != null && baseCam.getVerticale().norme() > 1e-5)
                    ? baseCam.getVerticale()
                    : Point3D.Y;

            // Ensure eye-space depth (-z_cam) and aspect-ratio-corrected horizontal FOV
            // match OpenGL
            Camera alignedCamera = new Camera(eye, lookAt, up) {
                @Override
                public double distanceCamera(Point3D x3d) {
                    if (x3d == null)
                        return Double.NEGATIVE_INFINITY;
                    return -calculerPointDansRepere(x3d).getZ();
                }

                @Override
                public one.empty3.library.Point coordinatesPointScreenPerspective(Point3D x3d, int la, int ha) {
                    if (x3d == null || x3d.getZ() <= 0)
                        return null;
                    return super.coordinatesPointScreenPerspective(x3d, la, ha);
                }
            };
            if (baseCam.getAngleY() != null && baseCam.getAngleY() > 1e-4) {
                alignedCamera.setAngleY(baseCam.getAngleY());
            }
            alignedCamera.ratioHorizontalAngle(w, h);
            alignedCamera.calculerMatrice(up);
            scene.cameraActive(alignedCamera);

            ZBufferImpl zBuffer = new ZBufferImpl(w, h) {
                @Override
                public void draw(Representable r) {
                    if (r == null)
                        return;
                    if (r instanceof Scene sc) {
                        updatePerpective();
                        List<Representable> copy = new ArrayList<>(sc.getObjets().getData1d());
                        for (Representable item : copy) {
                            draw(item);
                        }
                        return;
                    } else if (r instanceof Polygon p) {
                        setToDrawR(r);
                        List<Point3D> pts = p.getPoints().getData1d();
                        int size = pts != null ? pts.size() : 0;
                        if (size == 4) {
                            Point3D p1 = p.transformVec(pts.get(0));
                            Point3D p2 = p.transformVec(pts.get(1));
                            Point3D p3 = p.transformVec(pts.get(2));
                            Point3D p4 = p.transformVec(pts.get(3));
                            if (p1 != null && p2 != null && p3 != null && p4 != null) {
                                tracerQuad(p1, p2, p3, p4, p.texture(), 0.0, 1.0, 0.0, 1.0, null);
                            }
                            return;
                        } else if (size == 3) {
                            Point3D p1 = p.transformVec(pts.get(0));
                            Point3D p2 = p.transformVec(pts.get(1));
                            Point3D p3 = p.transformVec(pts.get(2));
                            if (p1 != null && p2 != null && p3 != null) {
                                tracerQuad(p1, p2, p3, p3, p.texture(), 0.0, 1.0, 0.0, 1.0, null);
                            }
                            return;
                        }
                    } else if (r instanceof ParametricSurface ps && (scene() == null || scene().lumieres().isEmpty())) {
                        setToDrawR(r);
                        if (ps.getIncrU() > 0 && ps.getIncrV() > 0) {
                            for (double u = ps.getStartU(); u + ps.getIncrU() <= ps.getEndU(); u += ps.getIncrU()) {
                                for (double v = ps.getStartV(); v + ps.getIncrV() <= ps.getEndV(); v += ps.getIncrV()) {
                                    double u2 = u + ps.getIncrU();
                                    double v2 = v + ps.getIncrV();
                                    if (u2 >= ps.getEndU() - ps.getIncrU() && ps.getTerminalU() != null
                                            && ps.getTerminalU().getElem() != null) {
                                        Point3D pt = ps.getTerminalU().getElem().result(new Point3D(u2, v2, 0.0));
                                        u2 = pt.get(0);
                                        v2 = pt.get(1);
                                    }
                                    if (v2 >= ps.getEndV() - ps.getIncrV() && ps.getTerminalV() != null
                                            && ps.getTerminalV().getElem() != null) {
                                        Point3D pt = ps.getTerminalV().getElem().result(new Point3D(u2, v2, 0.0));
                                        u2 = pt.get(0);
                                        v2 = pt.get(1);
                                    }
                                    Point3D p1 = ps.transformVec(ps.calculerPoint3D(u, v));
                                    Point3D p2 = ps.transformVec(ps.calculerPoint3D(u2, v));
                                    Point3D p3 = ps.transformVec(ps.calculerPoint3D(u2, v2));
                                    Point3D p4 = ps.transformVec(ps.calculerPoint3D(u, v2));
                                    if (p1 != null && p2 != null && p3 != null && p4 != null) {
                                        tracerQuad(p1, p2, p3, p4, ps.texture(), u, u2, v, v2, null);
                                    }
                                }
                            }
                        }
                        return;
                    }
                    super.draw(r);
                }
            };
            zBuffer.scene(scene);
            zBuffer.camera(alignedCamera);
            zBuffer.draw();
            return zBuffer.image().getBi();
        }
    }

    /**
     * MODEL 2: Hardware-accelerated OpenGL 3D Renderer via JOGL ({@link GL2} /
     * {@link GLU}) and {@link Scene}.
     * Can be attached directly to a Swing {@link GLJPanel} / {@link GLAutoDrawable}
     * as a {@link GLEventListener}
     * OR used offscreen via {@link #renderScene(Scene, Camera, int, int)}.
     */
    public static class JoglSceneRenderer implements GameSceneRenderer, GLEventListener {
        private final GLU glu = new GLU();
        private volatile Scene activeScene;
        private volatile Camera activeCamera;
        private Runnable postDisplayCallback;

        // Lazy offscreen drawable for snapshots/batch exports when rendering to
        // BufferedImage
        private GLOffscreenAutoDrawable offscreenDrawable;
        private int offscreenWidth = -1;
        private int offscreenHeight = -1;
        private volatile boolean captureRequested = false;
        private volatile BufferedImage capturedImage = null;

        public JoglSceneRenderer() {
        }

        @Override
        public RenderBackendType getBackendType() {
            return RenderBackendType.JOGL_OPENGL_SCENE;
        }

        public void setActiveSceneAndCamera(Scene scene, Camera camera) {
            this.activeScene = scene;
            this.activeCamera = (camera != null) ? camera : (scene != null ? scene.cameraActive() : null);
        }

        public Scene getActiveScene() {
            return activeScene;
        }

        public Camera getActiveCamera() {
            return activeCamera;
        }

        public void setPostDisplayCallback(Runnable callback) {
            this.postDisplayCallback = callback;
        }

        public static GLCapabilities createDefaultGLCapabilities() {
            GLProfile.initSingleton();
            GLProfile glp = GLProfile.get(GLProfile.GL2);
            GLCapabilities caps = new GLCapabilities(glp);
            caps.setRedBits(8);
            caps.setGreenBits(8);
            caps.setBlueBits(8);
            caps.setAlphaBits(8);
            caps.setDepthBits(24);
            caps.setDoubleBuffered(true);
            caps.setHardwareAccelerated(true);
            return caps;
        }

        @Override
        public void init(GLAutoDrawable drawable) {
            GL2 gl = drawable.getGL().getGL2();
            gl.glEnable(GL.GL_DEPTH_TEST);
            gl.glDepthFunc(GL.GL_LEQUAL);
            gl.glDisable(GL.GL_CULL_FACE);
            gl.glShadeModel(GL2.GL_FLAT);
            gl.glHint(GL2.GL_PERSPECTIVE_CORRECTION_HINT, GL.GL_NICEST);
            gl.glClearColor(0.55f, 0.78f, 0.96f, 1.0f);
        }

        @Override
        public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
            GL2 gl = drawable.getGL().getGL2();
            if (height <= 0)
                height = 1;
            gl.glViewport(0, 0, width, height);
        }

        @Override
        public void display(GLAutoDrawable drawable) {
            GL2 gl = drawable.getGL().getGL2();
            int w = Math.max(1, drawable.getSurfaceWidth());
            int h = Math.max(1, drawable.getSurfaceHeight());
            Scene sceneSnap = this.activeScene;
            Camera camSnap = this.activeCamera;
            if (camSnap == null && sceneSnap != null) {
                camSnap = sceneSnap.cameraActive();
            }
            drawSceneOpenGL(gl, glu, sceneSnap, camSnap, w, h);

            if (captureRequested) {
                gl.glFlush();
                gl.glFinish();
                AWTGLReadBufferUtil readBufferUtil = new AWTGLReadBufferUtil(drawable.getGLProfile(), false);
                capturedImage = readBufferUtil.readPixelsToBufferedImage(gl, true);
                captureRequested = false;
            }

            Runnable cb = this.postDisplayCallback;
            if (cb != null) {
                cb.run();
            }
        }

        @Override
        public void dispose(GLAutoDrawable drawable) {
        }

        @Override
        public synchronized BufferedImage renderScene(Scene scene, Camera camera, int width, int height) {
            int w = Math.max(1, width);
            int h = Math.max(1, height);
            if (scene == null) {
                return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            }
            try {
                ensureOffscreenDrawable(w, h);
                setActiveSceneAndCamera(scene, camera);
                capturedImage = null;
                captureRequested = true;
                offscreenDrawable.display();
                if (capturedImage != null) {
                    return capturedImage;
                }
            } catch (Throwable t) {
                System.err.println("[JoglSceneRenderer] Offscreen OpenGL fallback to ZBufferImpl: " + t.getMessage());
            }
            return new ZBufferSceneRenderer().renderScene(scene, camera, w, h);
        }

        private void ensureOffscreenDrawable(int width, int height) {
            if (offscreenDrawable != null && offscreenWidth == width && offscreenHeight == height) {
                return;
            }
            if (offscreenDrawable != null) {
                try {
                    offscreenDrawable.destroy();
                } catch (Exception ignored) {
                }
                offscreenDrawable = null;
            }
            GLCapabilities caps = createDefaultGLCapabilities();
            caps.setOnscreen(false);
            caps.setFBO(true);
            caps.setDoubleBuffered(false);
            GLDrawableFactory factory = GLDrawableFactory.getFactory(caps.getGLProfile());
            offscreenDrawable = factory.createOffscreenAutoDrawable(null, caps, null, Math.max(1, width),
                    Math.max(1, height));
            offscreenDrawable.addGLEventListener(this);
            offscreenWidth = width;
            offscreenHeight = height;
        }

        @Override
        public synchronized void dispose() {
            if (offscreenDrawable != null) {
                try {
                    offscreenDrawable.destroy();
                } catch (Exception ignored) {
                }
                offscreenDrawable = null;
            }
        }

        /**
         * Renders an Empty3 {@link Scene} and {@link Camera} using OpenGL {@link GL2}
         * with the exact same camera projection, frustum angles, and color/lighting
         * rules as {@link ZBufferImpl}.
         */
        public static void drawSceneOpenGL(GL2 gl, GLU glu, Scene scene, Camera camera, int width, int height) {
            if (height <= 0)
                height = 1;
            if (width <= 0)
                width = 1;
            if (scene != null && scene.texture() != null) {
                int bgRgb = scene.texture().getColorAt(0.5, 0.5);
                float r = ((bgRgb >> 16) & 0xFF) / 255.0f;
                float g = ((bgRgb >> 8) & 0xFF) / 255.0f;
                float b = (bgRgb & 0xFF) / 255.0f;
                gl.glClearColor(r, g, b, 1.0f);
            } else {
                gl.glClearColor(0.55f, 0.78f, 0.96f, 1.0f);
            }

            gl.glViewport(0, 0, width, height);
            gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);

            if (scene == null)
                return;

            Camera cam = (camera != null) ? camera : scene.cameraActive();
            if (cam == null) {
                cam = new Camera(new Point3D(0.0, 1.5, -3.5), new Point3D(0.0, 0.9, 0.5), Point3D.Y);
            }

            // Match Empty3 Camera angleY & aspect ratio (ratioHorizontalAngle)
            double angleY = (cam.getAngleY() != null && cam.getAngleY() > 1e-4) ? cam.getAngleY() : (Math.PI / 4.0);
            double angleX = Math.atan(Math.tan(angleY) * width / (double) height);
            double near = 0.1;
            double far = 1000.0;
            double halfW = near * Math.tan(angleX);
            double halfH = near * Math.tan(angleY);

            gl.glMatrixMode(GL2.GL_PROJECTION);
            gl.glLoadIdentity();
            gl.glFrustum(-halfW, halfW, -halfH, halfH, near, far);
            gl.glScalef(-1.0f, 1.0f, 1.0f);

            gl.glMatrixMode(GL2.GL_MODELVIEW);
            gl.glLoadIdentity();

            Point3D eye = cam.getEye() != null ? cam.getEye() : new Point3D(0.0, 1.5, -3.5);
            Point3D lookAt = cam.getLookat() != null ? cam.getLookat() : Point3D.O0;
            Point3D up = cam.getVerticale() != null ? cam.getVerticale() : Point3D.Y;
            if (up.norme() < 1e-5) {
                up = Point3D.Y;
            }

            glu.gluLookAt(
                    eye.getX(), eye.getY(), eye.getZ(),
                    lookAt.getX(), lookAt.getY(), lookAt.getZ(),
                    up.getX(), up.getY(), up.getZ());

            List<Representable> objets;
            try {
                objets = new ArrayList<>(scene.getObjets().getData1d());
            } catch (Exception e) {
                return;
            }

            for (Representable rep : objets) {
                drawRepresentable(gl, scene, eye, rep, scene.texture());
            }
        }

        private static void drawRepresentable(GL2 gl, Scene scene, Point3D camEye, Representable rep,
                ITexture fallbackTex) {
            if (rep == null)
                return;
            ITexture tex = rep.texture() != null ? rep.texture() : fallbackTex;

            if (rep instanceof Polygon) {
                drawPolygon(gl, scene, camEye, (Polygon) rep, tex);
            } else if (rep instanceof TRI) {
                drawTri(gl, scene, camEye, (TRI) rep, tex);
            } else if (rep instanceof TRIObject) {
                drawTriObject(gl, scene, camEye, (TRIObject) rep, tex);
            } else if (rep instanceof TRIGenerable) {
                TRIObject generated = ((TRIGenerable) rep).generate();
                if (generated != null) {
                    drawTriObject(gl, scene, camEye, generated, tex);
                }
            } else if (rep instanceof TRIObjetGenerateur) {
                drawTriGenerateur(gl, scene, camEye, (TRIObjetGenerateur) rep, tex);
            } else if (rep instanceof TRIConteneur) {
                Iterable<TRI> iterable = ((TRIConteneur) rep).iterable();
                if (iterable != null) {
                    for (TRI t : iterable) {
                        drawTri(gl, scene, camEye, t, tex);
                    }
                }
            } else if (rep instanceof ParametricSurface) {
                drawParametricSurface(gl, scene, camEye, (ParametricSurface) rep, tex);
            } else if (rep instanceof LineSegment) {
                drawLineSegment(gl, scene, camEye, (LineSegment) rep, tex);
            } else if (rep instanceof ParametricCurve) {
                drawParametricCurve(gl, scene, camEye, (ParametricCurve) rep, tex);
            } else if (rep instanceof RepresentableConteneur) {
                RepresentableConteneur rc = (RepresentableConteneur) rep;
                try {
                    for (Representable child : rc.getListRepresentable()) {
                        drawRepresentable(gl, scene, camEye, child, tex);
                    }
                } catch (ConcurrentModificationException ignored) {
                }
            }
        }

        /**
         * Applies exact Empty3 texture color and optional
         * {@link Scene#lumiereTotaleCouleur} lighting,
         * matching {@link ZBufferImpl}.
         */
        private static void applyEmpty3Color(GL2 gl, Scene scene, Point3D camEye, ITexture tex, double u, double v,
                Point3D p0, Point3D p1, Point3D p2) {
            int cc = (tex != null) ? tex.getColorAt(u, v) : 0xFFCCCCCC;
            if (scene != null && scene.lumieres() != null && !scene.lumieres().isEmpty() && p0 != null) {
                Point3D n = null;
                if (p1 != null && p2 != null) {
                    n = p2.moins(p0).prodVect(p1.moins(p0)).norme1();
                }
                if (n == null || n.norme() == 0) {
                    n = camEye != null ? p0.moins(camEye) : Point3D.Z;
                } else if (camEye != null && camEye.norme() > 0 && n.norme1().dot(camEye.norme1()) < 0) {
                    n = n.mult(-1);
                }
                cc = scene.lumiereTotaleCouleur(cc | 0xff000000, p0, n);
            } else {
                cc = cc | 0xff000000;
            }

            float r = ((cc >> 16) & 0xFF) / 255.0f;
            float g = ((cc >> 8) & 0xFF) / 255.0f;
            float b = (cc & 0xFF) / 255.0f;
            gl.glColor3f(r, g, b);
        }

        private static void drawPolygon(GL2 gl, Scene scene, Point3D camEye, Polygon poly, ITexture fallbackTex) {
            List<Point3D> pts = poly.getPoints().getData1d();
            if (pts == null || pts.size() < 3)
                return;
            ITexture tex = poly.texture() != null ? poly.texture() : fallbackTex;

            int n = pts.size();
            if (n == 3) {
                Point3D p0 = poly.transformVec(pts.get(0));
                Point3D p1 = poly.transformVec(pts.get(1));
                Point3D p2 = poly.transformVec(pts.get(2));
                gl.glBegin(GL2.GL_TRIANGLES);
                applyEmpty3Color(gl, scene, camEye, tex, 0.5, 0.5, p0, p1, p2);
                emitVertex(gl, p0);
                emitVertex(gl, p1);
                emitVertex(gl, p2);
                gl.glEnd();
            } else if (n == 4) {
                Point3D p0 = poly.transformVec(pts.get(0));
                Point3D p1 = poly.transformVec(pts.get(1));
                Point3D p2 = poly.transformVec(pts.get(2));
                Point3D p3 = poly.transformVec(pts.get(3));
                gl.glBegin(GL2.GL_TRIANGLES);
                applyEmpty3Color(gl, scene, camEye, tex, 0.25, 0.25, p0, p1, p2);
                emitVertex(gl, p0);
                emitVertex(gl, p1);
                emitVertex(gl, p2);

                applyEmpty3Color(gl, scene, camEye, tex, 0.75, 0.75, p0, p2, p3);
                emitVertex(gl, p0);
                emitVertex(gl, p2);
                emitVertex(gl, p3);
                gl.glEnd();
            } else {
                Point3D p0 = poly.transformVec(pts.get(0));
                gl.glBegin(GL2.GL_TRIANGLES);
                for (int i = 1; i < n - 1; i++) {
                    Point3D p1 = poly.transformVec(pts.get(i));
                    Point3D p2 = poly.transformVec(pts.get(i + 1));
                    applyEmpty3Color(gl, scene, camEye, tex, 0.5, 0.5, p0, p1, p2);
                    emitVertex(gl, p0);
                    emitVertex(gl, p1);
                    emitVertex(gl, p2);
                }
                gl.glEnd();
            }
        }

        /**
         * Renders parametric surface mesh with texture and lighting
         */
        private static void drawParametricSurface(GL2 gl, Scene scene, Point3D camEye, ParametricSurface s,
                ITexture fallbackTex) {
            ITexture tex = s.texture() != null ? s.texture() : fallbackTex;
            double startU = s.getStartU();
            double endU = s.getEndU();
            double incrU = s.getIncrU() > 0.1 ? s.getIncrU() : 0.1;
            double startV = s.getStartV();
            double endV = s.getEndV();
            double incrV = s.getIncrV() > 0.1 ? s.getIncrV() : 0.1;

            gl.glBegin(GL2.GL_TRIANGLES);
            for (double u = startU; u + incrU <= endU; u += incrU) {
                for (double v = startV; v + incrV <= endV; v += incrV) {
                    double u2 = u + incrU;
                    double v2 = v + incrV;
                    if (u2 >= endU - incrU && s.getTerminalU() != null && s.getTerminalU().getElem() != null) {
                        Point3D pt = s.getTerminalU().getElem().result(new Point3D(u2, v2, 0.0));
                        u2 = pt.get(0);
                        v2 = pt.get(1);
                    }
                    if (v2 >= endV - incrV && s.getTerminalV() != null && s.getTerminalV().getElem() != null) {
                        Point3D pt = s.getTerminalV().getElem().result(new Point3D(u2, v2, 0.0));
                        u2 = pt.get(0);
                        v2 = pt.get(1);
                    }

                    Point3D p00 = s.transformVec(s.calculerPoint3D(u, v));
                    Point3D p10 = s.transformVec(s.calculerPoint3D(u2, v));
                    Point3D p11 = s.transformVec(s.calculerPoint3D(u2, v2));
                    Point3D p01 = s.transformVec(s.calculerPoint3D(u, v2));

                    if (p00 == null || p10 == null || p11 == null || p01 == null)
                        continue;

                    double uMid = 0.5 * (u + u2);
                    double vMid = 0.5 * (v + v2);

                    applyEmpty3Color(gl, scene, camEye, tex, uMid, vMid, p00, p10, p11);
                    emitVertex(gl, p00);
                    emitVertex(gl, p10);
                    emitVertex(gl, p11);

                    applyEmpty3Color(gl, scene, camEye, tex, uMid, vMid, p00, p11, p01);
                    emitVertex(gl, p00);
                    emitVertex(gl, p11);
                    emitVertex(gl, p01);
                }
            }
            gl.glEnd();
        }

        private static void drawTri(GL2 gl, Scene scene, Point3D camEye, TRI tri, ITexture fallbackTex) {
            if (tri == null || tri.getSommet() == null)
                return;
            List<Point3D> pts = tri.getSommet().getData1d();
            if (pts == null || pts.size() < 3)
                return;
            ITexture tex = tri.texture() != null ? tri.texture() : fallbackTex;
            Point3D p0 = pts.get(0);
            Point3D p1 = pts.get(1);
            Point3D p2 = pts.get(2);
            gl.glBegin(GL2.GL_TRIANGLES);
            applyEmpty3Color(gl, scene, camEye, tex, 0.5, 0.5, p0, p1, p2);
            emitVertex(gl, p0);
            emitVertex(gl, p1);
            emitVertex(gl, p2);
            gl.glEnd();
        }

        private static void drawTriObject(GL2 gl, Scene scene, Point3D camEye, TRIObject obj, ITexture fallbackTex) {
            if (obj == null || obj.getTriangles() == null)
                return;
            for (TRI t : obj.getTriangles()) {
                drawTri(gl, scene, camEye, t, fallbackTex);
            }
        }

        private static void drawTriGenerateur(GL2 gl, Scene scene, Point3D camEye, TRIObjetGenerateur gen,
                ITexture fallbackTex) {
            if (gen == null)
                return;
            TRI[] tris = new TRI[2];
            for (int i = 0; i < gen.getMaxX(); i++) {
                for (int j = 0; j < gen.getMaxY(); j++) {
                    tris[0] = new TRI(Point3D.INFINI, Point3D.INFINI, Point3D.INFINI);
                    tris[1] = new TRI(Point3D.INFINI, Point3D.INFINI, Point3D.INFINI);
                    gen.getTris(i, j, tris);
                    drawTri(gl, scene, camEye, tris[0], fallbackTex);
                    drawTri(gl, scene, camEye, tris[1], fallbackTex);
                }
            }
        }

        private static void drawLineSegment(GL2 gl, Scene scene, Point3D camEye, LineSegment seg,
                ITexture fallbackTex) {
            if (seg == null)
                return;
            Point3D p1 = seg.getOrigine();
            Point3D p2 = seg.getExtremite();
            if (p1 == null || p2 == null)
                return;
            ITexture tex = seg.texture() != null ? seg.texture() : fallbackTex;
            applyEmpty3Color(gl, scene, camEye, tex, 0.5, 0.5, p1, p2, null);
            gl.glBegin(GL2.GL_LINES);
            emitVertex(gl, p1);
            emitVertex(gl, p2);
            gl.glEnd();
        }

        private static void drawParametricCurve(GL2 gl, Scene scene, Point3D camEye, ParametricCurve curve,
                ITexture fallbackTex) {
            if (curve == null)
                return;
            ITexture tex = curve.texture() != null ? curve.texture() : fallbackTex;
            double start = curve.start();
            double end = curve.endU();
            double step = (curve.getIncrU() != null && curve.getIncrU().getElem() != null
                    && curve.getIncrU().getElem() > 1e-4)
                            ? curve.getIncrU().getElem()
                            : 0.05;
            applyEmpty3Color(gl, scene, camEye, tex, 0.5, 0.5, null, null, null);
            gl.glBegin(GL2.GL_LINE_STRIP);
            for (double t = start; t <= end + 1e-7; t += step) {
                Point3D p = curve.calculerPoint3D(Math.min(end, t));
                if (p != null) {
                    emitVertex(gl, p);
                }
            }
            gl.glEnd();
        }

        private static void emitVertex(GL2 gl, Point3D p) {
            if (p != null) {
                gl.glVertex3d(p.getX(), p.getY(), p.getZ());
            }
        }
    }

    /**
     * MODEL 3: Hardware-accelerated LWJGL 3 Renderer ({@link GLFW} +
     * {@link GL11}/{@link GL30} + {@link VK10} Vulkan GPU context)
     * operating on an Empty3 {@link Scene} and {@link Camera}.
     * Probes the system Vulkan physical GPU via {@link VK10#vkCreateInstance} /
     * {@link VK10#vkEnumeratePhysicalDevices}
     * and renders the 3D scene via an offscreen GLFW/OpenGL Framebuffer Object
     * (FBO) with 24-bit depth buffer,
     * allowing seamless real-time display inside Swing as well as headless batch
     * exports.
     */
    public static class LwjglSceneRenderer implements GameSceneRenderer {
        private long glfwWindow = 0L;
        private org.lwjgl.opengl.GLCapabilities glCaps = null;
        private int fboId = 0;
        private int colorTexId = 0;
        private int depthRboId = 0;
        private int fboWidth = -1;
        private int fboHeight = -1;
        private java.nio.ByteBuffer readPixelsBuffer = null;

        private boolean vulkanChecked = false;
        private VkInstance vkInstance = null;
        private String vulkanDeviceSummary = "LWJGL 3 (OpenGL / Vulkan)";

        @Override
        public RenderBackendType getBackendType() {
            return RenderBackendType.LWJGL_SCENE;
        }

        public synchronized String getVulkanDeviceSummary() {
            if (!vulkanChecked) {
                probeVulkanHardware();
            }
            return vulkanDeviceSummary;
        }

        private void probeVulkanHardware() {
            vulkanChecked = true;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                VkApplicationInfo appInfo = VkApplicationInfo.calloc(stack)
                        .sType(VK10.VK_STRUCTURE_TYPE_APPLICATION_INFO)
                        .pApplicationName(stack.UTF8("Empty3-InteractiveHumanRenderer2"))
                        .applicationVersion(VK10.VK_MAKE_VERSION(1, 0, 0))
                        .pEngineName(stack.UTF8("Empty3-LWJGL3"))
                        .engineVersion(VK10.VK_MAKE_VERSION(1, 0, 0))
                        .apiVersion(VK10.VK_API_VERSION_1_0);

                VkInstanceCreateInfo createInfo = VkInstanceCreateInfo.calloc(stack)
                        .sType(VK10.VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO)
                        .pApplicationInfo(appInfo);

                PointerBuffer pInstance = stack.mallocPointer(1);
                int err = VK10.vkCreateInstance(createInfo, null, pInstance);
                if (err == VK10.VK_SUCCESS) {
                    vkInstance = new VkInstance(pInstance.get(0), createInfo);
                    java.nio.IntBuffer pDeviceCount = stack.mallocInt(1);
                    if (VK10.vkEnumeratePhysicalDevices(vkInstance, pDeviceCount, null) == VK10.VK_SUCCESS
                            && pDeviceCount.get(0) > 0) {
                        PointerBuffer pDevices = stack.mallocPointer(pDeviceCount.get(0));
                        VK10.vkEnumeratePhysicalDevices(vkInstance, pDeviceCount, pDevices);
                        VkPhysicalDevice physDev = new VkPhysicalDevice(pDevices.get(0), vkInstance);
                        VkPhysicalDeviceProperties props = VkPhysicalDeviceProperties.calloc(stack);
                        VK10.vkGetPhysicalDeviceProperties(physDev, props);
                        int apiVer = props.apiVersion();
                        String gpuName = props.deviceNameString();
                        vulkanDeviceSummary = String.format("Vulkan %d.%d (%s) + LWJGL GL",
                                VK10.VK_VERSION_MAJOR(apiVer), VK10.VK_VERSION_MINOR(apiVer), gpuName);
                        System.out.println("[LwjglSceneRenderer] Detected Vulkan GPU: " + vulkanDeviceSummary);
                    } else {
                        vulkanDeviceSummary = "Vulkan Instance Active + LWJGL OpenGL";
                    }
                } else {
                    vulkanDeviceSummary = "LWJGL OpenGL (Vulkan driver code " + err + ")";
                }
            } catch (Throwable t) {
                vulkanDeviceSummary = "LWJGL OpenGL Hardware Context";
            }
        }

        private void ensureGlfwAndFbo(int width, int height) {
            if (!vulkanChecked) {
                probeVulkanHardware();
            }
            if (glfwWindow == 0L) {
                if (!GLFW.glfwInit()) {
                    throw new IllegalStateException("Unable to initialize GLFW for LWJGL 3 renderer");
                }
                GLFW.glfwDefaultWindowHints();
                GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
                GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_FALSE);
                GLFW.glfwWindowHint(GLFW.GLFW_DEPTH_BITS, 24);
                glfwWindow = GLFW.glfwCreateWindow(Math.max(1, width), Math.max(1, height), "Empty3-LWJGL3", 0L, 0L);
                if (glfwWindow == 0L) {
                    throw new IllegalStateException("Failed to create hidden GLFW window for LWJGL 3 renderer");
                }
                GLFW.glfwMakeContextCurrent(glfwWindow);
                glCaps = org.lwjgl.opengl.GL.createCapabilities();
            } else {
                GLFW.glfwMakeContextCurrent(glfwWindow);
                org.lwjgl.opengl.GL.setCapabilities(glCaps);
            }

            if (fboId == 0 || fboWidth != width || fboHeight != height) {
                if (fboId != 0) {
                    GL30.glDeleteFramebuffers(fboId);
                    GL11.glDeleteTextures(colorTexId);
                    GL30.glDeleteRenderbuffers(depthRboId);
                }
                fboWidth = width;
                fboHeight = height;

                fboId = GL30.glGenFramebuffers();
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fboId);

                colorTexId = GL11.glGenTextures();
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, colorTexId);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0,
                        GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (java.nio.ByteBuffer) null);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
                GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D,
                        colorTexId, 0);

                depthRboId = GL30.glGenRenderbuffers();
                GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, depthRboId);
                GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, GL30.GL_DEPTH_COMPONENT24, width, height);
                GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_RENDERBUFFER,
                        depthRboId);

                int status = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
                if (status != GL30.GL_FRAMEBUFFER_COMPLETE) {
                    throw new IllegalStateException("LWJGL 3 FBO incomplete, status=" + status);
                }
                readPixelsBuffer = BufferUtils.createByteBuffer(width * height * 4);
            } else {
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fboId);
            }
        }

        @Override
        public synchronized BufferedImage renderScene(Scene scene, Camera camera, int width, int height) {
            int w = Math.max(1, width);
            int h = Math.max(1, height);
            if (scene == null) {
                return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            }
            try {
                ensureGlfwAndFbo(w, h);
                drawSceneLwjglOpenGL(scene, camera, w, h);
                GL11.glFlush();
                GL11.glFinish();

                readPixelsBuffer.clear();
                GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
                GL11.glReadPixels(0, 0, w, h, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, readPixelsBuffer);

                BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                int[] rgbLine = new int[w];
                for (int y = 0; y < h; y++) {
                    int srcRow = (h - 1 - y) * w * 4;
                    for (int x = 0; x < w; x++) {
                        int idx = srcRow + x * 4;
                        int r = readPixelsBuffer.get(idx) & 0xFF;
                        int g = readPixelsBuffer.get(idx + 1) & 0xFF;
                        int b = readPixelsBuffer.get(idx + 2) & 0xFF;
                        rgbLine[x] = (0xFF << 24) | (r << 16) | (g << 8) | b;
                    }
                    out.setRGB(0, y, w, 1, rgbLine, 0, w);
                }
                return out;
            } catch (Throwable t) {
                System.err.println("[LwjglSceneRenderer] LWJGL fallback to ZBufferImpl: " + t.getMessage());
                return zBufferSceneRenderer.renderScene(scene, camera, w, h);
            } finally {
                if (glfwWindow != 0L) {
                    try {
                        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
                        GLFW.glfwMakeContextCurrent(0L);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        @Override
        public synchronized void dispose() {
            try {
                if (glfwWindow != 0L) {
                    GLFW.glfwMakeContextCurrent(glfwWindow);
                    org.lwjgl.opengl.GL.setCapabilities(glCaps);
                    if (fboId != 0) {
                        GL30.glDeleteFramebuffers(fboId);
                        GL11.glDeleteTextures(colorTexId);
                        GL30.glDeleteRenderbuffers(depthRboId);
                        fboId = 0;
                    }
                    GLFW.glfwMakeContextCurrent(0L);
                    GLFW.glfwDestroyWindow(glfwWindow);
                    glfwWindow = 0L;
                }
                if (vkInstance != null) {
                    VK10.vkDestroyInstance(vkInstance, null);
                    vkInstance = null;
                }
            } catch (Throwable ignored) {
            }
        }

        private static void drawSceneLwjglOpenGL(Scene scene, Camera camera, int width, int height) {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glShadeModel(GL11.GL_FLAT);
            GL11.glHint(GL11.GL_PERSPECTIVE_CORRECTION_HINT, GL11.GL_NICEST);

            if (scene != null && scene.texture() != null) {
                int bgRgb = scene.texture().getColorAt(0.5, 0.5);
                float r = ((bgRgb >> 16) & 0xFF) / 255.0f;
                float g = ((bgRgb >> 8) & 0xFF) / 255.0f;
                float b = (bgRgb & 0xFF) / 255.0f;
                GL11.glClearColor(r, g, b, 1.0f);
            } else {
                GL11.glClearColor(0.55f, 0.78f, 0.96f, 1.0f);
            }

            GL11.glViewport(0, 0, width, height);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

            Camera cam = (camera != null) ? camera : scene.cameraActive();
            if (cam == null) {
                cam = new Camera(new Point3D(0.0, 1.5, -3.5), new Point3D(0.0, 0.9, 0.5), Point3D.Y);
            }

            double angleY = (cam.getAngleY() != null && cam.getAngleY() > 1e-4) ? cam.getAngleY() : (Math.PI / 4.0);
            double angleX = Math.atan(Math.tan(angleY) * width / (double) height);
            double near = 0.1;
            double far = 1000.0;
            double halfW = near * Math.tan(angleX);
            double halfH = near * Math.tan(angleY);

            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glLoadIdentity();
            GL11.glFrustum(-halfW, halfW, -halfH, halfH, near, far);
            GL11.glScalef(-1.0f, 1.0f, 1.0f);

            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glLoadIdentity();

            Point3D eye = cam.getEye() != null ? cam.getEye() : new Point3D(0.0, 1.5, -3.5);
            Point3D lookAt = cam.getLookat() != null ? cam.getLookat() : Point3D.O0;
            Point3D up = cam.getVerticale() != null ? cam.getVerticale() : Point3D.Y;
            if (up.norme() < 1e-5) {
                up = Point3D.Y;
            }

            applyLookAtLwjgl(eye, lookAt, up);

            List<Representable> objets;
            try {
                objets = new ArrayList<>(scene.getObjets().getData1d());
            } catch (Exception e) {
                return;
            }

            for (Representable rep : objets) {
                drawRepresentableLwjgl(scene, eye, rep, scene.texture());
            }
        }

        private static void applyLookAtLwjgl(Point3D eye, Point3D center, Point3D upVec) {
            double fx = center.getX() - eye.getX();
            double fy = center.getY() - eye.getY();
            double fz = center.getZ() - eye.getZ();
            double fLen = Math.sqrt(fx * fx + fy * fy + fz * fz);
            if (fLen > 1e-9) {
                fx /= fLen;
                fy /= fLen;
                fz /= fLen;
            }

            double ux = upVec.getX();
            double uy = upVec.getY();
            double uz = upVec.getZ();

            // s = f x up
            double sx = fy * uz - fz * uy;
            double sy = fz * ux - fx * uz;
            double sz = fx * uy - fy * ux;
            double sLen = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (sLen > 1e-9) {
                sx /= sLen;
                sy /= sLen;
                sz /= sLen;
            }

            // u = s x f
            double upX = sy * fz - sz * fy;
            double upY = sz * fx - sx * fz;
            double upZ = sx * fy - sy * fx;

            double[] m = new double[] {
                    sx, upX, -fx, 0.0,
                    sy, upY, -fy, 0.0,
                    sz, upZ, -fz, 0.0,
                    0.0, 0.0, 0.0, 1.0
            };
            GL11.glMultMatrixd(m);
            GL11.glTranslated(-eye.getX(), -eye.getY(), -eye.getZ());
        }

        private static void drawRepresentableLwjgl(Scene scene, Point3D camEye, Representable rep,
                ITexture fallbackTex) {
            if (rep == null)
                return;
            ITexture tex = rep.texture() != null ? rep.texture() : fallbackTex;

            if (rep instanceof Polygon) {
                drawPolygonLwjgl(scene, camEye, (Polygon) rep, tex);
            } else if (rep instanceof TRI) {
                drawTriLwjgl(scene, camEye, (TRI) rep, tex);
            } else if (rep instanceof TRIObject) {
                TRIObject obj = (TRIObject) rep;
                if (obj.getTriangles() != null) {
                    for (TRI t : obj.getTriangles()) {
                        drawTriLwjgl(scene, camEye, t, tex);
                    }
                }
            } else if (rep instanceof TRIGenerable) {
                TRIObject generated = ((TRIGenerable) rep).generate();
                if (generated != null && generated.getTriangles() != null) {
                    for (TRI t : generated.getTriangles()) {
                        drawTriLwjgl(scene, camEye, t, tex);
                    }
                }
            } else if (rep instanceof TRIObjetGenerateur) {
                TRIObjetGenerateur gen = (TRIObjetGenerateur) rep;
                TRI[] tris = new TRI[2];
                for (int i = 0; i < gen.getMaxX(); i++) {
                    for (int j = 0; j < gen.getMaxY(); j++) {
                        tris[0] = new TRI(Point3D.INFINI, Point3D.INFINI, Point3D.INFINI);
                        tris[1] = new TRI(Point3D.INFINI, Point3D.INFINI, Point3D.INFINI);
                        gen.getTris(i, j, tris);
                        drawTriLwjgl(scene, camEye, tris[0], tex);
                        drawTriLwjgl(scene, camEye, tris[1], tex);
                    }
                }
            } else if (rep instanceof TRIConteneur) {
                Iterable<TRI> iterable = ((TRIConteneur) rep).iterable();
                if (iterable != null) {
                    for (TRI t : iterable) {
                        drawTriLwjgl(scene, camEye, t, tex);
                    }
                }
            } else if (rep instanceof ParametricSurface) {
                drawParametricSurfaceLwjgl(scene, camEye, (ParametricSurface) rep, tex);
            } else if (rep instanceof LineSegment) {
                LineSegment seg = (LineSegment) rep;
                Point3D p1 = seg.getOrigine();
                Point3D p2 = seg.getExtremite();
                if (p1 != null && p2 != null) {
                    applyEmpty3ColorLwjgl(scene, camEye, tex, 0.5, 0.5, p1, p2, null);
                    GL11.glBegin(GL11.GL_LINES);
                    emitVertexLwjgl(p1);
                    emitVertexLwjgl(p2);
                    GL11.glEnd();
                }
            } else if (rep instanceof ParametricCurve) {
                ParametricCurve curve = (ParametricCurve) rep;
                double start = curve.start();
                double end = curve.endU();
                double step = (curve.getIncrU() != null && curve.getIncrU().getElem() != null
                        && curve.getIncrU().getElem() > 1e-4)
                                ? curve.getIncrU().getElem()
                                : 0.05;
                applyEmpty3ColorLwjgl(scene, camEye, tex, 0.5, 0.5, null, null, null);
                GL11.glBegin(GL11.GL_LINE_STRIP);
                for (double t = start; t <= end + 1e-7; t += step) {
                    emitVertexLwjgl(curve.calculerPoint3D(Math.min(end, t)));
                }
                GL11.glEnd();
            } else if (rep instanceof RepresentableConteneur) {
                RepresentableConteneur rc = (RepresentableConteneur) rep;
                try {
                    for (Representable child : rc.getListRepresentable()) {
                        drawRepresentableLwjgl(scene, camEye, child, tex);
                    }
                } catch (ConcurrentModificationException ignored) {
                }
            }
        }

        private static void applyEmpty3ColorLwjgl(Scene scene, Point3D camEye, ITexture tex, double u, double v,
                Point3D p0, Point3D p1, Point3D p2) {
            int cc = (tex != null) ? tex.getColorAt(u, v) : 0xFFCCCCCC;
            if (scene != null && scene.lumieres() != null && !scene.lumieres().isEmpty() && p0 != null) {
                Point3D n = null;
                if (p1 != null && p2 != null) {
                    n = p2.moins(p0).prodVect(p1.moins(p0)).norme1();
                }
                if (n == null || n.norme() == 0) {
                    n = camEye != null ? p0.moins(camEye) : Point3D.Z;
                } else if (camEye != null && camEye.norme() > 0 && n.norme1().dot(camEye.norme1()) < 0) {
                    n = n.mult(-1);
                }
                cc = scene.lumiereTotaleCouleur(cc | 0xff000000, p0, n);
            } else {
                cc = cc | 0xff000000;
            }
            float r = ((cc >> 16) & 0xFF) / 255.0f;
            float g = ((cc >> 8) & 0xFF) / 255.0f;
            float b = (cc & 0xFF) / 255.0f;
            GL11.glColor3f(r, g, b);
        }

        private static void drawPolygonLwjgl(Scene scene, Point3D camEye, Polygon poly, ITexture fallbackTex) {
            List<Point3D> pts = poly.getPoints().getData1d();
            if (pts == null || pts.size() < 3)
                return;
            ITexture tex = poly.texture() != null ? poly.texture() : fallbackTex;
            int n = pts.size();
            if (n == 3) {
                Point3D p0 = poly.transformVec(pts.get(0));
                Point3D p1 = poly.transformVec(pts.get(1));
                Point3D p2 = poly.transformVec(pts.get(2));
                GL11.glBegin(GL11.GL_TRIANGLES);
                applyEmpty3ColorLwjgl(scene, camEye, tex, 0.5, 0.5, p0, p1, p2);
                emitVertexLwjgl(p0);
                emitVertexLwjgl(p1);
                emitVertexLwjgl(p2);
                GL11.glEnd();
            } else if (n == 4) {
                Point3D p0 = poly.transformVec(pts.get(0));
                Point3D p1 = poly.transformVec(pts.get(1));
                Point3D p2 = poly.transformVec(pts.get(2));
                Point3D p3 = poly.transformVec(pts.get(3));
                GL11.glBegin(GL11.GL_TRIANGLES);
                applyEmpty3ColorLwjgl(scene, camEye, tex, 0.25, 0.25, p0, p1, p2);
                emitVertexLwjgl(p0);
                emitVertexLwjgl(p1);
                emitVertexLwjgl(p2);
                applyEmpty3ColorLwjgl(scene, camEye, tex, 0.75, 0.75, p0, p2, p3);
                emitVertexLwjgl(p0);
                emitVertexLwjgl(p2);
                emitVertexLwjgl(p3);
                GL11.glEnd();
            } else {
                Point3D p0 = poly.transformVec(pts.get(0));
                GL11.glBegin(GL11.GL_TRIANGLES);
                for (int i = 1; i < n - 1; i++) {
                    Point3D p1 = poly.transformVec(pts.get(i));
                    Point3D p2 = poly.transformVec(pts.get(i + 1));
                    applyEmpty3ColorLwjgl(scene, camEye, tex, 0.5, 0.5, p0, p1, p2);
                    emitVertexLwjgl(p0);
                    emitVertexLwjgl(p1);
                    emitVertexLwjgl(p2);
                }
                GL11.glEnd();
            }
        }

        private static void drawTriLwjgl(Scene scene, Point3D camEye, TRI tri, ITexture fallbackTex) {
            if (tri == null || tri.getSommet() == null)
                return;
            List<Point3D> pts = tri.getSommet().getData1d();
            if (pts == null || pts.size() < 3)
                return;
            ITexture tex = tri.texture() != null ? tri.texture() : fallbackTex;
            Point3D p0 = pts.get(0);
            Point3D p1 = pts.get(1);
            Point3D p2 = pts.get(2);
            GL11.glBegin(GL11.GL_TRIANGLES);
            applyEmpty3ColorLwjgl(scene, camEye, tex, 0.5, 0.5, p0, p1, p2);
            emitVertexLwjgl(p0);
            emitVertexLwjgl(p1);
            emitVertexLwjgl(p2);
            GL11.glEnd();
        }

        private static void drawParametricSurfaceLwjgl(Scene scene, Point3D camEye, ParametricSurface s,
                ITexture fallbackTex) {
            ITexture tex = s.texture() != null ? s.texture() : fallbackTex;
            double startU = s.getStartU();
            double endU = s.getEndU();
            double incrU = s.getIncrU() > 0.1 ? s.getIncrU() : 0.1;
            double startV = s.getStartV();
            double endV = s.getEndV();
            double incrV = s.getIncrV() > 0.1 ? s.getIncrV() : 0.1;

            GL11.glBegin(GL11.GL_TRIANGLES);
            for (double u = startU; u + incrU <= endU; u += incrU) {
                for (double v = startV; v + incrV <= endV; v += incrV) {
                    double u2 = u + incrU;
                    double v2 = v + incrV;
                    if (u2 >= endU - incrU && s.getTerminalU() != null && s.getTerminalU().getElem() != null) {
                        Point3D pt = s.getTerminalU().getElem().result(new Point3D(u2, v2, 0.0));
                        u2 = pt.get(0);
                        v2 = pt.get(1);
                    }
                    if (v2 >= endV - incrV && s.getTerminalV() != null && s.getTerminalV().getElem() != null) {
                        Point3D pt = s.getTerminalV().getElem().result(new Point3D(u2, v2, 0.0));
                        u2 = pt.get(0);
                        v2 = pt.get(1);
                    }

                    Point3D p00 = s.transformVec(s.calculerPoint3D(u, v));
                    Point3D p10 = s.transformVec(s.calculerPoint3D(u2, v));
                    Point3D p11 = s.transformVec(s.calculerPoint3D(u2, v2));
                    Point3D p01 = s.transformVec(s.calculerPoint3D(u, v2));

                    if (p00 == null || p10 == null || p11 == null || p01 == null)
                        continue;

                    double uMid = 0.5 * (u + u2);
                    double vMid = 0.5 * (v + v2);

                    applyEmpty3ColorLwjgl(scene, camEye, tex, uMid, vMid, p00, p10, p11);
                    emitVertexLwjgl(p00);
                    emitVertexLwjgl(p10);
                    emitVertexLwjgl(p11);

                    applyEmpty3ColorLwjgl(scene, camEye, tex, uMid, vMid, p00, p11, p01);
                    emitVertexLwjgl(p00);
                    emitVertexLwjgl(p11);
                    emitVertexLwjgl(p01);
                }
            }
            GL11.glEnd();
        }

        private static void emitVertexLwjgl(Point3D p) {
            if (p != null) {
                GL11.glVertex3d(p.getX(), p.getY(), p.getZ());
            }
        }
    }

    /**
     * Factory and active renderer holder for batch exports and CLI commands.
     */
    private static volatile RenderBackendType activeRenderBackend = RenderBackendType.ZBUFFER_SCENE;
    private static final ZBufferSceneRenderer zBufferSceneRenderer = new ZBufferSceneRenderer();
    private static final JoglSceneRenderer joglSceneRenderer = new JoglSceneRenderer();
    private static final LwjglSceneRenderer lwjglSceneRenderer = new LwjglSceneRenderer();

    public static GameSceneRenderer getRenderer(RenderBackendType type) {
        if (type == RenderBackendType.JOGL_OPENGL_SCENE) {
            return joglSceneRenderer;
        } else if (type == RenderBackendType.LWJGL_SCENE) {
            return lwjglSceneRenderer;
        }
        return zBufferSceneRenderer;
    }

    public static GameSceneRenderer getActiveRenderer() {
        return getRenderer(activeRenderBackend);
    }

    public static RenderBackendType getActiveRenderBackend() {
        return activeRenderBackend;
    }

    public static void setActiveRenderBackend(RenderBackendType backend) {
        if (backend != null) {
            activeRenderBackend = backend;
        }
    }

    // =========================================================================
    // 9. INTERACTIVE GAME WINDOW (SWING GUI CONTROLLER WITH DUAL RENDERERS)
    // =========================================================================

    public static class InteractiveGameWindow extends JFrame {
        private static final String CARD_ZBUFFER = "ZBUFFER_CARD";
        private static final String CARD_JOGL = "JOGL_CARD";

        private final CharacterController character;
        private final PoseTransitionController animator;
        private final CardLayout viewportLayout = new CardLayout();
        private final JPanel viewportContainer = new JPanel(viewportLayout);
        private final RenderCanvas zBufferCanvas;
        private GLJPanel joglPanel;
        private final JoglSceneRenderer windowJoglRenderer = new JoglSceneRenderer();

        private final int renderWidth;
        private final int renderHeight;
        private final AtomicBoolean running = new AtomicBoolean(true);

        private final Set<Integer> activeKeys = ConcurrentHashMap.newKeySet();
        private volatile double fps = 0.0;
        private volatile RenderBackendType renderBackend;

        // Smooth camera tracking state
        private Point3D smoothCamEye = null;
        private Point3D smoothCamTarget = null;
        private int cameraMode = 0; // 0 = Smart Auto Chase, 1 = Close Follow, 2 = Scenic Garden & House Overview
        private boolean showRoof = true;

        public InteractiveGameWindow(CharacterController character, PoseTransitionController animator, int width,
                int height) {
            this(character, animator, width, height, getActiveRenderBackend());
        }

        public InteractiveGameWindow(CharacterController character, PoseTransitionController animator, int width,
                int height, RenderBackendType initialBackend) {
            super("Empty3 - Interactive Human in House & Garden");
            this.character = character;
            this.animator = animator;
            this.renderWidth = width;
            this.renderHeight = height;
            this.renderBackend = (initialBackend != null) ? initialBackend : RenderBackendType.ZBUFFER_SCENE;

            this.viewportContainer.setPreferredSize(new Dimension(width, height));

            // 1. ZBufferImpl + Scene Canvas
            this.zBufferCanvas = new RenderCanvas();
            this.zBufferCanvas.setPreferredSize(new Dimension(width, height));
            this.viewportContainer.add(zBufferCanvas, CARD_ZBUFFER);

            // 2. OpenGL (JOGL) + Scene GLJPanel
            initJoglViewport(width, height);

            this.getContentPane().add(viewportContainer, BorderLayout.CENTER);
            applyRenderBackendView();

            this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            this.setResizable(false);
            this.pack();
            this.setLocationRelativeTo(null);

            setupKeyboard();
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    running.set(false);
                    joglSceneRenderer.dispose();
                    lwjglSceneRenderer.dispose();
                }
            });
            startRenderLoop();
        }

        private void initJoglViewport(int width, int height) {
            try {
                GLCapabilities caps = JoglSceneRenderer.createDefaultGLCapabilities();
                joglPanel = new GLJPanel(caps) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        drawHudOverlay((Graphics2D) g);
                    }
                };
                joglPanel.setPreferredSize(new Dimension(width, height));
                joglPanel.setFocusable(false);
                joglPanel.addGLEventListener(windowJoglRenderer);
                viewportContainer.add(joglPanel, CARD_JOGL);
            } catch (Throwable t) {
                System.err.println("[InteractiveGameWindow] JOGL GLJPanel unavailable, using offscreen/ZBuffer canvas: "
                        + t.getMessage());
                joglPanel = null;
            }
        }

        public synchronized void setRenderBackend(RenderBackendType backend) {
            if (backend == null)
                return;
            this.renderBackend = backend;
            setActiveRenderBackend(backend);
            SwingUtilities.invokeLater(this::applyRenderBackendView);
        }

        public RenderBackendType getRenderBackend() {
            return renderBackend;
        }

        public void toggleRenderBackend() {
            setRenderBackend(renderBackend.next());
            System.out.println("Switched Render Model to: " + renderBackend.getDisplayName());
        }

        private void applyRenderBackendView() {
            if (renderBackend == RenderBackendType.JOGL_OPENGL_SCENE && joglPanel != null) {
                viewportLayout.show(viewportContainer, CARD_JOGL);
            } else {
                viewportLayout.show(viewportContainer, CARD_ZBUFFER);
            }
            setTitle("Empty3 - Interactive Human [" + renderBackend.getDisplayName() + "]");
            requestFocusInWindow();
        }

        private void setupKeyboard() {
            KeyAdapter keyAdapter = new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    activeKeys.add(e.getKeyCode());
                    handleSingleKeyTriggers(e.getKeyCode());
                }

                @Override
                public void keyReleased(KeyEvent e) {
                    activeKeys.remove(e.getKeyCode());
                }
            };
            addKeyListener(keyAdapter);

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    activeKeys.clear();
                }
            });
        }

        private void handleSingleKeyTriggers(int keyCode) {
            switch (keyCode) {
                case KeyEvent.VK_1:
                    character.cancelNavigation();
                    animator.transitionTo("stand", 0.65);
                    break;
                case KeyEvent.VK_2:
                    character.cancelNavigation();
                    animator.transitionTo("hands_up", 0.65);
                    break;
                case KeyEvent.VK_3:
                    character.cancelNavigation();
                    animator.transitionTo("sit", 0.75);
                    break;
                case KeyEvent.VK_4:
                    character.cancelNavigation();
                    animator.transitionTo("lie_down", 0.95);
                    break;
                case KeyEvent.VK_5:
                    character.cancelNavigation();
                    animator.transitionTo("walk", 0.45);
                    break;
                case KeyEvent.VK_6:
                    character.cancelNavigation();
                    animator.transitionTo("run", 0.45);
                    break;
                case KeyEvent.VK_C:
                    character.cancelNavigation();
                    animator.transitionTo("crouch", 0.60);
                    break;
                case KeyEvent.VK_Z:
                    character.cancelNavigation();
                    animator.transitionTo("lie_down", 0.95);
                    break;
                case KeyEvent.VK_SPACE:
                    character.cancelNavigation();
                    animator.transitionTo("stand", 0.55);
                    break;
                case KeyEvent.VK_H:
                    character.walkIntoHouse();
                    break;
                case KeyEvent.VK_G:
                    character.walkIntoGarden();
                    break;
                case KeyEvent.VK_B:
                    character.walkAndSit();
                    break;
                case KeyEvent.VK_K:
                    character.walkToVillage();
                    break;
                case KeyEvent.VK_L:
                    character.walkToHotel();
                    break;
                case KeyEvent.VK_O:
                    character.toggleDoor();
                    break;
                case KeyEvent.VK_V:
                    cameraMode = (cameraMode + 1) % 4;
                    break;
                case KeyEvent.VK_T:
                    showRoof = !showRoof;
                    break;
                case KeyEvent.VK_M:
                    toggleRenderBackend();
                    break;
                case KeyEvent.VK_F1:
                    setRenderBackend(RenderBackendType.ZBUFFER_SCENE);
                    break;
                case KeyEvent.VK_F2:
                    setRenderBackend(RenderBackendType.JOGL_OPENGL_SCENE);
                    break;
                case KeyEvent.VK_F3:
                    setRenderBackend(RenderBackendType.LWJGL_SCENE);
                    break;
                case KeyEvent.VK_R:
                    character.cancelNavigation();
                    character.setPosition(new Point3D(0.0, 0.0, -0.5));
                    character.setYaw(0.0);
                    animator.transitionTo("stand", 0.5);
                    break;
            }
        }

        private void updatePhysics(double deltaSeconds) {
            boolean sprinting = activeKeys.contains(KeyEvent.VK_SHIFT);
            double speedMultiplier = sprinting ? 1.95 : 1.0;

            boolean moveForward = activeKeys.contains(KeyEvent.VK_W) || activeKeys.contains(KeyEvent.VK_UP);
            boolean moveBackward = activeKeys.contains(KeyEvent.VK_S) || activeKeys.contains(KeyEvent.VK_DOWN);
            boolean turnLeft = activeKeys.contains(KeyEvent.VK_A) || activeKeys.contains(KeyEvent.VK_LEFT);
            boolean turnRight = activeKeys.contains(KeyEvent.VK_D) || activeKeys.contains(KeyEvent.VK_RIGHT);
            boolean strafeLeft = activeKeys.contains(KeyEvent.VK_Q);
            boolean strafeRight = activeKeys.contains(KeyEvent.VK_E);

            double targetForward = 0.0;
            if (moveForward && !moveBackward)
                targetForward = 1.0;
            else if (moveBackward && !moveForward)
                targetForward = -0.75;

            double targetStrafe = 0.0;
            if (strafeLeft && !strafeRight)
                targetStrafe = -1.0;
            else if (strafeRight && !strafeLeft)
                targetStrafe = 1.0;

            double targetTurn = 0.0;
            if (turnLeft && !turnRight)
                targetTurn = -1.0;
            else if (turnRight && !turnLeft)
                targetTurn = 1.0;

            double horizontalSpeed = character.updateSmoothMotion(
                    targetForward, targetStrafe, targetTurn, speedMultiplier, deltaSeconds, animator);

            boolean manualMoving = Math.abs(targetForward) > 0.01 || Math.abs(targetStrafe) > 0.01;
            boolean autoMoving = character.isNavigating() && horizontalSpeed > 0.12;
            boolean isMoving = manualMoving || autoMoving || horizontalSpeed > 0.18;

            // Adapt animation cycle speed smoothly to character velocity
            if (isMoving) {
                if (sprinting && manualMoving) {
                    animator.setCycleSpeed(7.8);
                    animator.transitionTo("run", 0.32);
                } else {
                    double cadence = Math.max(3.4, Math.min(6.2, horizontalSpeed * 3.1));
                    animator.setCycleSpeed(cadence);
                    animator.transitionTo("walk", 0.35);
                }
            } else {
                animator.setCycleSpeed(3.2);
                String targetPose = animator.getTargetPoseName();
                if ("walk".equalsIgnoreCase(targetPose) || "run".equalsIgnoreCase(targetPose)) {
                    animator.transitionTo("stand", 0.45);
                }
            }

            animator.update(deltaSeconds);
            VillagePopulationAndTraffic.INSTANCE.update(deltaSeconds);
        }

        private Camera computeSmoothCamera(double deltaSeconds) {
            Point3D charPos = character.getPosition();
            double yaw = character.getYaw();
            boolean insideHouse = character.isInsideHouse();
            boolean insideHotel = character.isInsideHotel();
            boolean indoors = insideHouse || insideHotel;

            Point3D desiredEye;
            Point3D desiredTarget;

            if (cameraMode == 2) {
                // Scenic overview of Village Main Street, Houses, Cars & Garden
                desiredEye = new Point3D(-6.5, 4.6, -11.5);
                desiredTarget = new Point3D(0.0, 1.1, 1.5);
            } else if (cameraMode == 3) {
                // Scenic overview of the long Hotel Avenue & Grand Hotel where people work
                desiredEye = new Point3D(-6.2, 4.8, -32.0);
                desiredTarget = new Point3D(0.0, 1.8, -46.5);
            } else {
                // Smart Indoor/Outdoor Chase Camera
                double camDist = (cameraMode == 1) ? 1.85 : (indoors ? 1.95 : 3.10);
                double camHeight = (cameraMode == 1) ? 1.18 : (indoors ? 1.22 : 1.38);
                double shoulderOffset = indoors ? 0.18 : 0.32;

                desiredEye = charPos.plus(new Point3D(
                        -camDist * Math.sin(yaw) + shoulderOffset * Math.cos(yaw),
                        camHeight,
                        -camDist * Math.cos(yaw) - shoulderOffset * Math.sin(yaw)));

                // Keep camera inside building walls when character is well inside
                if (insideHouse) {
                    double clampedX = Math.max(HouseAndGardenGeometry.HOUSE_X_MIN + 0.25,
                            Math.min(HouseAndGardenGeometry.HOUSE_X_MAX - 0.25, desiredEye.getX()));
                    double clampedZ = Math.max(HouseAndGardenGeometry.HOUSE_Z_MIN - 1.5,
                            Math.min(HouseAndGardenGeometry.HOUSE_Z_MAX - 0.25, desiredEye.getZ()));
                    desiredEye = new Point3D(clampedX, desiredEye.getY(), clampedZ);
                } else if (insideHotel) {
                    double clampedX = Math.max(HouseAndGardenGeometry.HOTEL_X_MIN + 0.35,
                            Math.min(HouseAndGardenGeometry.HOTEL_X_MAX - 0.35, desiredEye.getX()));
                    double clampedZ = Math.max(HouseAndGardenGeometry.HOTEL_Z_BACK + 0.35,
                            Math.min(HouseAndGardenGeometry.HOTEL_Z_FRONT + 1.5, desiredEye.getZ()));
                    desiredEye = new Point3D(clampedX, desiredEye.getY(), clampedZ);
                }

                desiredTarget = charPos.plus(new Point3D(
                        0.35 * Math.sin(yaw),
                        0.92,
                        0.35 * Math.cos(yaw)));
            }

            if (smoothCamEye == null || smoothCamTarget == null) {
                smoothCamEye = desiredEye;
                smoothCamTarget = desiredTarget;
            } else {
                double camBlend = 1.0 - Math.exp(-6.5 * deltaSeconds);
                smoothCamEye = PoseState.lerp(smoothCamEye, desiredEye, camBlend);
                smoothCamTarget = PoseState.lerp(smoothCamTarget, desiredTarget, camBlend);
            }

            return new Camera(smoothCamEye, smoothCamTarget, Point3D.Y);
        }

        private void startRenderLoop() {
            Thread loopThread = new Thread(() -> {
                long lastTime = System.nanoTime();
                int frameCount = 0;
                long fpsTimer = System.currentTimeMillis();

                while (running.get()) {
                    long now = System.nanoTime();
                    double deltaSeconds = (now - lastTime) / 1_000_000_000.0;
                    lastTime = now;
                    if (deltaSeconds > 0.1)
                        deltaSeconds = 0.1;

                    updatePhysics(deltaSeconds);

                    // Build 3D Scene: House, Garden & Character
                    Scene scene = new Scene();
                    HouseAndGardenGeometry.drawToScene(scene, character.getDoorOpenAngle(), showRoof);

                    PoseState worldPose = character.getWorldPose(animator.getCurrentPose());
                    HumanBodyGeometry.drawToScene(scene, worldPose);

                    Camera camera = computeSmoothCamera(deltaSeconds);
                    scene.cameraActive(camera);

                    // Dispatch to active Rendering Model:
                    // Model 1: ZBufferImpl + Scene
                    // Model 2: OpenGL (JOGL) + Scene
                    // Model 3: LWJGL (OpenGL / Vulkan) + Scene
                    if (renderBackend == RenderBackendType.JOGL_OPENGL_SCENE) {
                        windowJoglRenderer.setActiveSceneAndCamera(scene, camera);
                        if (joglPanel != null) {
                            joglPanel.repaint();
                        } else {
                            BufferedImage frameImage = joglSceneRenderer.renderScene(scene, camera, renderWidth,
                                    renderHeight);
                            zBufferCanvas.updateImage(frameImage);
                        }
                    } else if (renderBackend == RenderBackendType.LWJGL_SCENE) {
                        BufferedImage frameImage = lwjglSceneRenderer.renderScene(scene, camera, renderWidth,
                                renderHeight);
                        zBufferCanvas.updateImage(frameImage);
                    } else {
                        BufferedImage frameImage = zBufferSceneRenderer.renderScene(scene, camera, renderWidth,
                                renderHeight);
                        zBufferCanvas.updateImage(frameImage);
                    }

                    frameCount++;
                    if (System.currentTimeMillis() - fpsTimer >= 1000) {
                        fps = frameCount * 1000.0 / (System.currentTimeMillis() - fpsTimer);
                        frameCount = 0;
                        fpsTimer = System.currentTimeMillis();
                    }

                    try {
                        Thread.sleep(16); // Target ~60 FPS cap
                    } catch (InterruptedException ignored) {
                        break;
                    }
                }
            }, "HumanRenderer-RenderLoop");
            loopThread.setDaemon(true);
            loopThread.start();
        }

        private void drawHudOverlay(Graphics2D g2) {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new java.awt.Color(0, 0, 0, 170));
            g2.fillRoundRect(10, 10, 580, 182, 10, 10);

            g2.setColor(new java.awt.Color(100, 220, 255));
            g2.setFont(new Font("Monospaced", Font.BOLD, 12));
            String modelBanner = renderBackend.getDisplayName();
            if (renderBackend == RenderBackendType.LWJGL_SCENE) {
                modelBanner += " [" + lwjglSceneRenderer.getVulkanDeviceSummary() + "]";
            }
            g2.drawString(String.format("MODEL: %s  [M / F1-F3]", modelBanner), 20, 28);

            g2.setColor(new java.awt.Color(120, 255, 140));
            Point3D pos = character.getPosition();
            g2.drawString(String.format("FPS: %.1f | ZONE: %s | DOOR: %s",
                    fps, character.getCurrentZoneName(), character.isDoorOpen() ? "Open" : "Closed"), 20, 46);
            g2.drawString(String.format("POS: (%.2f, %.2f, %.2f) | YAW: %.1f deg | MODE: %s",
                    pos.getX(), pos.getY(), pos.getZ(), character.getYawDegrees(),
                    character.getActiveActivityLabel()), 20, 64);
            g2.drawString(String.format("POSE: %s", animator.getCurrentPoseName()), 20, 82);
            if (animator.isTransitioning()) {
                g2.setColor(java.awt.Color.YELLOW);
                g2.drawString(String.format("TRANSITION: -> %s (%.0f%%)",
                        animator.getTargetPoseName(), animator.getTransitionProgress() * 100.0), 160, 82);
            }

            g2.setColor(java.awt.Color.WHITE);
            g2.drawString("MOVE: Arrows / WASD (Smooth Walk) | Q/E: Strafe | Shift: Run", 20, 108);
            g2.drawString("NAV: H: House | G: Garden | K: Village | L: Grand Hotel | B: Sit", 20, 128);
            g2.drawString("RENDER & CAM: M / F1-F3: ZBuf/JOGL/LWJGL | O: Door | V: Cam | T: Roof", 20, 148);
            g2.drawString("POSES: 1-6: Stand/HandsUp/Sit/Lie/Walk/Run | C: Crouch | R: Reset", 20, 168);
        }

        private class RenderCanvas extends JPanel {
            private volatile BufferedImage currentImage;

            public void updateImage(BufferedImage img) {
                this.currentImage = img;
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                if (currentImage != null) {
                    g2.drawImage(currentImage, 0, 0, getWidth(), getHeight(), null);
                } else {
                    g2.setColor(java.awt.Color.BLACK);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                drawHudOverlay(g2);
            }
        }
    }

    // =========================================================================
    // 10. COMMAND-LINE INTERFACE (CLI CONTROLLER REPL)
    // =========================================================================

    public static class CommandLineController {
        private final CharacterController character;
        private final PoseTransitionController animator;
        private final InteractiveGameWindow gameWindow;
        private final AtomicBoolean running = new AtomicBoolean(true);

        public CommandLineController(CharacterController character, PoseTransitionController animator) {
            this(character, animator, null);
        }

        public CommandLineController(CharacterController character, PoseTransitionController animator,
                InteractiveGameWindow gameWindow) {
            this.character = character;
            this.animator = animator;
            this.gameWindow = gameWindow;
        }

        public void start() {
            Thread cliThread = new Thread(this::runRepl, "HumanRenderer-CLI");
            cliThread.setDaemon(true);
            cliThread.start();
        }

        private void runRepl() {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            System.out.println("==========================================================");
            System.out.println("  Empty3 Interactive Human Renderer - Village & Hotel CLI");
            System.out.println("  Active Render Model: " + getActiveRenderBackend().getDisplayName());
            System.out.println("  Type 'help' for command list or 'exit' to terminate.");
            System.out.println("==========================================================");

            while (running.get()) {
                System.out.print("empty3-human> ");
                try {
                    String line = reader.readLine();
                    if (line == null)
                        break;
                    line = line.trim();
                    if (line.isEmpty())
                        continue;

                    executeCommand(line);
                } catch (Exception e) {
                    System.err.println("CLI Error: " + e.getMessage());
                }
            }
        }

        public void executeCommand(String commandLine) {
            String[] parts = commandLine.trim().split("\\s+");
            String cmd = parts[0].toLowerCase();

            try {
                switch (cmd) {
                    case "help":
                        printHelp();
                        break;
                    case "renderer":
                    case "model":
                        if (parts.length < 2) {
                            RenderBackendType next = getActiveRenderBackend().next();
                            setActiveRenderBackend(next);
                            if (gameWindow != null) {
                                gameWindow.setRenderBackend(next);
                            }
                        } else {
                            RenderBackendType selected = RenderBackendType.fromString(parts[1]);
                            setActiveRenderBackend(selected);
                            if (gameWindow != null) {
                                gameWindow.setRenderBackend(selected);
                            }
                        }
                        System.out.println("Active Render Model: " + getActiveRenderBackend().getDisplayName());
                        break;
                    case "pose":
                        if (parts.length < 2) {
                            System.out.println("Usage: pose <stand|hands_up|sit|lie_down|crouch|walk|run>");
                        } else {
                            character.cancelNavigation();
                            animator.setPose(parts[1]);
                            System.out.println("Pose set to: " + parts[1]);
                        }
                        break;
                    case "transition":
                        if (parts.length < 2) {
                            System.out.println("Usage: transition <targetPose> [durationInSeconds]");
                        } else {
                            character.cancelNavigation();
                            String target = parts[1];
                            double duration = parts.length >= 3 ? Double.parseDouble(parts[2]) : 1.0;
                            animator.transitionTo(target, duration);
                            System.out.printf("Transitioning to '%s' over %.2f seconds...%n", target, duration);
                        }
                        break;
                    case "enter":
                    case "house":
                        character.walkIntoHouse();
                        System.out.println("Character is walking sweetly along the path into the house...");
                        break;
                    case "garden":
                        character.walkIntoGarden();
                        System.out.println("Character is strolling out into the garden...");
                        break;
                    case "village":
                        character.walkToVillage();
                        System.out.println("Character is walking out to the Village Main Street sidewalk...");
                        break;
                    case "hotel":
                    case "work":
                        character.walkToHotel();
                        System.out.println(
                                "Character is commuting along the sidewalk down the long Hotel Avenue to the Grand Hotel...");
                        break;
                    case "bench":
                    case "sofa":
                        character.walkAndSit();
                        System.out.println("Character is walking to a seat to sit down...");
                        break;
                    case "door":
                        if (parts.length >= 2) {
                            String arg = parts[1].toLowerCase();
                            if (arg.equals("open"))
                                character.setDoorOpen(true);
                            else if (arg.equals("close"))
                                character.setDoorOpen(false);
                            else
                                character.toggleDoor();
                        } else {
                            character.toggleDoor();
                        }
                        System.out.println("House front door is now: " + (character.isDoorOpen() ? "OPEN" : "CLOSED"));
                        break;
                    case "move":
                        character.cancelNavigation();
                        if (parts.length == 2) {
                            double dist = Double.parseDouble(parts[1]);
                            character.moveForward(dist);
                            System.out.printf("Moved forward %.2f units. New pos: (%.2f, %.2f, %.2f) [%s]%n",
                                    dist, character.getPosition().getX(), character.getPosition().getY(),
                                    character.getPosition().getZ(), character.getCurrentZoneName());
                        } else if (parts.length >= 3) {
                            double dx = Double.parseDouble(parts[1]);
                            double dz = Double.parseDouble(parts[2]);
                            character.applyDisplacement(dx, dz);
                            System.out.printf("Displaced by (%.2f, 0.0, %.2f). New pos: (%.2f, %.2f, %.2f) [%s]%n",
                                    dx, dz, character.getPosition().getX(), character.getPosition().getY(),
                                    character.getPosition().getZ(), character.getCurrentZoneName());
                        } else {
                            System.out.println("Usage: move <distance> OR move <dx> <dz>");
                        }
                        break;
                    case "turn":
                        character.cancelNavigation();
                        if (parts.length < 2) {
                            System.out.println("Usage: turn <degrees>");
                        } else {
                            double deg = Double.parseDouble(parts[1]);
                            character.turnDegrees(deg);
                            System.out.printf("Turned by %.1f deg. New yaw: %.1f deg%n", deg,
                                    character.getYawDegrees());
                        }
                        break;
                    case "pos":
                        character.cancelNavigation();
                        if (parts.length >= 4) {
                            double x = Double.parseDouble(parts[1]);
                            double y = Double.parseDouble(parts[2]);
                            double z = Double.parseDouble(parts[3]);
                            character.setPosition(new Point3D(x, y, z));
                            System.out.printf("Position set to (%.2f, %.2f, %.2f) [%s]%n",
                                    x, y, z, character.getCurrentZoneName());
                        } else {
                            System.out.println("Usage: pos <x> <y> <z>");
                        }
                        break;
                    case "yaw":
                        character.cancelNavigation();
                        if (parts.length >= 2) {
                            double deg = Double.parseDouble(parts[1]);
                            character.setYawDegrees(deg);
                            System.out.printf("Yaw set to %.1f deg%n", deg);
                        } else {
                            System.out.println("Usage: yaw <degrees>");
                        }
                        break;
                    case "status":
                        Point3D p = character.getPosition();
                        System.out.printf(
                                "Status: Model=%s | Pos=(%.2f, %.2f, %.2f) | Zone=%s | Yaw=%.1f deg | Pose=%s | Door=%s%n",
                                getActiveRenderBackend().getDisplayName(),
                                p.getX(), p.getY(), p.getZ(), character.getCurrentZoneName(),
                                character.getYawDegrees(), animator.getCurrentPoseName(),
                                character.isDoorOpen() ? "Open" : "Closed");
                        break;
                    case "snapshot":
                        String filename = parts.length >= 2 ? parts[1]
                                : "snapshot_" + System.currentTimeMillis() + ".png";
                        takeSnapshot(filename, 800, 1000);
                        break;
                    case "export":
                        String dir = parts.length >= 2 ? parts[1] : ".";
                        exportCatalog(dir, 800, 1000);
                        break;
                    case "sequence":
                        if (parts.length >= 6) {
                            String p1 = parts[1];
                            String p2 = parts[2];
                            double dur = Double.parseDouble(parts[3]);
                            int fps = Integer.parseInt(parts[4]);
                            String prefix = parts[5];
                            exportTransitionSequence(p1, p2, dur, fps, prefix);
                        } else {
                            System.out.println("Usage: sequence <pose1> <pose2> <durationSeconds> <fps> <filePrefix>");
                        }
                        break;
                    case "exit":
                    case "quit":
                        System.out.println("Terminating session.");
                        joglSceneRenderer.dispose();
                        lwjglSceneRenderer.dispose();
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Unknown command: '" + cmd + "'. Type 'help' for command list.");
                }
            } catch (Exception e) {
                System.err.println("Command execution error: " + e.getMessage());
            }
        }

        private void printHelp() {
            System.out.println("Available Commands:");
            System.out.println(
                    "  renderer <zbuffer|jogl|lwjgl|1|2|3> - Switch between 1. ZBufferImpl, 2. JOGL OpenGL, and 3. LWJGL (OpenGL/Vulkan)");
            System.out.println(
                    "  enter / house                      - Smoothly walk along the garden path into the house");
            System.out.println("  garden                             - Smoothly walk out into the garden");
            System.out.println("  village                            - Walk out to the Village Main Street sidewalk");
            System.out.println(
                    "  hotel / work                       - Commute down the long Hotel Avenue into the Grand Hotel");
            System.out.println("  bench / sofa                       - Walk to nearest bench/sofa and sit down");
            System.out.println("  door [open|close|toggle]           - Open or close the front door of the house");
            System.out.println(
                    "  pose <name>                        - Switch immediately to pose (stand, sit, lie_down, etc.)");
            System.out.println("  transition <name> [duration]       - Smoothly interpolate to target pose");
            System.out.println("  move <distance> | move <dx> <dz>   - Translate character in world space");
            System.out.println("  turn <degrees>                     - Rotate character heading by delta degrees");
            System.out.println("  pos <x> <y> <z>                    - Set absolute world coordinates");
            System.out.println("  yaw <degrees>                      - Set absolute facing heading in degrees");
            System.out.println(
                    "  status                             - Display render model, position, zone, heading, and animation state");
            System.out.println(
                    "  snapshot [filename]                - Render and export current scene to PNG using active model");
            System.out.println(
                    "  export [outputDir]                 - Batch render standard pose catalog in house, village & hotel");
            System.out.println("  sequence <p1> <p2> <dur> <fps> <pre>- Batch render multi-frame transition sequence");
            System.out.println("  help                               - Show this help summary");
            System.out.println("  exit / quit                        - Exit application");
            System.out.println();
            System.out.println("GUI Controls (Game Window):");
            System.out.println(
                    "  M / F1-F3     : Switch Render Model (1. ZBufferImpl <-> 2. JOGL OpenGL <-> 3. LWJGL OpenGL/Vulkan)");
            System.out.println("  Arrows / WASD : Smooth walk forward/backward & turn left/right (Q/E to strafe)");
            System.out.println("  Shift + Move  : Sprint (run pose)");
            System.out.println("  H / G / K / L : Enter House / Garden / Village Sidewalk / Grand Hotel (B: Sit)");
            System.out.println("  O / V / T     : Open-Close Door / Cycle Camera View (1-4) / Toggle Roof");
            System.out.println("  1-6, C, Z, R  : Poses (Stand, HandsUp, Sit, LieDown, Walk, Run, Crouch) & Reset");
        }

        /**
         * Renders character scene to image file with camera using active
         * {@link GameSceneRenderer}.
         */
        private void takeSnapshot(String filename, int width, int height) {
            Scene scene = new Scene();
            HouseAndGardenGeometry.drawToScene(scene, character.getDoorOpenAngle(), true);

            PoseState worldPose = character.getWorldPose(animator.getCurrentPose());
            HumanBodyGeometry.drawToScene(scene, worldPose);

            Point3D charPos = character.getPosition();
            double yaw = character.getYaw();
            double camDist = character.isInsideHouse() ? 1.95 : 3.1;
            Point3D camEye = charPos.plus(new Point3D(
                    -camDist * Math.sin(yaw) + 0.35 * Math.cos(yaw),
                    1.28,
                    -camDist * Math.cos(yaw) - 0.35 * Math.sin(yaw)));
            Point3D camLookAt = charPos.plus(new Point3D(0.0, 0.9, 0.0));

            Camera camera = new Camera(camEye, camLookAt, Point3D.Y);
            scene.cameraActive(camera);

            GameSceneRenderer renderer = getActiveRenderer();
            try {
                Image image = renderer.renderSceneToEmpty3Image(scene, camera, width, height);
                File file = new File(filename);
                image.saveFile(file);
                System.out.println("  [✔] Snapshot saved (" + renderer.getBackendType().getDisplayName() + "): "
                        + file.getAbsolutePath());
            } catch (Exception e) {
                System.err.println("  [❌] Failed to save snapshot: " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // 11. BATCH EXPORT & TRANSITION SEQUENCE PIPELINE
    // =========================================================================

    public static void exportCatalog(String outputDir, int width, int height) {
        exportCatalog(outputDir, width, height, getActiveRenderBackend());
    }

    public static void exportCatalog(String outputDir, int width, int height, RenderBackendType backendType) {
        String[] poseNames = {
                "pose_1_debout.png",
                "pose_2_mains_en_lair.png",
                "pose_3_assis.png",
                "pose_4_couche.png",
                "pose_5_marche.png",
                "pose_6_course.png",
                "pose_7_village_street.png",
                "pose_8_grand_hotel.png"
        };

        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        GameSceneRenderer renderer = getRenderer(backendType);
        System.out.println("Starting anatomical pose catalog export in Village, House & Hotel ["
                + renderer.getBackendType().getDisplayName() + "]...");

        for (int i = 0; i < poseNames.length; i++) {
            // Advance traffic and villagers slightly between shots for dynamic variety
            if (i > 0) {
                VillagePopulationAndTraffic.INSTANCE.update(0.65);
            }

            Scene scene = new Scene();
            HouseAndGardenGeometry.drawToScene(scene);

            PoseState pose;
            Point3D charPos = new Point3D(0.0, 0.0, 0.0);
            double charYaw = Math.PI;

            switch (i) {
                case 0:
                    pose = PoseLibrary.stand();
                    break;
                case 1:
                    pose = PoseLibrary.handsUp();
                    break;
                case 2:
                    pose = PoseLibrary.sit();
                    charPos = new Point3D(-1.95, 0.0, 0.5);
                    charYaw = Math.PI * 0.5;
                    break;
                case 3:
                    pose = PoseLibrary.lieDown();
                    break;
                case 4:
                    pose = PoseLibrary.walk(Math.PI / 4.0);
                    charPos = new Point3D(0.0, 0.0, 1.2);
                    charYaw = 0.0;
                    break;
                case 5:
                    pose = PoseLibrary.run(Math.PI / 3.0);
                    charPos = new Point3D(0.0, 0.0, 0.5);
                    charYaw = 0.0;
                    break;
                case 6:
                    // Village Main Street, Houses, Sidewalks, Cars & Pedestrians
                    pose = PoseLibrary.walk(Math.PI / 3.0);
                    charPos = new Point3D(-1.5, 0.0, -4.4);
                    charYaw = Math.PI * 0.5;
                    break;
                case 7:
                    // Grand Hotel & Long Avenue with Commuters and Cars
                    pose = PoseLibrary.walk(Math.PI / 4.0);
                    charPos = new Point3D(2.8, 0.0, -39.5);
                    charYaw = Math.PI;
                    break;
                default:
                    pose = PoseLibrary.stand();
            }

            PoseState worldPose = pose.transform(charPos, charYaw);
            HumanBodyGeometry.drawToScene(scene, worldPose);

            Point3D cameraEye = new Point3D(0.6, 1.35, -3.1);
            Point3D cameraLookAt = charPos.plus(new Point3D(0.0, 0.95, 0.5));

            if (i == 2) {
                cameraEye = new Point3D(0.4, 1.15, -1.2);
                cameraLookAt = charPos.plus(new Point3D(0.0, 0.65, 0.2));
            } else if (i == 3) {
                cameraEye = new Point3D(0.9, 1.35, -2.3);
                cameraLookAt = new Point3D(0.0, 0.35, 0.3);
            } else if (i == 6) {
                // Wide angle looking across the Village Main Street, sidewalks, cars, cottages
                // & main house
                cameraEye = new Point3D(-8.5, 3.2, -10.2);
                cameraLookAt = new Point3D(1.5, 1.1, -3.5);
            } else if (i == 7) {
                // Looking down the long Hotel Avenue toward the Grand Hotel entrance, cars, and
                // workers
                cameraEye = new Point3D(-4.2, 3.0, -34.0);
                cameraLookAt = new Point3D(0.0, 1.8, -46.5);
            }

            Camera camera = new Camera(cameraEye, cameraLookAt, Point3D.Y);
            scene.cameraActive(camera);

            try {
                Image image = renderer.renderSceneToEmpty3Image(scene, camera, width, height);
                File file = new File(dir, poseNames[i]);
                image.saveFile(file);
                System.out.println("  [✔] Generated catalog image: " + file.getName());
            } catch (Exception e) {
                System.err.println("  [❌] Failed catalog pose: " + poseNames[i]);
                e.printStackTrace();
            }
        }
        System.out.println("Catalog export complete. " + poseNames.length + " PNG images generated.");
    }

    public static void exportTransitionSequence(String poseFrom, String poseTo, double duration, int fps,
            String outputPrefix) {
        exportTransitionSequence(poseFrom, poseTo, duration, fps, outputPrefix, getActiveRenderBackend());
    }

    public static void exportTransitionSequence(String poseFrom, String poseTo, double duration, int fps,
            String outputPrefix, RenderBackendType backendType) {
        PoseState start = PoseLibrary.getPose(poseFrom);
        PoseState end = PoseLibrary.getPose(poseTo);
        int totalFrames = (int) Math.round(duration * fps);
        if (totalFrames < 1)
            totalFrames = 1;

        GameSceneRenderer renderer = getRenderer(backendType);
        System.out.printf("Exporting transition sequence '%s' -> '%s' (%d frames) [%s]...%n",
                poseFrom, poseTo, totalFrames, renderer.getBackendType().getDisplayName());

        for (int frame = 0; frame <= totalFrames; frame++) {
            double t = (double) frame / totalFrames;
            PoseState interpolated = start.interpolateSmooth(end, t);

            Scene scene = new Scene();
            HouseAndGardenGeometry.drawToScene(scene);

            PoseState worldPose = interpolated.transform(new Point3D(0.0, 0.0, 0.0), Math.PI);
            HumanBodyGeometry.drawToScene(scene, worldPose);

            Camera camera = new Camera(new Point3D(0.6, 1.3, -3.1), new Point3D(0.0, 0.95, 0.5), Point3D.Y);
            scene.cameraActive(camera);

            try {
                Image image = renderer.renderSceneToEmpty3Image(scene, camera, 640, 800);
                String filename = String.format("%s_%04d.png", outputPrefix, frame);
                File file = new File(filename);
                image.saveFile(file);
            } catch (Exception e) {
                System.err.printf("Error saving frame %d: %s%n", frame, e.getMessage());
            }
        }
        System.out.println("Transition sequence export complete.");
    }

    // =========================================================================
    // 12. MAIN ENTRY POINT
    // =========================================================================

    public static void main(String[] args) {
        boolean launchGui = true;
        boolean launchCli = false;
        boolean batchExport = false;
        String exportDir = ".";
        RenderBackendType selectedBackend = RenderBackendType.ZBUFFER_SCENE;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            String lower = arg.toLowerCase();
            if (lower.equals("--gui") || lower.equals("--game") || lower.equals("-g")) {
                launchGui = true;
            } else if (lower.equals("--no-gui") || lower.equals("--headless")) {
                launchGui = false;
            } else if (lower.equals("--cli") || lower.equals("-c")) {
                launchCli = true;
            } else if (lower.equals("--batch") || lower.equals("--catalog") || lower.equals("-b")) {
                batchExport = true;
            } else if (lower.equals("--export-dir") && i + 1 < args.length) {
                exportDir = args[++i];
                batchExport = true;
            } else if (lower.equals("--lwjgl") || lower.equals("--lwjgl3") || lower.equals("--vulkan")
                    || lower.equals("--vk") || lower.equals("--model3")) {
                selectedBackend = RenderBackendType.LWJGL_SCENE;
            } else if (lower.equals("--jogl") || lower.equals("--opengl") || lower.equals("--gl")
                    || lower.equals("--model2")) {
                selectedBackend = RenderBackendType.JOGL_OPENGL_SCENE;
            } else if (lower.equals("--zbuffer") || lower.equals("--model1")) {
                selectedBackend = RenderBackendType.ZBUFFER_SCENE;
            }
        }

        setActiveRenderBackend(selectedBackend);

        if (launchGui) {
            NativeLookAndFeelSwing laf = new NativeLookAndFeelSwing();
        }

        // If no flags provided, default to batch catalog rendering (preserving backward
        // compatibility)
        if (!launchGui && !launchCli && !batchExport) {
            batchExport = true;
        }

        if (batchExport) {
            exportCatalog(exportDir, 800, 1000, selectedBackend);
            if (!launchGui && !launchCli) {
                joglSceneRenderer.dispose();
                lwjglSceneRenderer.dispose();
            }
        }

        if (launchGui || launchCli) {
            CharacterController character = new CharacterController();
            PoseTransitionController animator = new PoseTransitionController();
            final RenderBackendType initialBackend = selectedBackend;
            final boolean finalLaunchCli = launchCli;

            if (launchGui) {
                SwingUtilities.invokeLater(() -> {
                    InteractiveGameWindow window = new InteractiveGameWindow(character, animator, 640, 480,
                            initialBackend);
                    window.setVisible(true);
                    if (finalLaunchCli) {
                        CommandLineController cli = new CommandLineController(character, animator, window);
                        cli.start();
                    }
                });
            } else {
                CommandLineController cli = new CommandLineController(character, animator);
                cli.start();
            }
        }
    }
}
