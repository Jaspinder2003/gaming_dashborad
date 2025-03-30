package server;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class TCPserverLoadTester extends Application {
    public static final int PORT = 12345;
    public static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    public static final List<String> usernames = new CopyOnWriteArrayList<>();
    private static final AtomicInteger messageCount = new AtomicInteger(0);

    private Label threadLabel = new Label("Active Threads: 0");
    private Label clientLabel = new Label("Connected Clients: 0");
    private Label mpsLabel = new Label("Messages/sec: 0");
    private Label cpuLabel = new Label("CPU Load: 0%");
    private Label memoryLabel = new Label("Memory Usage: 0 MB");
    private XYChart.Series<Number, Number> mpsSeries = new XYChart.Series<>();
    private int timeCounter = 0;

    private static final int INITIAL_CLIENTS = 10;
    private static final int MAX_CLIENTS = 1000;
    private static final int CLIENT_INCREMENT = 10;
    private static final int MESSAGE_INTERVAL_MS = 1000;
    private static final ExecutorService clientPool = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        new Thread(() -> startServer()).start();
        launch(args);
    }

    public static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[SERVER] Server started on port " + PORT);

            new Thread(() -> generateClientLoad()).start();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void generateClientLoad() {
        int clientCount = 0;
        while (clientCount < MAX_CLIENTS) {
            for (int i = 0; i < CLIENT_INCREMENT && clientCount < MAX_CLIENTS; i++) {
                int id = clientCount;
                clientPool.submit(() -> simulateBotClient(id));
                clientCount++;
            }
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private static void simulateBotClient(int id) {
        try {
            Socket socket = new Socket("localhost", PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            in.readLine();
            out.println("Bot" + id);
            in.readLine();

            while (true) {
                out.println("Bot" + id + " says hello at " + System.currentTimeMillis());
                Thread.sleep(MESSAGE_INTERVAL_MS);
            }

        } catch (Exception e) {
            System.out.println("[BOT-" + id + "] Disconnected or failed: " + e.getMessage());
        }
    }

    public static void broadcast(String message) {
        messageCount.incrementAndGet();
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.sendMessage(message);
            }
        }
    }

    public static void removeClient(ClientHandler client) {
        clients.remove(client);
        usernames.remove(client.getUsername());
    }

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(10);
        root.getChildren().addAll(threadLabel, clientLabel, mpsLabel, cpuLabel, memoryLabel);

        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Time (s)");
        yAxis.setLabel("Messages/sec");

        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Server Load Monitor");
        mpsSeries.setName("MPS");
        lineChart.getData().add(mpsSeries);

        root.getChildren().add(lineChart);

        Scene scene = new Scene(root, 700, 500);
        primaryStage.setTitle("TCP Server Monitor");
        primaryStage.setScene(scene);
        primaryStage.show();

        startMonitoring();
    }

    public void startMonitoring() {
        Timer uiTimer = new Timer();
        uiTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                int threads = Thread.activeCount();
                int clientsConnected = clients.size();
                int mps = messageCount.getAndSet(0);
                long usedMemMB = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
                double cpuLoad = getSystemCpuLoad();

                Platform.runLater(() -> {
                    threadLabel.setText("Active Threads: " + threads);
                    clientLabel.setText("Connected Clients: " + clientsConnected);
                    mpsLabel.setText("Messages/sec: " + mps);
                    cpuLabel.setText("CPU Load: " + String.format("%.2f", cpuLoad * 100) + "%");
                    memoryLabel.setText("Memory Usage: " + usedMemMB + " MB");
                    mpsSeries.getData().add(new XYChart.Data<>(timeCounter++, mps));
                    if (mpsSeries.getData().size() > 30) {
                        mpsSeries.getData().remove(0);
                    }
                });
            }
        }, 0, 1000);
    }

    private double getSystemCpuLoad() {
        com.sun.management.OperatingSystemMXBean osBean =
                (com.sun.management.OperatingSystemMXBean) java.lang.management.ManagementFactory.getOperatingSystemMXBean();
        return osBean.getSystemCpuLoad();
    }
}