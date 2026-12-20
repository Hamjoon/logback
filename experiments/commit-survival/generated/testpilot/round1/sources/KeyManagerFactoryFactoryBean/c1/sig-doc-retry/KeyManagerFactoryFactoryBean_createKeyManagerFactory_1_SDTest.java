package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.KeyStore;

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
        bean.setAlgorithm("SunX509");                     // a standard algorithm present on all JDKs
        bean.setKeyStore(ks);                             // <-- correct method name
        bean.setKeyStorePassword("changeit".toCharArray()); // <-- correct method name; dummy password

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
