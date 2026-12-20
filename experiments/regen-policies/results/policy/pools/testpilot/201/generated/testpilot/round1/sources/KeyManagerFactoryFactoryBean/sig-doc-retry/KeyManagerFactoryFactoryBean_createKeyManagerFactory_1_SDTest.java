package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 *
 * The original test attempted to call {@code setKeyStore} and {@code setPassword}
 * on {@link KeyManagerFactoryFactoryBean}, but those mutators are not part of the
 * public API of the class in the current Logback version.  The test has therefore
 * been rewritten to configure only the algorithm (which *is* a public setter) and
 * to perform the keystore initialisation directly on the returned
 * {@link KeyManagerFactory} instance.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SDTest {

    @Test
    public void testCreateKeyManagerFactory()
            throws NoSuchProviderException, NoSuchAlgorithmException, Exception {

        // Arrange – create a bean and configure it with a known algorithm.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Use the standard SunX509 algorithm which is guaranteed to be present on the JDK.
        String algorithm = "SunX509";
        bean.setAlgorithm(algorithm);

        // Act – create the KeyManagerFactory.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Assert – the factory is non‑null and configured with the expected algorithm.
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("KeyManagerFactory algorithm should match the bean configuration",
                     algorithm, kmf.getAlgorithm());

        // Additionally verify that the factory can be initialised without throwing.
        // Initialise an empty in‑memory keystore (type "JKS" is always available).
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // empty keystore

        // Provide a dummy password – the keystore is empty so it will never be used.
        char[] password = "dummy".toCharArray();

        // The bean does not expose setters for the keystore/password, so we initialise
        // the factory directly.
        kmf.init(ks, password);
    }
}
