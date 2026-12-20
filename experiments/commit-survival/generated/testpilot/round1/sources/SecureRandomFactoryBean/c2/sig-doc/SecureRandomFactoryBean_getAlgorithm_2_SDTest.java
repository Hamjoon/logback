package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // When no algorithm is set, the default algorithm defined in SSL should be returned
        assertEquals("Default algorithm should be used when none is set",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, bean.getAlgorithm());

        // Set a custom algorithm and verify that the getter returns the same value
        String customAlgorithm = "SHA1PRNG";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Custom algorithm should be returned after being set",
                customAlgorithm, bean.getAlgorithm());
    }
}
