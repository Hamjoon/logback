package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;

/**
 * Tests {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SBDTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. create a temporary JKS keystore file with a known password
        String password = "changeit";
        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();

        KeyStore emptyStore = KeyStore.getInstance("JKS");
        emptyStore.load(null, password.toCharArray()); // initialise empty keystore
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            emptyStore.store(fos, password.toCharArray());
        }

        // 2. configure the factory bean to load the keystore we just created
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // LocationUtil.urlForResource expects a URL, not a plain file path.
        // Using the file URI guarantees correct resolution on all platforms.
        bean.setLocation(tempFile.toURI().toString());

        bean.setPassword(password);
        bean.setType("JKS");          // explicit type (optional – default is JKS)
        // provider is left null to use the platform default

        // ----- act -----------------------------------------------------------
        KeyStore loadedStore = bean.createKeyStore();

        // ----- assert --------------------------------------------------------
        assertNotNull("The created KeyStore should not be null", loadedStore);
        assertEquals("Keystore type should be JKS", "JKS", loadedStore.getType());

        // The keystore we stored was empty, so it should contain no entries
        assertEquals("Keystore should be empty", 0, loadedStore.size());

        // Verify that the loaded keystore can be accessed with the same password
        // (i.e., no exception is thrown when we try to retrieve a non‑existent entry)
        assertNull("Retrieving a non‑existent alias should return null",
                loadedStore.getCertificate("nonexistent"));
    }
}
