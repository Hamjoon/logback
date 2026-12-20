package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import java.security.KeyStore;

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Prepare an empty KeyStore (required for bean initialization)
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // initialize empty keystore

        // Create the factory bean and configure it
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");               // the algorithm we want to test
        bean.setKeyStore(ks);                     // provide the keystore
        bean.setKeyStorePassword(new char[0]);    // empty password

        // Initialise the bean (calls afterPropertiesSet internally)
        bean.afterPropertiesSet();

        // Retrieve the created KeyManagerFactory
        KeyManagerFactory kmf = bean.getObject();

        // Verify that the bean produced a non‑null instance
        assertNotNull("KeyManagerFactory should not be null", kmf);
        // Verify that the algorithm used by the KeyManagerFactory matches the one we set
        assertEquals("Algorithm should be the one set via setAlgorithm()", "PKIX", kmf.getAlgorithm());
    }
}
