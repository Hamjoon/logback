package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SecureRandomFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no algorithm set – should return the default constant.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String defaultAlg = bean.getAlgorithm();
        assertEquals("When algorithm is null, the default should be returned",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM, defaultAlg);

        // Set a custom algorithm and verify that the getter returns the same value.
        String customAlg = "SHA1PRNG";
        bean.setAlgorithm(customAlg);
        String retrievedAlg = bean.getAlgorithm();
        assertEquals("When algorithm is explicitly set, the same value should be returned",
                customAlg, retrievedAlg);
    }
}
