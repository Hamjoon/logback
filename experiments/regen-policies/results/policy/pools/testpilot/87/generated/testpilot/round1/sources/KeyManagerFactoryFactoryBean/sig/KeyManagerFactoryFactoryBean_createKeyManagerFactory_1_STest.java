package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 * The test verifies that a {@link KeyManagerFactory} can be created with a
 * known algorithm and that the returned instance is not {@code null} and
 * uses the requested algorithm.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_STest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Arrange – create the bean and configure it with a standard algorithm.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        // "SunX509" is a standard algorithm that is guaranteed to be present on any
        // JDK that provides the default SunJSSE provider.
        bean.setAlgorithm("SunX509");
        // No provider is set – the default provider will be used.

        // Act – invoke the method under test.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Assert – the factory must be non‑null and must have been created with the
        // requested algorithm.
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm of the created KeyManagerFactory should match the bean setting",
                     "SunX509", kmf.getAlgorithm());
    }
}
