package eu.shifo.pvp.config;

import eu.shifo.pvp.RandomKB;
import lombok.Getter;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
public class ConfigManager {

    private final Logger logger = RandomKB.getInstance().getLogger();
    private Config config;
    private YamlConfigurationLoader loader;

    public ConfigManager() {
    }

    public void load() throws Exception {
        Path configFile = RandomKB.getInstance().getDataFolder().toPath().resolve("config.yml");

        this.loader = YamlConfigurationLoader.builder()
                .path(configFile)
                .nodeStyle(NodeStyle.BLOCK)
                .build();

        if (Files.exists(configFile)) {
            try {
                ConfigurationNode node = loader.load();
                config = node.get(Config.class);
                save();
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Failed to load config.yml, using defaults", e);
                config = new Config();
                save();
                throw e;
            }
        } else {
            config = new Config();
            save();
        }

    }

    public void save() throws Exception {
        if (loader == null || config == null) {
            return;
        }
        try {
            ConfigurationNode node = loader.createNode();
            node.set(Config.class, config);
            loader.save(node);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to save config.yml", e);
            throw e;
        }
    }
}
