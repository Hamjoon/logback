package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyStore;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SDTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException, Exception {
        // Prepare a minimal in‑memory KeyStore (empty is fine for this test)
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // initialise the keystore

        // Configure the factory bean
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");               // a standard algorithm present on most JDKs
        bean.setKeyStore(ks);
        bean.setPassword("changeit".toCharArray()); // dummy password

        // Invoke the method under test
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Verify the result
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm should match the one set on the bean", "SunX509", kmf.getAlgorithm());
        // The provider may be the default one; just ensure it is non‑null
        assertNotNull("Provider should not be null", kmf.getProvider());
    }
}
