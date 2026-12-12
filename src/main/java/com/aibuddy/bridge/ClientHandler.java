package com.aibuddy.bridge;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientHandler {
    private int ticks = 0;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!BridgeClient.isConnected()) return; // köprü yokken oyuna hiç karışma

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            // Arka plandaki ikinci pencerede oyun duraklatılmasın
            mc.options.pauseOnLostFocus = false;
            if (mc.screen instanceof PauseScreen) mc.setScreen(null);
        }

        JsonObject cmd;
        while ((cmd = BridgeClient.pollCommand()) != null) {
            BridgeClient.send(Commands.run(mc, cmd));
        }

        Steering.tick(mc);

        if (++ticks % 20 == 0) {
            BridgeClient.send(StateSnapshot.build(mc));
        }
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (!BridgeClient.isConnected()) return;
        JsonObject o = new JsonObject();
        o.addProperty("t", "chat");
        o.addProperty("raw", event.getMessage().getString());
        BridgeClient.send(o);
    }
}
