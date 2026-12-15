package Kyo.afkfish.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ConfigManager {

    private Config config;

    private final Gson gson;
    private final File configFile;
    private final File legacyConfigFile;

    private final Executor executor = Executors.newSingleThreadExecutor();

    public ConfigManager(Path configDir) {
        this.gson = new GsonBuilder().setPrettyPrinting().excludeFieldsWithoutExposeAnnotation().create();
        this.configFile = configDir.resolve("afkfish.config").toFile();
        this.legacyConfigFile = configDir.resolve("autofish.config").toFile();
        //run synchronously on first run so our options are available for the AFKFish instance
        readConfig(false);
    }

    public void readConfig(boolean async) {

        Runnable task = () -> {
            try {
                File sourceFile = configFile.exists() ? configFile : (legacyConfigFile.exists() ? legacyConfigFile : null);
                if (sourceFile != null) {
                    String fileContents = FileUtils.readFileToString(sourceFile, StandardCharsets.UTF_8);
                    config = gson.fromJson(fileContents, Config.class);

                    if (config == null) {
                        writeNewConfig();
                        return;
                    }

                    //Persist migrated legacy config or constraints fixes to afkfish.config
                    if (config.enforceConstraints() || sourceFile.equals(legacyConfigFile)) {
                        writeConfig(true);
                    }

                } else { //write new if no config file exists
                    writeNewConfig();
                }

            } catch (Exception e) {
                e.printStackTrace();
                writeNewConfig();
            }
        };

        if (async) executor.execute(task);
        else task.run();
    }

    public void writeNewConfig() {
        config = new Config();
        writeConfig(false);
    }

    public void writeConfig(boolean async) {
        Runnable task = () -> {
            try {
                if (config != null) {
                    String serialized = gson.toJson(config);
                    FileUtils.writeStringToFile(configFile, serialized, StandardCharsets.UTF_8);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        };

        if (async) executor.execute(task);
        else task.run();
    }

    public Config getConfig() {
        return config;
    }
}
