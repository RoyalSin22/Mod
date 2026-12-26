package dev.aptitudes.config;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * CFG-1: categoría de cada opción de {@link AptitudesConfig}, para filtrar la pantalla de configuración. Tabla explícita (sin
 * prefijos que adivinen): una opción nueva sin categoría hace fallar {@code ConfigCategoryRulesTest}, así que al añadir un campo
 * hay que ponerlo aquí. Puro (sin Minecraft).
 */
public final class ConfigCategoryRules {
	/** Categorías, en el orden en que las recorre la pantalla. Solo de juego (no se guarda): se pueden reordenar. */
	public enum Category {
		PROGRESSION, COMBAT, ROLES, EVENTS, WORLD, BOSSES, INTERFACE, PERFORMANCE;

		/** Sufijo de la clave de idioma {@code screen.aptitudes.config.category.<id>}. */
		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	private static final Map<String, Category> BY_FIELD = new HashMap<>();
	private static final Map<Category, Set<String>> BY_CATEGORY = new EnumMap<>(Category.class);

	static {
		put(Category.PROGRESSION, """
				maxSkillLevel xpBase xpExponent pointsPerSkillLevel startingPoints maxPointsPerAttribute allowSelfRespec
				treeRespecEnabled treeRespecLevelsBase treeRespecLevelsPerPoint treeRespecLevelsMax awardXpInCreative
				awardXpForPlayerKills miningXpStone miningXpOre excavationXpBlock woodcuttingXpLog farmingXpCrop combatXpPerMaxHealth
				archeryXpPerMaxHealth defenseXpPerDamage agilityXpPer10Blocks fishingXpCatch enchantingXpPerEnchant
				xpDiminishingEnabled xpDiminishingWindowSeconds xpDiminishingThreshold xpDiminishingFloor breakSpeedPerLevel
				farmingExtraDropChancePerLevel combatDamagePerLevel archeryDamagePerLevel defenseToughnessPerLevel
				agilitySpeedPerLevel agilitySafeFallPerLevel miningArmorPerLevel excavationKnockbackPerLevel
				woodcuttingHealthPerLevel farmingLuckPerLevel defenseArmorPerLevel defenseExplosionPerLevel fishingLuckPerLevel
				fishingDoubleCatchPerLevel enchantingRefundChancePerLevel enchantingManaPerLevel vigorHealthPerPoint
				mindManaPerPoint enduranceArmorPerPoint strengthDamagePerPoint dexterityAttackSpeedPerPoint
				intelligenceSpellDamagePerPoint faithCooldownPerPoint luckPerPoint soulStainLossPercent attributeScaling
				maxDamageMultiplier attributeSoftCapFirst attributeSoftCapSecond attributeSaturationPoints levelCostBase
				levelCostDivisor levelCostMax soulLevelsPerPoint flaskUpgradeMaxRank lifeVesselMax soulsBloodstain
				masteryEnabled masteryXpBase masteryXpStep masteryMaxBonus partyMaxSize partyMaxXpShare partyXpBonusPerMember
				partyXpBonusMax partyShareRange alchemyHerbalistEnabled alchemyHerbalistRadius alchemyBrewingSpeedBonus alchemyDurationBonus
				alchemyRoleXpPerBrew alchemyXpWindowSeconds alchemyXpFullRewardBrews
				""");
		put(Category.COMBAT, """
				combosEnabled comboWindowSeconds comboDamagePerHit comboMaxBonus comboFinisherHits comboFinisherCooldownSeconds
				tranceGainCritical tranceGainSkill tranceDurationSeconds tranceDamageMultiplier parryEnabled parryStunTicks
				parryFinisherTicks parryFinisherMultiplier parryLateTicks parryPvp chargedStrikeEnabled chargedStrikeTicks
				chargedStrikeBonus combatChains stanceMechanics mobTactics mobPosture elementAffinities
				""");
		put(Category.ROLES, """
				maxRoleLevel roleXpBase roleXpExponent secondaryRoleXpMultiplier rolePointsEveryLevels extraSkillDamageScale
				keystoneCarnageHeal keystoneCarnageHasteSeconds keystoneBulwarkThreshold keystoneBulwarkAbsorption
				keystoneBulwarkSeconds keystoneBulwarkCooldownSeconds keystoneOverloadEvery keystoneDetonationDamage
				keystoneContagionTargets keystoneLegionLifesteal keystoneSpecterSeconds keystoneSpecterDodge keystoneFortuneChance
				keystoneFortuneEliteEmerald keystoneTempestDamage keystoneTempestCooldownSeconds keystoneTempestChance
				keystoneSanctuaryHeal keystoneSanctuaryIntervalSeconds enableSynergies synergyBonusY1Radius synergyBonusY1Damage
				synergyBonusY1Energy synergyBonusY2Xp synergyBonusY4Defense synergyY5KeystoneCooldownSeconds masterBonusPoints
				ultimateBonusPoints roleChangeCooldownMinutes legendaryExclusive uniqueReleaseAfterDays roleChangeRequiresRitual
				roleXpPerAbilityUse roleXpPerDamage roleXpPerAction baseMaxEnergy baseEnergyRegenPerSecond primaryAffinityBonus
				secondaryAffinityBonus
				""");
		put(Category.EVENTS, """
				eclipseEnabled eclipseIntervalDays eclipseFirstDay eclipseWaveIntervalSeconds eclipseMobHealthMultiplier
				eclipseMobDamageMultiplier eclipseEliteChance eclipseChampionChance eclipseHeraldEnabled eclipseSurvivorRoleXp
				eclipseSurvivorCombatXp eclipseTotalityBonus eclipseMobArmor eclipseArmorChance eclipsePenumbraWaveSize
				eclipseTotalityWaveSize eclipseMinElitesPerWave eclipseMinChampionsTotality eclipseGuaranteedEliteArmor
				eclipseSummonCooldownDays eclipseSummonWarningSeconds worldEventWeightEclipse worldEventWeightSoulFog worldEventWeightEmberRain
				emberRainLargeChance emberRainHugeChance emberRainMobChance emberRainCooldownDays fogCooldownDays fogDurationTicks
				expeditionZoneRadius expeditionTimeLimitMinutes expeditionRewardEmeralds expeditionRewardSoulShards
				""");
		put(Category.WORLD, """
				threeTowersEnabled custodianTempleAridOnly cryptEnabled cryptIdleResetSeconds cryptWaveSizePercent eliteChance
				modSpawnScale threatEnabled threatRingSize threatMaxRing threatHealthPerRing threatDamagePerRing threatLootPerRing
				threatEliteChancePerRing threatTactics threatDodgePerRing deathEchoesEnabled deathEchoLifetimeSeconds
				groundMessagesEnabled groundMessagesPerPlayer groundMessageLifetimeDays groundMessageCooldownSeconds
				morphExplosionsBreakBlocks uniqueGriefing
				""");
		put(Category.BOSSES, """
				osarioBossEnabled osarioBossFogPercent osarioBossLingerTicks osarioBossMinDamagePercent custodioHealthBonus
				""");
		put(Category.INTERFACE, """
				showXpInActionBar levelUpMessages damageNumbers levelUpTitles
				""");
		put(Category.PERFORMANCE, """
				summonBudget eclipseMaxMobsPerPlayer eclipseZoneMobCap eclipseWorldMobCap deathEchoMaxActive
				""");
	}

