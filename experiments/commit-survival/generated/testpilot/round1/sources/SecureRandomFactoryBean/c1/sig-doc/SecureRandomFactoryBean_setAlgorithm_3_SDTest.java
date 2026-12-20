package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the factory bean and choose a known algorithm.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String algorithm = "SHA1PRNG";

        // Act: set the algorithm and obtain the SecureRandom instance.
        bean.setAlgorithm(algorithm);
        SecureRandom secureRandom = bean.getObject();

        // Assert: the SecureRandom instance should report the same algorithm.
        assertNotNull("SecureRandom instance must not be null", secureRandom);
        assertEquals("Algorithm set via setAlgorithm should be used by SecureRandom",
                algorithm, secureRandom.getAlgorithm());
    }
}
