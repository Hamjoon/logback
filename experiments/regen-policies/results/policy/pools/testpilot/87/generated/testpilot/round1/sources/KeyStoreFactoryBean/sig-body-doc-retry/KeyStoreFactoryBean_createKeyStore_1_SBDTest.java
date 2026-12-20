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
public class KeyStoreFactoryBean_createKeyStore_1_SBDTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- 1. Prepare an empty JKS keystore on disk -----
        String password = "changeit";
        char[] pwdChars = password.toCharArray();

        // create a temporary file that will hold the keystore
        File ksFile = File.createTempFile("test-keystore", ".jks");
        ksFile.deleteOnExit();

        // initialise an empty keystore and store it
        KeyStore emptyKs = KeyStore.getInstance("JKS");
        emptyKs.load(null, pwdChars); // creates an empty keystore
        try (FileOutputStream fos = new FileOutputStream(ksFile)) {
            emptyKs.store(fos, pwdChars);
        }

        // ----- 2. Configure the factory bean -----
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // LocationUtil expects a URL‑style location. Using the URI string (e.g. "file:/…")
        // guarantees that the bean can resolve the file correctly.
        bean.setLocation(ksFile.toURI().toString());

        bean.setPassword(password);
        bean.setType("JKS"); // explicit, though the default is also JKS

        // ----- 3. Invoke the method under test -----
        KeyStore createdKs = bean.createKeyStore();

        // ----- 4. Verify the result -----
        assertNotNull("createKeyStore should not return null", createdKs);
        assertEquals("Keystore type must match the configured type", "JKS", createdKs.getType());
        assertEquals("Keystore should be empty (no entries)", 0, createdKs.size());

        // sanity check: the keystore can be loaded again with the same password
        // (this also proves that the underlying file was read correctly)
        KeyStore reloaded = KeyStore.getInstance("JKS");
        try (java.io.FileInputStream fis = new java.io.FileInputStream(ksFile)) {
            reloaded.load(fis, pwdChars);
        }
        assertEquals("Reloaded keystore must have the same size", 0, reloaded.size());
    }
}
