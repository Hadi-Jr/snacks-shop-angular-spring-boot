package com.example.demo.configuration;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.security.SecureRandom;
import java.sql.DriverManager;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

/** First-run setup for the standalone, loopback-only portfolio demo. */
public class LocalDemoSetup implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Override
    public void initialize(ConfigurableApplicationContext context) {
        var env = context.getEnvironment();
        if (env.containsProperty("DB_PASSWORD") || env.containsProperty("SPRING_DATASOURCE_PASSWORD")
                || !"jdbc:h2:file:./data/yoursnacks".equals(env.getProperty("spring.datasource.url"))) return;

        Path folder = Path.of("data", "local-demo").toAbsolutePath().normalize();
        try {
            Files.createDirectories(folder);
            try (var channel = FileChannel.open(folder.resolve("setup.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var lock = channel.lock()) {
                var settings = settings(folder);
                String password = settings.getProperty("database.password");
                Path database = folder.resolve("shop.mv.db");
                if (!Files.exists(database)) {
                    // Build privately and publish only a complete catalog, so an interrupted import is retryable.
                    Path temp = Files.createTempDirectory(folder, "seed-");
                    Path seed = temp.resolve("shop");
                    try {
                        try (var connection = DriverManager.getConnection("jdbc:h2:file:" + seed, "sa", password)) {
                            ScriptUtils.executeSqlScript(connection, new ClassPathResource("catalog.sql"));
                        }
                        Files.move(temp.resolve("shop.mv.db"), database);
                    } finally {
                        Files.deleteIfExists(temp.resolve("shop.mv.db"));
                        Files.deleteIfExists(temp.resolve("shop.trace.db"));
                        Files.deleteIfExists(temp);
                    }
                }
                env.getPropertySources().addFirst(new MapPropertySource("localDemo", Map.of(
                    "spring.datasource.url", "jdbc:h2:file:" + folder.resolve("shop") + ";WRITE_DELAY=0",
                    "spring.datasource.username", "sa", "spring.datasource.password", password,
                    "server.address", "127.0.0.1",
                    "jwt.secret", env.getProperty("JWT_SECRET", settings.getProperty("jwt.secret")),
                    "admin.password", env.getProperty("ADMIN_PASSWORD", settings.getProperty("admin.password"))
                )));
                System.out.println("Local shop ready. Admin login details: " + folder.resolve("login.properties"));
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Could not open the local demo in " + folder, ex);
        }
    }

    private Properties settings(Path folder) throws IOException {
        Path file = folder.resolve("login.properties");
        var settings = new Properties();
        if (Files.exists(file)) {
            try (var in = Files.newInputStream(file)) { settings.load(in); }
            return settings;
        }
        if (Files.exists(folder.resolve("shop.mv.db")))
            throw new IOException("Restore login.properties from the same demo backup.");
        settings.setProperty("admin.username", "admin");
        settings.setProperty("admin.password", secret(15));
        settings.setProperty("database.password", secret(24));
        settings.setProperty("jwt.secret", secret(32));
        Path temp = Files.createTempFile(folder, "settings-", ".tmp");
        try {
            try (var out = Files.newOutputStream(temp)) { settings.store(out, "Private local demo settings"); }
            Files.move(temp, file);
        } finally { Files.deleteIfExists(temp); }
        return settings;
    }

    private String secret(int size) {
        byte[] bytes = new byte[size];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().withoutPadding().encodeToString(bytes);
    }
}
