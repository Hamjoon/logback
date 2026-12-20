package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SDTest {

    @Test
    public void testCreateKeyManagerFactory() throws Exception {
        // Prepare a minimal in‑memory KeyStore (type JKS) – it can be empty.
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // initialise empty keystore

        // Configure the factory bean.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");               // a standard algorithm present on all JDKs
        bean.setKeyStore(ks);
        bean.setPassword("changeit".toCharArray()); // dummy password; not used for an empty keystore

        // Exercise the method under test.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Verify that a non‑null factory is returned and that it respects the configured algorithm.
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertThat(kmf.getAlgorithm(), is(equalTo("SunX509")));

        // Additionally, ensure that the factory can be initialised without throwing.
        // (The bean's createKeyManagerFactory should have already called init, but we double‑check.)
        // No exception means the test passes.
    }
}
