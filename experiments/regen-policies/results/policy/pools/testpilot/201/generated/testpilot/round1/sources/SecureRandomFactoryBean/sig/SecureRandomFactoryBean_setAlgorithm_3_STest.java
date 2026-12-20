package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the factory bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Act: set a known algorithm and obtain the SecureRandom instance
        String algorithm = "SHA1PRNG";
        bean.setAlgorithm(algorithm);
        SecureRandom sr = bean.getObject();

        // Assert: the SecureRandom instance is not null and uses the requested algorithm
        assertNotNull("SecureRandom instance should not be null", sr);
        assertEquals("SecureRandom should be created with the algorithm set via setAlgorithm",
                     algorithm, sr.getAlgorithm());
    }
}
