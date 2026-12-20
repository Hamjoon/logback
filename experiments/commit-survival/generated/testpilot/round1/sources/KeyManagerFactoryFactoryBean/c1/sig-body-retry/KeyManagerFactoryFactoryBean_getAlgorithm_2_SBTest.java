package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.KeyManagerFactory;   // corrected import

public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean without setting an algorithm – the internal field should be null.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // When algorithm is not set, the method should return the JDK default algorithm.
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is configured", defaultAlg, bean.getAlgorithm());

        // Now set a custom algorithm and verify that the getter returns the same value.
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the custom algorithm to be returned", customAlg, bean.getAlgorithm());
    }
}
