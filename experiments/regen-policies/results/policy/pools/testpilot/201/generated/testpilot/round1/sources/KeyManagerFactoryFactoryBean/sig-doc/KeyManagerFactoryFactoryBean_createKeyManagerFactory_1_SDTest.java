package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SDTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchProviderException, NoSuchAlgorithmException, Exception {
        // Arrange – create a bean and configure it with a known algorithm and a simple keystore.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Use the standard SunX509 algorithm which is guaranteed to be present on the JDK.
        String algorithm = "SunX509";
        bean.setAlgorithm(algorithm);

        // Initialise an empty in‑memory keystore (type "JKS" is always available).
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // empty keystore
        bean.setKeyStore(ks);

        // Provide a dummy password – the keystore is empty so it will never be used.
        char[] password = "dummy".toCharArray();
        bean.setPassword(password);

        // Act – create the KeyManagerFactory.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Assert – the factory is non‑null and configured with the expected algorithm.
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("KeyManagerFactory algorithm should match the bean configuration",
                     algorithm, kmf.getAlgorithm());

        // Additionally verify that the factory can be initialised without throwing.
        // (The bean should have already called init internally, but we double‑check.)
        kmf.init(ks, password);
    }
}
