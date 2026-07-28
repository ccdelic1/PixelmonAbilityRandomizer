package com.pixelmon.abilityrandomizer.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.pixelmonmod.pixelmon.api.config.api.data.ConfigPath;
import com.pixelmonmod.pixelmon.api.config.api.yaml.AbstractYamlConfig;

import info.pixelmon.repack.org.spongepowered.objectmapping.ConfigSerializable;
import info.pixelmon.repack.org.spongepowered.objectmapping.meta.Comment;

/**
 * Configuration for the Pixelmon Ability Randomizer.
 *
 * <p>The file is generated at {@code config/PixelmonAbilityRandomizer.yaml} the first
 * time the mod loads. It is a Pixelmon-style YAML config (same system Pixelmon itself
 * uses), so it hot-loads with the rest of Pixelmon's configs.</p>
 */
@ConfigSerializable
@ConfigPath("config/PixelmonAbilityRandomizer.yaml")
public class AbilityRandomizerConfig extends AbstractYamlConfig {

    // ------------------------------------------------------------------
    // Sections
    // ------------------------------------------------------------------

    @Comment("Randomization mode: Mode 1 (species-consistent) takes priority over Mode 2 (fully random) when both are enabled; disable both for vanilla abilities.")
    private ModeSection mode = new ModeSection();

    @Comment("Optional fixed seed for the randomized ability pools; leave at 0 for a unique random seed per world.")
    private SeedSection seed = new SeedSection();

    @Comment("Abilities and type-based restrictions that are never allowed to be randomized onto a Pokemon.")
    private BlacklistSection blacklist = new BlacklistSection();

    @Comment("Pokemon listed here (base species name only) keep their vanilla abilities and are never randomized.")
    private ExclusionsSection exclusions = new ExclusionsSection();

    @Comment("Battle HUD panel that shows the opponent's ability in single wild battles.")
    private BattleHudSection battleHud = new BattleHudSection();

    @Comment("Welcome banner shown in chat when a player joins, pointing them at /randomizerhelp.")
    private MessagesSection messages = new MessagesSection();

    // ------------------------------------------------------------------
    // Section inner classes
    // ------------------------------------------------------------------

    @ConfigSerializable
    public static class ModeSection {
        /**
         * MODE 1 - Species-consistent ability pools (ENABLED by default).
         *
         * <p>Every Pokemon species gets a randomized-but-consistent ability pool: the same
         * number of normal abilities it normally has, plus a hidden ability if it normally
         * has one. Every individual of that species draws from the same pool, and the pool is
         * shared across the whole evolution line (e.g. Meowth and Persian share one pool).
         * The pool is stable across restarts and unique per world (see {@link SeedSection}).
         * If both {@code speciesConsistent} and {@code fullyRandom} are enabled, {@code
         * speciesConsistent} wins. If both are disabled, abilities are left as vanilla Pixelmon
         * (no randomization).</p>
         */
        private boolean speciesConsistent = true;

        /**
         * MODE 2 - Fully random per-individual abilities (DISABLED by default).
         *
         * <p>Every individual Pokemon gets its own random ability, independent of species.
         * Fight ten Rattata and they will most likely all have different abilities. Each
         * individual's ability is stable for that individual (keyed to its UUID) so it persists
         * across logout/restart and does not reroll on its own. Ignored when {@code
         * speciesConsistent} is also enabled.</p>
         */
        @Comment("\nMode 2 - every individual Pokemon gets its own stable random ability, independent of species.")
        private boolean fullyRandom = false;

        @Comment("\nWrite extra debug messages to the log.")
        private boolean debugLogging = false;
    }

