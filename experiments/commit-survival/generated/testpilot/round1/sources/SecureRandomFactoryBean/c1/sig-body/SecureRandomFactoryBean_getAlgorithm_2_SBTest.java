package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create bean with default state (algorithm == null)
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Expect the default algorithm defined in SSL to be returned
        String defaultAlg = ch.qos.logback.core.net.ssl.SSL.DEFAULT_SECURE_RANDOM_ALGORITHM;
        assertEquals("When algorithm is not set, the default should be returned",
                     defaultAlg, bean.getAlgorithm());

        // Set a custom algorithm and verify that the getter returns it
        String customAlg = "MyCustomSecureRandomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("When algorithm is set, the same value should be returned",
                     customAlg, bean.getAlgorithm());
    }
}
