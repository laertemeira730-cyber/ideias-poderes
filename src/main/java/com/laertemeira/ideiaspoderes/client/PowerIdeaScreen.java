package com.laertemeira.ideiaspoderes.client;

import com.laertemeira.ideiaspoderes.IdeiasPoderes;
import com.laertemeira.ideiaspoderes.network.ModNetwork;
import com.laertemeira.ideiaspoderes.network.SubmitIdeaPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class PowerIdeaScreen extends Screen {

    private static final int MAX_IDEA_LENGTH = 100;

    private EditBox ideaBox;

    public PowerIdeaScreen() {
        super(Component.translatable("gui." + IdeiasPoderes.MODID + ".title"));
    }

    @Override
    protected void init() {
        ideaBox = new EditBox(this.font, this.width / 2 - 110, this.height / 2 - 30, 220, 20,
                Component.translatable("gui." + IdeiasPoderes.MODID + ".idea"));
        ideaBox.setMaxLength(MAX_IDEA_LENGTH);
        ideaBox.setHint(Component.translatable("gui." + IdeiasPoderes.MODID + ".hint"));
        addRenderableWidget(ideaBox);
        setInitialFocus(ideaBox);

        addRenderableWidget(Button.builder(
                        Component.translatable("gui." + IdeiasPoderes.MODID + ".create"),
                        button -> sendIdea())
                .bounds(this.width / 2 - 60, this.height / 2 + 2, 120, 20)
                .build());
    }

    private void sendIdea() {
        String idea = ideaBox.getValue().strip();
        if (idea.isEmpty()) {
            return;
        }
        ModNetwork.CHANNEL.sendToServer(new SubmitIdeaPacket(idea));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui." + IdeiasPoderes.MODID + ".limit"),
                this.width / 2, this.height / 2 + 32, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER && ideaBox != null) {
            sendIdea();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
