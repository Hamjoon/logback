package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;

/**
 * Test for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_STest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- prepare a temporary empty JKS keystore on disk -----
        File ksFile = File.createTempFile("testkeystore", ".jks");
        ksFile.deleteOnExit();

        String password = "changeit";
        KeyStore emptyKs = KeyStore.getInstance("JKS");
        emptyKs.load(null, password.toCharArray());

        try (FileOutputStream fos = new FileOutputStream(ksFile)) {
            emptyKs.store(fos, password.toCharArray());
        }

        // ----- configure the factory bean -----
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // LocationUtil can resolve a "file:" URL, so we prefix with file:
        bean.setLocation("file:" + ksFile.getAbsolutePath());
        bean.setPassword(password);
        bean.setType("JKS");
        // provider left null (default)

        // ----- invoke the method under test -----
        java.security.KeyStore result = bean.createKeyStore();

        // ----- verify -----
        assertNotNull("KeyStore should not be null", result);
        assertEquals("Loaded keystore should be empty", 0, result.size());
    }
}
