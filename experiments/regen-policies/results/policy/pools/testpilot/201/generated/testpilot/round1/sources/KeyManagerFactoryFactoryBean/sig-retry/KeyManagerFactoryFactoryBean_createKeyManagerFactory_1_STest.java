package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_STest {

    @Test
    public void testCreateKeyManagerFactory() throws Exception {
        // Arrange – configure the factory bean with a known algorithm.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // Use the standard SunX509 algorithm which is guaranteed to be present on the JDK.
        bean.setAlgorithm("SunX509");
        // No explicit provider, keystore or password – the method should handle nulls.
        bean.setProvider(null);
        // The bean does not expose setKeyStore or setPassword methods; they are optional
        // and default to null, so we simply rely on the defaults.

        // Act – create the KeyManagerFactory.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Assert – a non‑null factory is returned and it uses the requested algorithm.
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("KeyManagerFactory algorithm should match the configured value",
                     "SunX509", kmf.getAlgorithm());
    }
}