    @ConfigSerializable
    public static class SeedSection {
        /**
         * OPTIONAL fixed seed for the randomized ability pools.
         *
         * <p>Leave at 0 (default) for the recommended behavior: each WORLD/SERVER gets its own
         * random seed, generated the first time it loads and stored inside that world's save
         * (<world>/PixelmonAbilityRandomizer-seed.txt). That makes the abilities persistent
         * within a world but different between worlds/servers. Set this to any specific non-zero
         * number ONLY if you want the exact same ability mapping forced across every world and
         * server (e.g. to share a known layout). This overrides the per-world seed.</p>
         */
        private long fixedSeed = 0L;
    }

    @ConfigSerializable
    public static class BlacklistSection {
        /**
         * Master switch for the ability blacklist (ENABLED by default).
         *
         * <p>When true, no Pokemon can be given any ability in {@code abilities} below, and the
         * type-based restrictions are also enforced.</p>
         */
        private boolean enabled = true;

        /**
         * Abilities that NO Pokemon may ever be randomized into.
         *
         * <p>Write each ability by its in-game name (spaces and capitalization are ignored -
         * 'Slow Start', 'slowstart' and 'SlowStart' all match the same ability). Note: the
         * internal placeholder abilities 'ComingSoon' and 'Error' are always excluded regardless
         * of this list, because they are not real abilities.</p>
         */
        @Comment("\nAbilities that no Pokemon may ever be randomized into; name matching ignores spacing and capitalization.")
        private List<String> abilities = new ArrayList<>(Arrays.asList(
            // Self-detrimental / overpowered (kept from the original defaults)
            "Truant",
            "Slow Start",
            "Wonder Guard",
            "Klutz",
            "Revenant",
            // Species- or form-locked signature abilities (do nothing on any other Pokemon)
            "Zen Mode",
            "Schooling",
            "Shields Down",
            "Stance Change",
            "Zero to Hero",
            "Ice Face",
            "Power Construct",
            "Battle Bond",
            "Forecast",
            "Poison Puppeteer",
            "Hunger Switch",
            "Gulp Missile",
            "Disguise",
            "Flower Gift",
            "Commander",
            // Signature abilities with no coded battle effect on a random Pokemon
            "Multitype",
            "RKS System",
            "Honey Gather",
            "ComingSoon",
            // Doubles-only support abilities (inert in single battles)
            "Plus",
            "Minus",
            "Battery",
            "Power Spot",
            "Friend Guard",
            "Healer",
            "Symbiosis",
            "Costar"
        ));

        /**
         * Type-based ability restrictions (only enforced when the blacklist is enabled).
         *
         * <p>These stop obviously-broken or redundant combinations: Levitate is never given to a
         * Flying type; Lightning Rod / Volt Absorb / Motor Drive are never given to a Ground
         * type; Flash Fire is never given to a Fire type; Sap Sipper is never given to a Grass
         * type; Normalize is never given to a Normal type; Water Absorb / Storm Drain are never
         * given to a Water type. For Mode 1 the restriction applies across the whole evolution
         * line, so no member of a line can end up with an illegal ability.</p>
         */
        @Comment("\nBlock obviously-illegal type/ability combinations (e.g. Levitate on Flying types) across the whole evolution line.")
        private boolean enableTypeRestrictions = true;
    }

    @ConfigSerializable
    public static class ExclusionsSection {
        /**
         * Pokemon listed here are LEFT ALONE - they keep their normal vanilla abilities and are
         * never randomized (in either mode). Empty by default.
         *
         * <p>STRUCTURE: write the Pokemon's plain species name, exactly as it appears in-game,
         * one entry per list item (e.g. {@code Pikachu}, {@code Charizard}, {@code Mr. Mime}).
         * Capitalization and surrounding spaces are ignored. Use only the base species name - do
         * NOT include form or regional prefixes. An excluded species is excluded across its whole
         * evolution line only if you list each stage you want excluded; listing 'Meowth' excludes
         * Meowth but not Persian.</p>
         */
        private List<String> pokemon = new ArrayList<>();
    }

