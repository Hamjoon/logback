package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Scenario 1: no algorithm has been set – should return the default
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String defaultAlg = bean.getAlgorithm();
        assertEquals("When no algorithm is specified the default should be returned",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, defaultAlg);

        // Scenario 2: an explicit algorithm is set – should return that value
        final String customAlg = "MyCustomSecureRandomAlg";
        bean.setAlgorithm(customAlg);
        String returnedAlg = bean.getAlgorithm();
        assertEquals("When an algorithm is specified it should be returned unchanged",
                customAlg, returnedAlg);
    }
}
