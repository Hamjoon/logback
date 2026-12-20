package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean without specifying an algorithm.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // When no algorithm is set, the default defined in SSL should be returned.
        String defaultAlgorithm = bean.getAlgorithm();
        assertEquals("Expected default algorithm when none is configured",
                     SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, defaultAlgorithm);

        // Now set a custom algorithm and verify that the getter returns it.
        String customAlgorithm = "CustomSecureRandomAlg";
        bean.setAlgorithm(customAlgorithm);
        String retrievedAlgorithm = bean.getAlgorithm();
        assertEquals("Expected the custom algorithm to be returned after being set",
                     customAlgorithm, retrievedAlgorithm);
    }
}
