package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import ch.qos.logback.core.net.ssl.SSL;

public class SecureRandomFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean without specifying an algorithm.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // When no algorithm is set, the default defined in SSL should be returned.
        assertEquals("Default algorithm should be used when none is set",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());

        // Now set a custom algorithm and verify that the getter returns it.
        String customAlgorithm = "NativePRNG";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Custom algorithm should be returned after being set",
                customAlgorithm, bean.getAlgorithm());
    }
}
