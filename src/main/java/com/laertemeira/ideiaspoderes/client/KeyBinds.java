package com.laertemeira.ideiaspoderes.client;

import com.laertemeira.ideiaspoderes.IdeiasPoderes;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class KeyBinds {

    public static final String CATEGORY = "key.categories." + IdeiasPoderes.MODID;

    public static final KeyMapping OPEN_GUI = new KeyMapping(
            "key.ideiaspoderes.open_gui", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, CATEGORY);

    public static final KeyMapping ACTIVATE = new KeyMapping(
            "key.ideiaspoderes.activate", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    private KeyBinds() {
    }
}
