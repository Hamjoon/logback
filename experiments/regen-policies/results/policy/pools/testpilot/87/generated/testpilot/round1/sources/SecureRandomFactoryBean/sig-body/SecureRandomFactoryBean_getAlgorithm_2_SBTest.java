package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SecureRandomFactoryBean#getAlgorithm()}.
 */
public class SecureRandomFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Case 1: algorithm not set – should return the default defined in SSL
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertEquals("When no algorithm is configured the default should be returned",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());

        // Case 2: algorithm explicitly set – should return the configured value
        String customAlg = "SHA1PRNG";
        bean.setAlgorithm(customAlg);
        assertEquals("When an algorithm is configured the same value should be returned",
                customAlg, bean.getAlgorithm());
    }
}
