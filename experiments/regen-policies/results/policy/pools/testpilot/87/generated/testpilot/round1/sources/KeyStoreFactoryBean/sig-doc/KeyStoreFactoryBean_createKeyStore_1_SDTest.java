package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.security.KeyStore;
import java.util.Collections;

/**
 * Tests for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SDTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary JKS keystore file with no entries
        char[] password = "changeit".toCharArray();
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password); // initialise empty keystore

        File tempFile = Files.createTempFile("logback-test-keystore", ".jks").toFile();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password);
        }

        // configure the factory bean to load the keystore we just created
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // LocationUtil understands a "file:" URL; use absolute path prefixed with file:
        bean.setLocation("file:" + tempFile.getAbsolutePath());
        bean.setPassword(new String(password));
        bean.setType("JKS");
        // no provider is set – default provider will be used

        // ----- act -----------------------------------------------------------
        KeyStore loaded = bean.createKeyStore();

        // ----- assert --------------------------------------------------------
        assertNotNull("The created KeyStore should not be null", loaded);
        assertEquals("KeyStore type should be JKS", "JKS", loaded.getType());
        // the keystore we stored was empty, so it should contain no aliases
        assertFalse("Keystore should contain no entries", loaded.aliases().hasMoreElements());

        // ----- cleanup -------------------------------------------------------
        // delete the temporary file
        assertTrue("Temporary keystore file should be deleted", tempFile.delete());
    }
}
