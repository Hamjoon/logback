package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;

/**
 * Tests for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_STest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary, empty keystore on disk
        // -----------------------------------------------------------------
        String password = "changeit";
        String ksType = KeyStore.getDefaultType(); // usually "JKS"
        File tempFile = File.createTempFile("logback-test-keystore", ".jks");
        tempFile.deleteOnExit();

        KeyStore ks = KeyStore.getInstance(ksType);
        ks.load(null, password.toCharArray()); // initialise empty keystore
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password.toCharArray());
        }

        // -----------------------------------------------------------------
        // 2. Configure the factory bean to load the keystore we just created
        // -----------------------------------------------------------------
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // LocationUtil expects a URL; prepend "file:" so the bean can resolve it.
        bean.setLocation("file:" + tempFile.getAbsolutePath());

        bean.setPassword(password);
        bean.setType(ksType);
        // provider left null (default provider)

        // -----------------------------------------------------------------
        // 3. Invoke the method under test
        // -----------------------------------------------------------------
        KeyStore loadedKs = bean.createKeyStore();

        // -----------------------------------------------------------------
        // 4. Verify the returned keystore
        // -----------------------------------------------------------------
        assertNotNull("Returned KeyStore should not be null", loadedKs);
        assertEquals("Keystore type should match the configured type", ksType, loadedKs.getType());

        // The keystore we stored was empty – it should contain no aliases
        assertFalse("Keystore should be empty (no aliases)", loadedKs.aliases().hasMoreElements());

        // Additionally, verify that the keystore can be accessed with the same password
        // (i.e., no exception is thrown when we try to retrieve a non‑existent entry)
        assertNull("Retrieving a non‑existent entry should return null",
                loadedKs.getCertificate("nonexistent"));
    }
}
