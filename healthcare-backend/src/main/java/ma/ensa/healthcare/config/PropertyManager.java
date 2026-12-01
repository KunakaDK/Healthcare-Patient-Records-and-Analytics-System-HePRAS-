package ma.ensa.healthcare.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.FileOutputStream;

/**
 * Gestionnaire centralisé des propriétés de configuration.
 * Implémente le pattern Singleton.
 *
 */
public class PropertyManager {
    
    private static final Logger logger = LoggerFactory.getLogger(PropertyManager.class);
    private static PropertyManager instance;
    private final Properties properties;
    private final String environment;

    // Constructeur privé (Singleton)
    private PropertyManager() {
        properties = new Properties();
        environment = determineEnvironment();
        loadProperties();
    }

    /**
     * Point d'accès unique au Singleton.
     *
     */
    public static synchronized PropertyManager getInstance() {
        if (instance == null) {
            instance = new PropertyManager();
        }
        return instance;
    }

    /**
     * Détermine l'environnement actuel (dev, test, prod).
     * Ordre : System Property > Env Variable > Default (dev)
     *
     */
    private String determineEnvironment() {
        String env = System.getProperty("app.env");
        if (env == null) {
            env = System.getenv("APP_ENV");
        }
        if (env == null) {
            env = "dev"; // Par défaut
        }
        logger.info("Environment détecté : {}", env);
        return env;
    }

    /**
     * Charge le fichier properties correspondant à l'environnement.
     *
     */
    private void loadProperties() {
        String fileName = "application-" + environment + ".properties";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                String errorMsg = "Impossible de trouver le fichier de configuration : " + fileName;
                logger.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }
            properties.load(input);
            logger.info("Configuration chargée avec succès depuis : {}", fileName);
        } catch (IOException ex) {
            logger.error("Erreur lors du chargement de la configuration", ex);
            throw new RuntimeException("Erreur de configuration critique", ex);
        }
    }

    // --- Méthodes d'accès aux propriétés ---

    /**
     * Returns a property value. An environment variable named after the key
     * (upper case, dots replaced by underscores, e.g. db.password -> DB_PASSWORD)
     * takes precedence over the properties file, so credentials can be supplied
     * without editing committed files.
     */
    public String getProperty(String key) {
        String envValue = System.getenv(key.toUpperCase().replace('.', '_'));
        return envValue != null ? envValue : properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return value != null ? value : defaultValue;
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        try {
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Valeur invalide pour la clé {} (attendu: int). Utilisation de la valeur par défaut: {}", key, defaultValue);
            return defaultValue;
        }
    }

    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
    
    // --- Méthodes utilitaires d'environnement ---
    
    public boolean isDevelopment() {
        return "dev".equalsIgnoreCase(environment);
    }
    
    public boolean isTest() {
        return "test".equalsIgnoreCase(environment);
    }
    
    public boolean isProduction() {
        return "prod".equalsIgnoreCase(environment);
    }

}