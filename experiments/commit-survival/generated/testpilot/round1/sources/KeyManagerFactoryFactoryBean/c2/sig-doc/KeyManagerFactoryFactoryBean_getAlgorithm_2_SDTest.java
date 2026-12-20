package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean without configuring an algorithm.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // When no algorithm is set, the default algorithm from KeyManagerFactory should be returned.
        String expectedDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is configured", expectedDefault, bean.getAlgorithm());

        // Configure a custom algorithm and verify that the bean returns it.
        String customAlg = "MyCustomAlg";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the configured algorithm to be returned", customAlg, bean.getAlgorithm());
    }
}
