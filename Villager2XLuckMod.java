package com.taikori.villager2xluck;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Villager2XLuckMod implements ModInitializer {
    public static final String MOD_ID = "villager2xluck";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Villager 2X Luck Mod Loaded! (1.21+)");
    }
}
