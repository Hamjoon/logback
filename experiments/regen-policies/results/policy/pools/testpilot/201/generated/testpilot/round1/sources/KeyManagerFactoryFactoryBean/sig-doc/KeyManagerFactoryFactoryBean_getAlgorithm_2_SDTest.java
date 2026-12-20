package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyManagerFactory;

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
        assertEquals("Expected the default algorithm when none is configured",
                     expectedDefault, bean.getAlgorithm());

        // Configure a custom algorithm and verify that it is returned.
        String customAlg = "MyCustomAlg";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the custom algorithm after it has been set",
                     customAlg, bean.getAlgorithm());
    }
}
