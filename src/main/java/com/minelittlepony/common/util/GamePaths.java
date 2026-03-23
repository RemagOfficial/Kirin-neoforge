package com.minelittlepony.common.util;

import net.minecraft.client.Minecraft;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

/**
 * Provides access to all of the basic paths needed to interact with the game.
 * <p>
 * Some of these are not properly provided by FabricLoader, or are provided, but use
 * discouraged methods of interacting with the filesystem.
 *
 * @author     Sollace
 */
public class GamePaths {

    private GamePaths() {}

    /**
     * Gets the current game (root) direction as a Path.
     */
    public static Path getGameDirectory() {
        return FMLPaths.GAMEDIR.get();
    }

    /**
     * Gets the current game config direction as a Path.
     */
    public static Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    /**
     * Gets the current game's assets directory as a Path.
     */
    public static Path getAssetsDirectory() {
        return ((AssetsDirProvider) Minecraft.getInstance()).getAssetsDirectory();
    }

    public interface AssetsDirProvider {
        Path getAssetsDirectory();
    }
}
