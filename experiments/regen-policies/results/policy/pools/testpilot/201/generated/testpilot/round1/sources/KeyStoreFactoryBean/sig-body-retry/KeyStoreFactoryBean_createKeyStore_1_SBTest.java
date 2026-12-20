package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.security.KeyStore;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/**
 * Tests for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SBTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary JCEKS keystore file with a single secret key entry.
        final String password = "changeit";
        final String alias = "mySecret";
        final SecretKey secretKey = new SecretKeySpec("dummy".getBytes(), "AES");

        File tempFile = File.createTempFile("test-keystore", ".jceks");
        tempFile.deleteOnExit();

        // JCEKS supports SecretKey entries, unlike JKS.
        KeyStore ks = KeyStore.getInstance("JCEKS");
        ks.load(null, password.toCharArray());
        ks.setEntry(alias,
                new KeyStore.SecretKeyEntry(secretKey),
                new KeyStore.PasswordProtection(password.toCharArray()));
        try (OutputStream os = new FileOutputStream(tempFile)) {
            ks.store(os, password.toCharArray());
        }

        // Configure the factory bean to load the keystore we just created.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // LocationUtil treats a string that starts with "file:" as a file URL.
        bean.setLocation("file:" + tempFile.getAbsolutePath());
        bean.setPassword(password);
        bean.setType("JCEKS"); // explicit, must match the keystore type we created.

        // ----- Act -----------------------------------------------------------
        KeyStore loadedKs = bean.createKeyStore();

        // ----- Assert --------------------------------------------------------
        assertNotNull("KeyStore should not be null", loadedKs);
        assertTrue("Loaded keystore must contain the expected alias",
                loadedKs.containsAlias(alias));

        // Verify that the entry is indeed a SecretKeyEntry with the same algorithm.
        KeyStore.Entry entry = loadedKs.getEntry(alias,
                new KeyStore.PasswordProtection(password.toCharArray()));
        assertTrue("Entry should be a SecretKeyEntry", entry instanceof KeyStore.SecretKeyEntry);
        SecretKey loadedKey = ((KeyStore.SecretKeyEntry) entry).getSecretKey();
        assertEquals("Algorithm of loaded key must match",
                secretKey.getAlgorithm(), loadedKey.getAlgorithm());
    }
}
