package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;

/**
 * Tests for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SBTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary JKS keystore file with no entries
        String password = "changeit";
        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray()); // empty keystore
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password.toCharArray());
        }

        // configure the bean to load the keystore we just created
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("file:" + tempFile.getAbsolutePath()); // LocationUtil expects a URL‑like string
        bean.setPassword(password);
        bean.setType("JKS"); // explicit, although JKS is the default
        // provider is optional; we leave it null to use the default provider

        // ----- act -----------------------------------------------------------
        KeyStore loaded = bean.createKeyStore();

        // ----- assert --------------------------------------------------------
        assertNotNull("createKeyStore should return a non‑null KeyStore", loaded);
        assertEquals("KeyStore type should be JKS", "JKS", loaded.getType());
        assertEquals("Loaded keystore should be empty (size 0)", 0, loaded.size());
    }
}
