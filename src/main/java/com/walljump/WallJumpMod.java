package com.walljump;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WallJumpMod implements ModInitializer {
    public static final String MOD_ID = "wall-jump";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Wall Jump mod initialized!");
    }
}
