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
        // Arrange: create the factory bean and choose a known algorithm.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";

        // Act: set the algorithm and obtain the SecureRandom instance.
        bean.setAlgorithm(expectedAlgorithm);
        // SecureRandomFactoryBean exposes the created instance via getSecureRandom()
        SecureRandom secureRandom = bean.getSecureRandom();

        // Assert: the SecureRandom instance is not null and uses the algorithm we set.
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("SecureRandom should be created with the algorithm set via setAlgorithm",
                     expectedAlgorithm, secureRandom.getAlgorithm());
    }
}
