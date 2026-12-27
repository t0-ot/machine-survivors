/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.github.t0ot.machinesurvivors;

import com.badlogic.gdx.math.Vector3;
import java.util.Random;

public class Rumble {
    private static final Random random = new Random();
    private static final Vector3 pos = new Vector3();

    private static float time = 0f;
    private static float currentTime = 0f;
    private static float power = 0f;

    public static void rumble(float rumblePower, float rumbleLength) {
        power = rumblePower;
        time = rumbleLength;
        currentTime = 0f;
    }

    public static Vector3 tick(float delta) {
        if (time <= 0f) {
            pos.set(0f, 0f, 0f);
            return pos;
        }

        currentTime += delta;
        if (currentTime < time) {
            float decay = 1f - (currentTime / time);
            float currentPower = power * decay;
            pos.x = (random.nextFloat() * 2f - 1f) * currentPower;
            pos.y = (random.nextFloat() * 2f - 1f) * currentPower;
        } else {
            time = 0f;
            currentTime = 0f;
            pos.set(0f, 0f, 0f);
        }
        return pos;
    }

    public static float getRumbleTimeLeft() {
        return time;
    }

    public static Vector3 getPos() {
        return pos;
    }
}