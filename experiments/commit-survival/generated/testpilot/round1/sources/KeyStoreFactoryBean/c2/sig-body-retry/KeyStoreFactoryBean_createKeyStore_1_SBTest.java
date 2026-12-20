package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/**
 * Tests {@link KeyStoreFactoryBean#createKeyStore()}.
 *
 * The original test used a JKS keystore, which does not support storing
 * {@link SecretKey} entries and therefore threw
 * {@code java.security.KeyStoreException: Cannot store non-PrivateKeys}.
 * This version switches to a PKCS12 keystore, which does support secret
 * key entries.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SBTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- prepare a temporary PKCS12 keystore on disk -----
        final String password = "changeit";
        final char[] pwdChars = password.toCharArray();
        final String alias = "mySecret";

        // create an empty PKCS12 keystore (supports SecretKey entries)
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, pwdChars);

        // add a simple secret key entry
        SecretKey secret = new SecretKeySpec("dummy".getBytes(), "AES");
        KeyStore.SecretKeyEntry secretEntry = new KeyStore.SecretKeyEntry(secret);
        KeyStore.ProtectionParameter protParam = new KeyStore.PasswordProtection(pwdChars);
        ks.setEntry(alias, secretEntry, protParam);

        // write the keystore to a temporary file
        File tempFile = File.createTempFile("test-keystore", ".p12");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, pwdChars);
        }

        // ----- configure the factory bean -----
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // LocationUtil expects a URL string; we give a file URL.
        String location = tempFile.toURI().toURL().toString();
        bean.setLocation(location);
        bean.setPassword(password);
        bean.setType("PKCS12"); // explicit, matches the keystore we created
        // provider left null (default provider)

        // ----- invoke the method under test -----
        KeyStore created = bean.createKeyStore();

        // ----- verify the result -----
        assertNotNull("Returned keystore must not be null", created);
        assertTrue("Keystore must contain the expected alias", created.containsKey(alias));

        // verify that the stored secret can be retrieved with the same password
        KeyStore.Entry retrieved = created.getEntry(alias, protParam);
        assertThat(retrieved, Matchers.instanceOf(KeyStore.SecretKeyEntry.class));
        SecretKey retrievedKey = ((KeyStore.SecretKeyEntry) retrieved).getSecretKey();
        assertArrayEquals("Secret key material must match", secret.getEncoded(), retrievedKey.getEncoded());
    }
}
