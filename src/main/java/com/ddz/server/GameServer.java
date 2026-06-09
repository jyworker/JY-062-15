package com.ddz.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameServer {
    private static final int PORT = 12345;
    private static final int MAX_THREADS = 10;

    public void start() {
        ExecutorService threadPool = Executors.newFixedThreadPool(MAX_THREADS);
        ConfigManager configManager = new ConfigManager();
        GameRoom gameRoom = new GameRoom(configManager);

        startConsoleHandler(configManager);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("斗地主服务器已启动，在端口 " + PORT + " 上等待玩家连接...");
            System.out.println("当前模式: " + configManager.getConfig().getModeName());
            System.out.println("服务器控制台命令: mode <classic|laizi|noshuffle> 切换模式, modes 查看可用模式, config 查看当前配置, quit 关闭服务器");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("新玩家连接: " + clientSocket.getRemoteSocketAddress());
                threadPool.execute(new ClientHandler(clientSocket, gameRoom));
            }
        } catch (IOException e) {
            System.err.println("服务器启动失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            configManager.shutdown();
            threadPool.shutdown();
        }
    }

    private void startConsoleHandler(ConfigManager configManager) {
        Thread consoleThread = new Thread(() -> {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    if (line.startsWith("mode ")) {
                        String mode = line.substring(5).trim();
                        configManager.switchMode(mode);
                    } else if (line.equals("modes")) {
                        System.out.println("可用模式: " + configManager.getSupportedModes());
                    } else if (line.equals("config")) {
                        System.out.println("当前配置: " + configManager.getConfig());
                    } else if (line.equals("quit")) {
                        System.out.println("正在关闭服务器...");
                        System.exit(0);
                    } else {
                        System.out.println("未知命令: " + line);
                        System.out.println("可用命令: mode <classic|laizi|noshuffle>, modes, config, quit");
                    }
                }
            } catch (IOException e) {
                System.err.println("控制台读取异常: " + e.getMessage());
            }
        }, "ConsoleHandler");
        consoleThread.setDaemon(true);
        consoleThread.start();
    }
}
