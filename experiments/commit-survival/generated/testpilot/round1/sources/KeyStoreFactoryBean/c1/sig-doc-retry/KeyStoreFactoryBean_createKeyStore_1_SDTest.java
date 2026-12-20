package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.security.KeyStore;
import java.security.KeyStoreException;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * Tests {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SDTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- Prepare a temporary PKCS12 keystore with a secret key entry -----
        String password = "changeit";
        char[] pwdChars = password.toCharArray();
        String alias = "mySecret";

        // create a secret key
        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(128);
        SecretKey secretKey = kg.generateKey();

        // create and initialise the keystore (PKCS12 supports SecretKey entries)
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, pwdChars);
        ks.setEntry(alias,
                new KeyStore.SecretKeyEntry(secretKey),
                new KeyStore.PasswordProtection(pwdChars));

        // write the keystore to a temporary file
        File tempFile = File.createTempFile("test-keystore", ".p12");
        tempFile.deleteOnExit();
        try (OutputStream os = new FileOutputStream(tempFile)) {
            ks.store(os, pwdChars);
        }

        // ----- Configure the factory bean -----
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempFile.getAbsolutePath()); // location expects a string path
        bean.setPassword(password);
        bean.setType("PKCS12"); // use PKCS12 which can hold SecretKey entries
        // provider is optional; we leave it unset to use the default provider

        // ----- Invoke the method under test -----
        KeyStore loadedKs = bean.createKeyStore();

        // ----- Verify the loaded keystore -----
        assertNotNull("KeyStore should not be null", loadedKs);
        assertTrue("Keystore should contain the expected alias",
                loadedKs.containsAlias(alias));

        // Verify that the entry is a SecretKeyEntry and the key material matches
        KeyStore.Entry entry = loadedKs.getEntry(alias, new KeyStore.PasswordProtection(pwdChars));
        assertThat(entry, Matchers.instanceOf(KeyStore.SecretKeyEntry.class));
        SecretKey loadedKey = ((KeyStore.SecretKeyEntry) entry).getSecretKey();
        assertArrayEquals("Secret key bytes should match", secretKey.getEncoded(), loadedKey.getEncoded());
    }
}
