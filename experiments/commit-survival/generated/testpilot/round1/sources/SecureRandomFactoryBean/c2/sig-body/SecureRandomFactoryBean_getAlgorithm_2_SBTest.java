package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // When no algorithm is set, the default should be returned
        String defaultAlg = ch.qos.logback.core.net.ssl.SSL.DEFAULT_SECURE_RANDOM_ALGORITHM;
        assertEquals("Expected default algorithm when none is configured", defaultAlg, bean.getAlgorithm());

        // When an algorithm is explicitly set, that value should be returned
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the custom algorithm to be returned after being set", customAlg, bean.getAlgorithm());
    }
}
