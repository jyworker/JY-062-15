package com.ddz.server;

import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public class ConfigManager {

    private static final String CONFIG_DIR = "config";
    private static final Set<String> SUPPORTED_MODES = new LinkedHashSet<>(Arrays.asList("classic", "laizi", "noshuffle"));

    private final AtomicReference<GameConfig> currentConfig = new AtomicReference<>();
    private volatile String currentMode = "classic";
    private final Yaml yaml = new Yaml();
    private Thread watchThread;
    private volatile boolean running = true;

    public ConfigManager() {
        loadConfig();
        startFileWatcher();
    }

    public GameConfig getConfig() {
        return currentConfig.get();
    }

    public String getCurrentMode() {
        return currentMode;
    }

    public Set<String> getSupportedModes() {
        return Collections.unmodifiableSet(SUPPORTED_MODES);
    }

    public synchronized void switchMode(String mode) {
        if (!SUPPORTED_MODES.contains(mode)) {
            System.err.println("不支持的模式: " + mode + "，支持的模式: " + SUPPORTED_MODES);
            return;
        }
        this.currentMode = mode;
        loadConfig();
        System.out.println("游戏模式已切换为: " + currentConfig.get().getModeName() + " (下一局生效)");
    }

    public synchronized void reload() {
        loadConfig();
    }

    public void shutdown() {
        running = false;
        if (watchThread != null) {
            watchThread.interrupt();
        }
    }

    private void loadConfig() {
        String configFile = CONFIG_DIR + "/" + currentMode + ".yaml";
        try (InputStream is = findConfigStream(configFile)) {
            if (is == null) {
                System.err.println("配置文件未找到: " + configFile + "，使用默认配置");
                currentConfig.set(new GameConfig());
                return;
            }
            Map<String, Object> data = yaml.load(is);
            GameConfig config = mapToConfig(data);
            currentConfig.set(config);
            System.out.println("配置已加载: " + config);
        } catch (Exception e) {
            System.err.println("加载配置文件失败: " + e.getMessage() + "，使用默认配置");
            currentConfig.set(new GameConfig());
        }
    }

    private InputStream findConfigStream(String configFile) throws FileNotFoundException {
        File externalFile = new File(configFile);
        if (externalFile.exists()) {
            return new FileInputStream(externalFile);
        }
        InputStream classpathStream = getClass().getClassLoader().getResourceAsStream(configFile);
        if (classpathStream != null) {
            return classpathStream;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private GameConfig mapToConfig(Map<String, Object> data) {
        GameConfig config = new GameConfig();
        if (data == null) return config;

        if (data.containsKey("mode")) config.setMode((String) data.get("mode"));
        if (data.containsKey("modeName")) config.setModeName((String) data.get("modeName"));
        if (data.containsKey("numPlayers")) config.setNumPlayers(toInt(data.get("numPlayers")));
        if (data.containsKey("landlordCardCount")) config.setLandlordCardCount(toInt(data.get("landlordCardCount")));
        if (data.containsKey("cardsPerPlayer")) config.setCardsPerPlayer(toInt(data.get("cardsPerPlayer")));
        if (data.containsKey("baseBid")) config.setBaseBid(toInt(data.get("baseBid")));
        if (data.containsKey("maxBid")) config.setMaxBid(toInt(data.get("maxBid")));
        if (data.containsKey("bombMultiplier")) config.setBombMultiplier(toInt(data.get("bombMultiplier")));
        if (data.containsKey("springMultiplier")) config.setSpringMultiplier(toInt(data.get("springMultiplier")));
        if (data.containsKey("shuffleDeck")) config.setShuffleDeck((Boolean) data.get("shuffleDeck"));
        if (data.containsKey("laiziEnabled")) config.setLaiziEnabled((Boolean) data.get("laiziEnabled"));
        if (data.containsKey("laiziCardCount")) config.setLaiziCardCount(toInt(data.get("laiziCardCount")));

        return config;
    }

    private int toInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private void startFileWatcher() {
        File externalDir = new File(CONFIG_DIR);
        if (!externalDir.exists() || !externalDir.isDirectory()) {
            return;
        }

        watchThread = new Thread(() -> {
            try {
                WatchService watchService = FileSystems.getDefault().newWatchService();
                Path dirPath = externalDir.toPath().toAbsolutePath();
                dirPath.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);

                System.out.println("配置文件监视器已启动，监听目录: " + dirPath);

                while (running) {
                    WatchKey key;
                    try {
                        key = watchService.take();
                    } catch (InterruptedException | ClosedWatchServiceException e) {
                        break;
                    }

                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();
                        if (kind == StandardWatchEventKinds.OVERFLOW) continue;

                        Path changedFile = ((WatchEvent<Path>) event).context();
                        String fileName = changedFile.toString();

                        if (fileName.equals(currentMode + ".yaml")) {
                            System.out.println("检测到配置文件变更: " + fileName + "，重新加载...");
                            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                            synchronized (ConfigManager.this) {
                                loadConfig();
                            }
                        }
                    }

                    boolean valid = key.reset();
                    if (!valid) break;
                }
            } catch (IOException e) {
                System.err.println("文件监视器异常: " + e.getMessage());
            }
        }, "ConfigWatcher");
        watchThread.setDaemon(true);
        watchThread.start();
    }
}
