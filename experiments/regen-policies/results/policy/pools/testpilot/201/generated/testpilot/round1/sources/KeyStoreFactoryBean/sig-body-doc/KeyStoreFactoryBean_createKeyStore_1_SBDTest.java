package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;
import java.net.URL;

/**
 * Tests for {@link KeyStoreFactoryBean#createKeyStore()}.
 */
public class KeyStoreFactoryBean_createKeyStore_1_SBDTest {

    @Test
    public void testCreateKeyStore() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. Create a temporary JKS keystore file with a known password.
        String password = "changeit";
        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray()); // initialise empty keystore
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password.toCharArray());
        }

        // 2. Configure the factory bean to load the keystore we just created.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // LocationUtil.urlForResource can handle a file URL string.
        String location = tempFile.toURI().toURL().toString();
        bean.setLocation(location);
        bean.setPassword(password);
        bean.setType("JKS"); // explicit, though JKS is the default

        // ----- act -----------------------------------------------------------
        KeyStore loadedKeyStore = bean.createKeyStore();

        // ----- assert --------------------------------------------------------
        assertNotNull("The created KeyStore should not be null", loadedKeyStore);
        assertThat("KeyStore type should be JKS", loadedKeyStore.getType(), equalTo("JKS"));
        // The keystore we stored was empty; verify that it contains no aliases.
        assertTrue("Keystore should be empty", loadedKeyStore.aliases().hasMoreElements() == false);
    }
}
