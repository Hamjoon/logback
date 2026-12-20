package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * Tests for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_STest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- Prepare a temporary PKCS12 keystore with a single secret key entry -----
        final String password = "testpass";
        final String alias = "mysecret";

        // generate a simple AES secret key
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128);
        SecretKey secretKey = keyGen.generateKey();

        // create an empty PKCS12 keystore and add the secret key entry
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, password.toCharArray());
        KeyStore.ProtectionParameter protParam = new KeyStore.PasswordProtection(password.toCharArray());
        ks.setEntry(alias, new KeyStore.SecretKeyEntry(secretKey), protParam);

        // write the keystore to a temporary file
        File tempFile = File.createTempFile("testkeystore", ".p12");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password.toCharArray());
        }

        // ----- Configure the factory bean to load the keystore we just created -----
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempFile.getAbsolutePath()); // location expects a String path
        bean.setPassword(password);
        bean.setType("PKCS12"); // use PKCS12 which supports secret key entries

        // ----- Invoke the method under test -----
        KeyStore created = bean.createKeyStore();

        // ----- Verify the resulting keystore -----
        assertNotNull("The created KeyStore should not be null", created);
        assertTrue("The keystore should contain the expected alias", created.containsAlias(alias));
        assertEquals("The keystore should contain exactly one entry", 1, created.size());

        // Verify that we can retrieve the entry with the same password protection
        assertNotNull("The entry should be retrievable with the correct protection",
                created.getEntry(alias, protParam));
    }
}
