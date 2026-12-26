package dev.aptitudes;

import dev.aptitudes.command.AptitudesCommand;
import dev.aptitudes.config.AptitudesConfig;
import dev.aptitudes.command.RoleCommand;
import dev.aptitudes.data.ModAttachments;
import dev.aptitudes.item.ModItems;
import dev.aptitudes.logic.ProgressManager;
import dev.aptitudes.logic.XpEvents;
import dev.aptitudes.network.ModNetworking;
import dev.aptitudes.role.RoleEvents;
import dev.aptitudes.role.RoleManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada común (cliente y servidor).
 *
 * <p>Todo lo que se registra aquí existe en ambos lados. La lógica de juego
 * (XP, atributos, persistencia) se ejecuta solo en el servidor lógico; el
 * cliente únicamente recibe una copia de los datos para dibujar la GUI y para
 * predecir la velocidad de minado.</p>
 */
public class Aptitudes implements ModInitializer {
	public static final String MOD_ID = "aptitudes";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static volatile AptitudesConfig config = new AptitudesConfig();

	public static AptitudesConfig config() {
		return config;
	}

	public static void reloadConfig() {
		config = AptitudesConfig.load();
	}

	/** v40: sustituye la configuración en memoria por una ya validada (edición desde la pantalla). */
	public static void applyConfig(AptitudesConfig validated) {
		config = validated;
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		reloadConfig();
		dev.aptitudes.block.ModBlocks.init();
		dev.aptitudes.contract.ContractBoardScreenHandler.init();
		dev.aptitudes.sound.ModSounds.init();
		ModItems.init();
		dev.aptitudes.alchemy.AlchemyPotions.init();
		dev.aptitudes.alchemy.AlchemyBrewing.register();
		dev.aptitudes.world.ModWorldGen.init();
		dev.aptitudes.world.GuildVillagers.init();
		dev.aptitudes.world.GuildCrafting.init();
		dev.aptitudes.forge.ForgeScreenHandler.init();
		dev.aptitudes.souls.FlaskScreenHandler.init();
		dev.aptitudes.accessory.Accessories.init();
		dev.aptitudes.elite.Elites.register();
		dev.aptitudes.elite.EliteGlyphs.register();
		dev.aptitudes.mob.OsarioEntities.register();
		dev.aptitudes.mob.NewMobs.register();
		dev.aptitudes.boss.GuardTracker.register();
		dev.aptitudes.ability.Parry.register(); // C7 · S3
		dev.aptitudes.mob.MobPosture.register(); // MEC-1: postura y puntos débiles de los mobs del mod
		dev.aptitudes.mob.TrainingDummyFx.register(); // ENT-1: lectura de daño del muñeco de entrenamiento
		dev.aptitudes.ability.ChargedStrikes.register(); // INT-2 fase B
		dev.aptitudes.ability.StanceMechanics.register(); // EST-1
		dev.aptitudes.message.GroundMessages.register(); // C7 · S5
		dev.aptitudes.echo.DeathEchoes.register(); // C7 · S6
		dev.aptitudes.ability.Taunts.register();
		dev.aptitudes.boss.BossManager.register();
		ModAttachments.init();
		ModNetworking.registerCommon();
		dev.aptitudes.logic.PlacementTracker.register();
		dev.aptitudes.world.TemporaryBlocks.register();
		dev.aptitudes.world.BossArenas.register();
		dev.aptitudes.ability.BrainTargetFilter.register();
		dev.aptitudes.ability.Combos.register();
		dev.aptitudes.ability.Trance.register();
		XpEvents.register();
		RoleEvents.register();
		dev.aptitudes.unique.UniqueEffects.register();
		// Al final: su ALLOW_DEATH solo debe actuar si ningún otro evitó la muerte.
		dev.aptitudes.souls.SoulsManager.register();
		ProgressManager.registerLifecycleEvents();
		RoleManager.registerLifecycleEvents();
		dev.aptitudes.item.LegacyRunes.register(); // runas retiradas: conversión de mundos anteriores
		dev.aptitudes.event.EclipseManager.register();
		dev.aptitudes.event.WorldEventManager.register();
		dev.aptitudes.event.Expeditions.register(); // F5
		dev.aptitudes.party.PartyManager.register();
		dev.aptitudes.achievement.Achievements.register();
		dev.aptitudes.ability.Keystones.register();
		dev.aptitudes.ability.SynergyTracker.register(); // v65 C5
		dev.aptitudes.ability.CombatEvents.register(); // V94
		dev.aptitudes.ability.ElementEvolution.register(); // V103
		dev.aptitudes.ability.CombatTelemetry.register(); // V94
		dev.aptitudes.ability.ImpactFeedback.register(); // V96
		dev.aptitudes.config.ConfigSync.register();
		dev.aptitudes.tutorial.TutorialManager.register();
		dev.aptitudes.guide.GrimoireManager.register();
		dev.aptitudes.guide.LoreManager.register(); // v67 (T7a)
		dev.aptitudes.temple.Temples.register(); // v64
		dev.aptitudes.boss.BossEntities.register(); // v63: jefes animados (GeckoLib)
		dev.aptitudes.boss.BossContribution.register(); // COOP-1
		dev.aptitudes.logic.ThreatManager.register();
		dev.aptitudes.util.SessionCleanupHooks.register(); // OPT-1: limpieza común del estado en memoria
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			AptitudesCommand.register(dispatcher);
			RoleCommand.register(dispatcher);
			dev.aptitudes.command.UniqueCommand.register(dispatcher);
			dev.aptitudes.command.PartyCommand.register(dispatcher);
		});
		LOGGER.info("Aptitudes inicializado");
	}
}
