package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act & Assert 1: when no algorithm is configured, the default algorithm should be returned
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is set", defaultAlg, bean.getAlgorithm());

        // Act & Assert 2: when an algorithm is explicitly set, that value should be returned
        String customAlg = "CustomAlg";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the explicitly set algorithm to be returned", customAlg, bean.getAlgorithm());
    }
}
