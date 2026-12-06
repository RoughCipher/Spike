package ru.roughcipher.spike;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.roughcipher.spike.config.SpikeConfig;
import ru.roughcipher.spike.net.ViewDistanceNetworkMessage;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.event.defs.CommonEvents;
import turniplabs.halplibe.helper.network.NetworkHandler;
import turniplabs.halplibe.util.dependency.Key;

public class Spike implements ModInitializer {
	public static final String MOD_ID = HalpLibe.registerMod("spike", false);
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		SpikeConfig.load();
		NetworkHandler.registerNetworkMessage(ViewDistanceNetworkMessage::new);
		CommonEvents.BEFORE_GAME_START.listen(Key.of(MOD_ID), this::beforeGameStart);
		CommonEvents.AFTER_GAME_START.listen(Key.of(MOD_ID), this::afterGameStart);
		LOGGER.info("Spike initialized.");
	}

	private void beforeGameStart() {
	}

	private void afterGameStart() {
	}
}
