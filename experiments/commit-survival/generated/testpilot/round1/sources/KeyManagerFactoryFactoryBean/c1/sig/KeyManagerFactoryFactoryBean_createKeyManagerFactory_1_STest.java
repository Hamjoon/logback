package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import java.security.KeyStore;

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_STest {

    @Test
    public void testCreateKeyManagerFactory() throws Exception {
        // Arrange: create a bean and configure it with a known algorithm and a simple KeyStore
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algorithm = "SunX509";                     // a standard algorithm that is always present
        bean.setAlgorithm(algorithm);

        // Prepare an empty in‑memory KeyStore
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);                              // initialise the keystore
        bean.setKeyStore(ks);
        bean.setPassword("changeit".toCharArray());

        // Act: invoke the method under test
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Assert: the factory is created and uses the algorithm we supplied
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm of the created KeyManagerFactory should match the bean setting",
                algorithm, kmf.getAlgorithm());

        // Additional sanity check: the factory should be initialised with the supplied keystore
        // (calling getKeyManagers() will trigger the internal init if it hasn't happened yet)
        assertNotNull("Key managers should be obtainable after creation", kmf.getKeyManagers());
    }
}
