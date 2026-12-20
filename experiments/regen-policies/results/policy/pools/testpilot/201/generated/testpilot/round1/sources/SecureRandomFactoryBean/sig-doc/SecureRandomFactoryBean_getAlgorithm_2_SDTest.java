package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create a bean without setting an algorithm.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // The default algorithm defined in SSL should be returned.
        String defaultAlg = SSL.DEFAULT_SECURE_RANDOM_ALGORITHM;
        assertEquals("When no algorithm is set, the default should be returned",
                defaultAlg, bean.getAlgorithm());

        // Now set a custom algorithm and verify that it is returned.
        String customAlg = "NativePRNG";
        bean.setAlgorithm(customAlg);
        assertEquals("When an algorithm is set, the same value should be returned",
                customAlg, bean.getAlgorithm());
    }
}
