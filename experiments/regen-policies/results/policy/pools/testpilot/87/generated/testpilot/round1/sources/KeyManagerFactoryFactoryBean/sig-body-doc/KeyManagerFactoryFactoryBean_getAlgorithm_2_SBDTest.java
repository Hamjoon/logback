package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Arrange: create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act & Assert 1: when no algorithm is configured the default algorithm should be returned
        String expectedDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is set", expectedDefault, bean.getAlgorithm());

        // Act & Assert 2: after configuring an algorithm the same value should be returned
        String customAlg = "CustomAlg";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the configured algorithm to be returned", customAlg, bean.getAlgorithm());
    }
}
