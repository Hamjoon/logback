package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.KeyStore;

import static org.junit.Assert.*;

/**
 * Tests {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SDTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary JKS keystore file (empty)
        String password = "changeit";
        char[] pwdChars = password.toCharArray();

        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, pwdChars); // initialise empty keystore
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, pwdChars);
        }

        // configure the factory bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // KeyStoreFactoryBean expects a location that can be resolved by LocationUtil.
        // Using the "file:" URL scheme guarantees correct resolution.
        bean.setLocation("file:" + tempFile.getAbsolutePath());
        bean.setPassword(password);
        bean.setType("JKS");
        // provider is optional – we leave it unset to use the default provider

        // ----- act -----------------------------------------------------------
        KeyStore created = bean.createKeyStore();

        // ----- assert --------------------------------------------------------
        assertNotNull("createKeyStore should not return null", created);
        assertEquals("Keystore type should be JKS", "JKS", created.getType());
        assertEquals("Keystore should be empty (size 0)", 0, created.size());

        // verify that the keystore can be loaded again with the same password
        // (this also checks that the bean correctly applied the password)
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            // no‑op – just ensuring the file is still accessible
        }

        // reload manually to compare
        KeyStore manual = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            manual.load(fis, pwdChars);
        }
        assertEquals("Manually loaded keystore should have same size", created.size(), manual.size());
    }
}
