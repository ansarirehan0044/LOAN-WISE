package loanwise.api;

import com.sun.net.httpserver.HttpServer;
import loanwise.api.config.ApiConfig;
import loanwise.api.router.ApiRouter;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Bootstrap and lifecycle manager for the LoanWise Core Java HttpServer.
 */
public class ApiServer {
    private HttpServer server;
    private ExecutorService executor;

    public void start() throws IOException {
        InetSocketAddress address = new InetSocketAddress(ApiConfig.HOST, ApiConfig.PORT);
        server = HttpServer.create(address, ApiConfig.BACKLOG);
        executor = Executors.newFixedThreadPool(ApiConfig.THREAD_POOL_SIZE);
        server.setExecutor(executor);
        ApiRouter.registerRoutes(server);
        server.start();

        System.out.println("====================================================");
        System.out.println("LoanWise API Server started");
        System.out.println("Base URL   : " + ApiConfig.BASE_URL);
        System.out.println("Health URL : " + ApiConfig.BASE_URL + "/health");
        System.out.println("Press Ctrl+C to stop gracefully.");
        System.out.println("====================================================");
    }

    public void stop() {
        if (server != null) {
            server.stop(ApiConfig.SHUTDOWN_DELAY_SECONDS);
            server = null;
        }
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(ApiConfig.SHUTDOWN_DELAY_SECONDS, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException ex) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            executor = null;
        }
        System.out.println("LoanWise API Server stopped gracefully.");
    }

    public static void main(String[] args) {
        ApiServer apiServer = new ApiServer();
        Runtime.getRuntime().addShutdownHook(new Thread(apiServer::stop, "loanwise-shutdown-hook"));
        try {
            apiServer.start();
        } catch (IOException ex) {
            System.err.println("Failed to start LoanWise API Server on "
                    + ApiConfig.HOST + ":" + ApiConfig.PORT + " - " + ex.getMessage());
            System.exit(1);
        }
    }
}
