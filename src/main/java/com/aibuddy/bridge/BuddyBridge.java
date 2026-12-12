package com.aibuddy.bridge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Sadece istemci tarafı mod: sunucuda kurulması gerekmez, sunucu listesinde "uyumsuz" görünmez. */
@Mod(BuddyBridge.MOD_ID)
public class BuddyBridge {
    public static final String MOD_ID = "aibuddybridge";

    public BuddyBridge() {
        ModLoadingContext.get().registerExtensionPoint(
                IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(
                        () -> IExtensionPoint.DisplayTest.IGNORESERVERONLY,
                        (remote, isServer) -> true));

        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ClientHandler());
            BridgeClient.start();
        }
    }
}
