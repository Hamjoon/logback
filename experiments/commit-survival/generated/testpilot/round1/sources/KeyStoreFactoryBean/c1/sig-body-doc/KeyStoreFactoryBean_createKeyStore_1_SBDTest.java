package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_createKeyStore_1_SBDTest {

    @Test
    public void testCreateKeyStoreLoadsFromFile() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary JKS keystore file with a known password.
        String password = "changeit";
        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray()); // initialise empty keystore

        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password.toCharArray());
        }

        // Configure the factory bean to point at the temporary keystore.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // LocationUtil expects a URL string; use the file URL.
        bean.setLocation(tempFile.toURI().toURL().toString());
        bean.setPassword(password);
        bean.setType("JKS"); // explicit, though default is JKS
        // provider left null to use the default provider

        // ----- Act -----------------------------------------------------------
        KeyStore loadedKeyStore = bean.createKeyStore();

        // ----- Assert --------------------------------------------------------
        assertNotNull("The created KeyStore should not be null", loadedKeyStore);
        assertEquals("KeyStore type should be JKS", "JKS", loadedKeyStore.getType());
        // The keystore we stored was empty, so size should be 0.
        assertEquals("Keystore should contain no entries", 0, loadedKeyStore.size());

        // Clean‑up (the file is already scheduled for deletion on JVM exit)
    }
}
