package com.vlastny.guardian;

import eu.darkbot.api.PluginAPI;
import eu.darkbot.api.config.ConfigSetting;
import eu.darkbot.api.config.annotations.Configuration;
import eu.darkbot.api.config.annotations.Number;
import eu.darkbot.api.config.annotations.Option;
import eu.darkbot.api.extensions.Configurable;
import eu.darkbot.api.extensions.Feature;
import eu.darkbot.api.extensions.Module;
import eu.darkbot.api.game.entities.Player;
import eu.darkbot.api.game.other.Locatable;
import eu.darkbot.api.managers.AttackAPI;
import eu.darkbot.api.managers.EntitiesAPI;
import eu.darkbot.api.managers.HeroAPI;
import eu.darkbot.api.managers.MovementAPI;
import eu.darkbot.shared.modules.LootModule;

import java.util.Comparator;
import java.util.Optional;

@Feature(name = "Guardian Kill & Collect", description = "Kill & Collect s automatickym utokom na nepriatelov")
public class GuardianLootModule extends LootModule implements Module, Configurable<GuardianLootModule.Config> {

    private final HeroAPI hero;
    private final EntitiesAPI entities;
    private final AttackAPI attack;
    private final MovementAPI movement;
    private Config config;

    public GuardianLootModule(PluginAPI api) {
        super(api);
        this.hero = api.requireAPI(HeroAPI.class);
        this.entities = api.requireAPI(EntitiesAPI.class);
        this.attack = api.requireAPI(AttackAPI.class);
        this.movement = api.requireAPI(MovementAPI.class);
    }

    @Override
    public void setConfig(ConfigSetting<Config> setting) {
        this.config = setting.getValue();
    }

    @Override
    public void onTickModule() {
        int range = config != null ? config.attackRange : 1500;
        int dist = config != null ? config.keepDistance : 550;

        Optional<? extends Player> enemy = entities.getPlayers().stream()
                .filter(p -> p.isValid() && p.getEntityInfo().isEnemy())
                .filter(p -> !p.isBlacklisted())
                .filter(p -> hero.distanceTo(p) <= range)
                .min(Comparator.comparingDouble(hero::distanceTo));

        if (enemy.isPresent()) {
            Player target = enemy.get();
            attack.setTarget(target);
            attack.tryLockAndAttack();

            if (hero.distanceTo(target) > dist) {
                movement.moveTo(Locatable.of(target.getX(), target.getY()));
            }
            return;
        }

        super.onTickModule();
    }

    @Configuration("guardian_loot")
    public static class Config {
        @Option("Dosah detekcie nepriatela")
        @Number(min = 300, max = 3000, step = 100)
        public int attackRange = 1500;

        @Option("Bojova vzdialenost od ciela")
        @Number(min = 200, max = 900, step = 50)
        public int keepDistance = 550;
    }
}
