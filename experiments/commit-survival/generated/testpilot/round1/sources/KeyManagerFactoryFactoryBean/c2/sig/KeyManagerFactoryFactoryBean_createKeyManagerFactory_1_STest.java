package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 *
 * The test verifies that the factory bean creates a {@link KeyManagerFactory}
 * instance whose algorithm matches the algorithm that was configured on the bean.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_STest {

    @Test
    public void testCreateKeyManagerFactory() throws Exception {
        // Arrange: create the bean and configure a known algorithm.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedAlgorithm = KeyManagerFactory.getDefaultAlgorithm(); // e.g. "SunX509"
        bean.setAlgorithm(expectedAlgorithm);
        // No provider is set – the default provider should be used.

        // Act: invoke the method under test.
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Assert: the returned factory is not null and uses the expected algorithm.
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("KeyManagerFactory algorithm should match the bean configuration",
                     expectedAlgorithm, kmf.getAlgorithm());
    }
}