    @ConfigSerializable
    public static class BattleHudSection {
        /**
         * Show the opponent's ability on the battle HUD (ENABLED by default).
         *
         * <p>When enabled, an 'abilityInfo' panel appears to the right of the opponent's info
         * container, showing the Pokemon's name and its (randomized) ability. Only shown in
         * normal SINGLE WILD battles - never in trainer, PvP, double, triple, rotation, raid or
         * horde battles.</p>
         */
        private boolean showAbilityInBattleHud = true;

        @Comment("\nHorizontal nudge (GUI pixels) for the ability panel, relative to the right edge of the opponent's info container; positive moves it right.")
        private int abilityPanelXOffset = 0;

        @Comment("\nVertical nudge (GUI pixels) for the ability panel, relative to the top of the opponent's info container; positive moves it down.")
        private int abilityPanelYOffset = 0;
    }

    @ConfigSerializable
    public static class MessagesSection {
        /**
         * Show a welcome banner in chat when a player joins (ENABLED by default).
         *
         * <p>The banner thanks the player and points them at /randomizerhelp. Set to false to
         * stop it from appearing on join.</p>
         */
        private boolean showLoginBanner = true;
    }

    // ------------------------------------------------------------------
    // Getters (delegate to sections, null-safe)
    // ------------------------------------------------------------------

    public boolean isMode1SpeciesConsistent() {
        return mode != null && mode.speciesConsistent;
    }

    public boolean isMode2FullyRandom() {
        return mode != null && mode.fullyRandom;
    }

    public boolean isDebugLogging() {
        return mode != null && mode.debugLogging;
    }

    public long getFixedSeed() {
        return seed != null ? seed.fixedSeed : 0L;
    }

    public boolean isEnableBlacklist() {
        return blacklist != null && blacklist.enabled;
    }

    public List<String> getBlacklistedAbilities() {
        if (blacklist == null || blacklist.abilities == null) {
            return new ArrayList<>();
        }
        return blacklist.abilities;
    }

    public boolean isEnableTypeRestrictions() {
        return blacklist != null && blacklist.enableTypeRestrictions;
    }

    public List<String> getExcludedPokemon() {
        if (exclusions == null || exclusions.pokemon == null) {
            return new ArrayList<>();
        }
        return exclusions.pokemon;
    }

    public boolean isShowAbilityInBattleHud() {
        return battleHud != null && battleHud.showAbilityInBattleHud;
    }

    public int getAbilityPanelXOffset() {
        return battleHud != null ? battleHud.abilityPanelXOffset : 0;
    }

    public int getAbilityPanelYOffset() {
        return battleHud != null ? battleHud.abilityPanelYOffset : 0;
    }

    public boolean isShowLoginBanner() {
        return messages != null && messages.showLoginBanner;
    }

    // ------------------------------------------------------------------
    // Setters (used for seed write-back and tests)
    // ------------------------------------------------------------------

    public void setMode1SpeciesConsistent(boolean value) {
        if (mode != null) {
            mode.speciesConsistent = value;
        }
    }

    public void setMode2FullyRandom(boolean value) {
        if (mode != null) {
            mode.fullyRandom = value;
        }
    }

    public void setDebugLogging(boolean value) {
        if (mode != null) {
            mode.debugLogging = value;
        }
    }

    public void setFixedSeed(long value) {
        if (seed != null) {
            seed.fixedSeed = value;
        }
    }

    public void setEnableBlacklist(boolean value) {
        if (blacklist != null) {
            blacklist.enabled = value;
        }
    }

    public void setBlacklistedAbilities(List<String> value) {
        if (blacklist != null) {
            blacklist.abilities = value;
        }
    }

    public void setEnableTypeRestrictions(boolean value) {
        if (blacklist != null) {
            blacklist.enableTypeRestrictions = value;
        }
    }

    public void setExcludedPokemon(List<String> value) {
        if (exclusions != null) {
            exclusions.pokemon = value;
        }
    }
}
