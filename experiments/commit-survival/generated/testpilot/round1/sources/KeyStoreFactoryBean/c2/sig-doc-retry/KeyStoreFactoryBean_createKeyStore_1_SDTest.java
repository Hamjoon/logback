package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;
import java.io.IOException;
import javax.crypto.spec.SecretKeySpec;

/**
 * Tests {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SDTest {

    @Test
    public void testCreateKeyStore() throws NoSuchProviderException,
                                            NoSuchAlgorithmException,
                                            KeyStoreException,
                                            IOException,
                                            CertificateException,
                                            java.security.UnrecoverableEntryException {
        // -----------------------------------------------------------------
        // 1. Build a temporary JCEKS keystore containing a simple secret entry.
        // -----------------------------------------------------------------
        final char[] password = "testpass".toCharArray();
        final String alias = "mySecret";

        // JCEKS supports SecretKey entries, JKS does not.
        KeyStore original = KeyStore.getInstance("JCEKS");
        original.load(null, password); // initialise empty keystore

        SecretKeySpec secretKey = new SecretKeySpec("secret".getBytes(), "AES");
        KeyStore.SecretKeyEntry secretEntry = new KeyStore.SecretKeyEntry(secretKey);
        KeyStore.ProtectionParameter protParam = new KeyStore.PasswordProtection(password);
        original.setEntry(alias, secretEntry, protParam);

        // Persist the keystore to a temporary file.
        File tempFile = File.createTempFile("testkeystore", ".jceks");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            original.store(fos, password);
        }

        // ---------------------------------------------------------------
        // 2. Configure the factory bean to load the keystore we just wrote.
        // ---------------------------------------------------------------
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // KeyStoreFactoryBean expects a location string; a plain file path works.
        bean.setLocation(tempFile.getAbsolutePath());
        bean.setPassword(new String(password));
        bean.setType("JCEKS"); // explicit type to match the stored keystore

        // ---------------------------------------------------------------
        // 3. Invoke the method under test.
        // ---------------------------------------------------------------
        KeyStore created = bean.createKeyStore();

        // ---------------------------------------------------------------
        // 4. Verify the returned keystore matches expectations.
        // ---------------------------------------------------------------
        assertNotNull("Returned keystore should not be null", created);
        assertEquals("Keystore type should be JCEKS", "JCEKS", created.getType());
        assertTrue("Keystore should contain the expected alias", created.containsAlias(alias));

        // Retrieve the entry and assert its type.
        KeyStore.Entry retrieved = created.getEntry(alias, protParam);
        assertNotNull("Retrieved entry should not be null", retrieved);
        assertThat("Entry should be a SecretKeyEntry", retrieved,
                Matchers.instanceOf(KeyStore.SecretKeyEntry.class));
    }
}
