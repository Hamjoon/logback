package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_SBTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the factory bean and define the algorithm to use.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";

        // Act: set the algorithm and initialise the bean.
        bean.setAlgorithm(expectedAlgorithm);
        bean.afterPropertiesSet();               // triggers SecureRandom creation
        SecureRandom secureRandom = bean.getObject();

        // Assert: the SecureRandom instance is not null and uses the algorithm we set.
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("SecureRandom should be created with the algorithm set via setAlgorithm",
                     expectedAlgorithm, secureRandom.getAlgorithm());
    }
}
