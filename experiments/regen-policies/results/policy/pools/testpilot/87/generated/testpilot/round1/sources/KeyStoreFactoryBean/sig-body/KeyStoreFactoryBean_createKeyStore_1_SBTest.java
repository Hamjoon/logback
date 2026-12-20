package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;

/**
 * Tests for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SBTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ---------- SUCCESS CASE ----------
        // 1. Create an empty JKS keystore on disk.
        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();

        char[] password = "changeit".toCharArray();
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password); // initialise empty keystore
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password);
        }

        // 2. Configure the factory bean to point at the temporary keystore.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempFile.getAbsolutePath()); // LocationUtil treats a plain path as a file URL.
        bean.setPassword(new String(password));
        bean.setType("JKS"); // default, but set explicitly for clarity.

        // 3. Invoke the method under test.
        KeyStore loaded = bean.createKeyStore();

        // 4. Verify the returned keystore.
        assertNotNull("Returned keystore should not be null", loaded);
        assertThat("Keystore type should be JKS", loaded.getType(), Matchers.equalToIgnoringCase("JKS"));
        // The keystore we stored was empty, so it should contain no aliases.
        assertTrue("Keystore should be empty", loaded.aliases().hasMoreElements() == false);

        // ---------- FAILURE CASE ----------
        // 5. Verify that a missing location results in IllegalArgumentException.
        KeyStoreFactoryBean beanMissingLocation = new KeyStoreFactoryBean();
        beanMissingLocation.setPassword(new String(password));
        beanMissingLocation.setType("JKS");

        try {
            beanMissingLocation.createKeyStore();
            fail("Expected IllegalArgumentException when location is not set");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("location is required"));
        }
    }
}
