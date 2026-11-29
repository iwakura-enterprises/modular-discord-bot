package enterprises.iwakura.modularbot.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import enterprises.iwakura.jean.Jean;
import enterprises.iwakura.jean.LoadOptions;
import enterprises.iwakura.jean.serializer.GsonSerializer;
import enterprises.iwakura.mitya.Mitya;
import enterprises.iwakura.mitya.gson.GsonClassSerializer;
import enterprises.iwakura.mitya.impl.EnvironmentLayer;
import enterprises.iwakura.mitya.impl.FileLayer;
import enterprises.iwakura.mitya.impl.ResourcesLayer;
import enterprises.iwakura.sigewine.core.annotations.Bean;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.requests.GatewayIntent;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Modular Bot Config, extends {@link Jean} to provide configuration management
 */
@Bean
@Slf4j
public class ModularBotConfig {

    public static final Path DEFAULT_CONFIGURATION_DIRECTORY = Path.of(".");
    public static final String DISCORD_PACKAGE = "discord";
    public static final String MODULES_PACKAGE = "modules";
    private static final EnvironmentLayer ENVIRONMENT_LAYER = new EnvironmentLayer();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ModularBotConfig(Mitya mitya) {
        var discordPackage = mitya.register(
            DISCORD_PACKAGE,
            List.of(
                new ResourcesLayer("/config/discord"),
                new FileLayer(DEFAULT_CONFIGURATION_DIRECTORY, "discord"),
                ENVIRONMENT_LAYER
            ),
            List.of(new GsonClassSerializer(gson))
        );

        var modulesPackage = mitya.register(
            MODULES_PACKAGE,
            List.of(
                    new ResourcesLayer("/config/modules"),
                    new FileLayer(DEFAULT_CONFIGURATION_DIRECTORY, "modules"),
                    ENVIRONMENT_LAYER
            ),
            List.of(new GsonClassSerializer(gson))
        );

        log.info("Initializing Mitya packages...");
        mitya.init(discordPackage, modulesPackage);
    }

    /**
     * Discord related settings
     */
    @Data
    public static final class Discord {

        private String token = "### YOUR TOKEN HERE ###";
        private long ownerId = 0L;

        private ShardManager shardManager = new ShardManager();
        private PresenceActivityCycle presenceActivityCycle = new PresenceActivityCycle();

        @Data
        public static final class ShardManager {

            private boolean light = true;
            private List<GatewayIntent> gatewayIntents = new LinkedList<>();

            private int totalShards = 1;
            private List<Integer> shardIds = new LinkedList<>();
            private int minShardId = -1;
            private int maxShardId = -1;
        }

        @Data
        public static final class PresenceActivityCycle {

            private boolean enabled = true;
            private long cycleIntervalMillis = 10000;
        }
    }

    @Data
    public static final class Modules {

        private List<String> moduleDirectories = new ArrayList<>(List.of("./modules"));
        private int amberDownloaderThreads = 64;
        private boolean overrideModuleDependenciesLibraryDirectory = true;
        private boolean crashOnModuleLoadFailure = true;
    }
}
