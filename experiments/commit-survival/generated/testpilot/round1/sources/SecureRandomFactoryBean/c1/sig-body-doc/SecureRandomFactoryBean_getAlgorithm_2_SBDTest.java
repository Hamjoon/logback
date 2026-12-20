package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean without setting an algorithm
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // When no algorithm is specified, the default from SSL should be returned
        String defaultAlg = bean.getAlgorithm();
        assertEquals("When algorithm is null the default should be returned",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, defaultAlg);

        // Now set a custom algorithm and verify that the getter returns it
        String customAlg = "MyCustomSecureRandomAlgorithm";
        bean.setAlgorithm(customAlg);
        String returnedAlg = bean.getAlgorithm();
        assertEquals("When algorithm is set the same value should be returned",
                customAlg, returnedAlg);
    }
}
