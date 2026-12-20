package ch.qos.logback.core.net.ssl;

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

        // Some versions of SecureRandomFactoryBean expose the created instance via
        // a getSecureRandom() method instead of the generic FactoryBean#getObject().
        // Use whichever method is available.
        SecureRandom sr;
        try {
            // Preferred: the standard FactoryBean method
            sr = (SecureRandom) bean.getClass()
                                    .getMethod("getObject")
                                    .invoke(bean);
        } catch (NoSuchMethodException e) {
            // Fallback for older Logback versions
            sr = bean.getSecureRandom();
        }

        // Assert: the SecureRandom instance is not null and uses the requested algorithm
        assertNotNull("SecureRandom instance should not be null", sr);
        assertEquals("SecureRandom should be created with the algorithm set via setAlgorithm",
                     algorithm, sr.getAlgorithm());
    }
}
