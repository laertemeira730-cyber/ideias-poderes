package com.laertemeira.ideiaspoderes.ai;

import java.util.ArrayList;
import java.util.List;

public class PowerDefinition {

    public String name = "";
    public String activation = "self";
    public float damage;
    public int radius = 3;
    public List<EffectSpec> effects = new ArrayList<>();
    public ParticleSpec particles = new ParticleSpec();
    public String sound = "";
    public int cooldown = 15;

    public static class EffectSpec {
        public String id = "";
        public int amplifier;
        public int duration = 10;
    }

    public static class ParticleSpec {
        public String id = "minecraft:cloud";
        public int count = 60;
        public float spread = 1.5F;
        public float speed = 0.05F;
    }
}
