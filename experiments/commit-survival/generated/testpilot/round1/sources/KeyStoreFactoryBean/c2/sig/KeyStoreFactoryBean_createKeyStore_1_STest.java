package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_createKeyStore_1_STest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary JKS keystore file with a known password
        String password = "testpass";
        File tempFile = File.createTempFile("keystore", ".jks");
        tempFile.deleteOnExit();

        KeyStore originalKs = KeyStore.getInstance("JKS");
        originalKs.load(null, password.toCharArray()); // empty keystore
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            originalKs.store(fos, password.toCharArray());
        }

        // configure the factory bean to load the keystore we just created
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // LocationUtil expects a URL string; prepend "file:" to the absolute path
        bean.setLocation("file:" + tempFile.getAbsolutePath());
        bean.setPassword(password);
        bean.setType("JKS"); // explicit, though JKS is the default

        // ----- act -----------------------------------------------------------
        KeyStore loadedKs = bean.createKeyStore();

        // ----- assert --------------------------------------------------------
        assertNotNull("The created KeyStore should not be null", loadedKs);
        assertEquals("KeyStore type should be JKS", "JKS", loadedKs.getType());
        // the keystore we stored was empty, so size should be zero
        assertEquals("Loaded KeyStore should contain no entries", 0, loadedKs.size());
    }
}