	private ConfigCategoryRules() {
	}

	private static void put(Category category, String names) {
		Set<String> set = BY_CATEGORY.computeIfAbsent(category, c -> new LinkedHashSet<>());
		for (String name : names.trim().split("\\s+")) {
			Category previous = BY_FIELD.putIfAbsent(name, category);
			if (previous != null) throw new IllegalStateException("Opción en dos categorías: " + name);
			set.add(name);
		}
	}

	/** Categoría de una opción, o {@code null} si no está en la tabla. */
	public static Category of(String field) {
		return BY_FIELD.get(field);
	}

	/** Opciones de una categoría, en el orden de la tabla. */
	public static Set<String> fields(Category category) {
		return Collections.unmodifiableSet(BY_CATEGORY.getOrDefault(category, Set.of()));
	}

	/** Todas las opciones de la tabla. */
	public static Set<String> allFields() {
		return Collections.unmodifiableSet(BY_FIELD.keySet());
	}

	/**
	 * Categoría siguiente al pulsar el botón de la pantalla: {@code null} (todas) → la primera → … → la última → {@code null}.
	 * Con {@code backwards}, al revés.
	 */
	public static Category next(Category current, boolean backwards) {
		List<Category> all = List.of(Category.values());
		int i = current == null ? -1 : all.indexOf(current);
		int n = all.size() + 1; // + «todas»
		int j = Math.floorMod(i + 1 + (backwards ? -1 : 1), n) - 1;
		return j < 0 ? null : all.get(j);
	}
}
