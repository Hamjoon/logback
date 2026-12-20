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
        // Arrange: create the factory bean and define a known algorithm
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";

        // Act: set the algorithm and obtain the SecureRandom instance
        bean.setAlgorithm(expectedAlgorithm);
        // Initialise the bean if it implements InitializingBean (no‑op if not)
        if (bean instanceof org.springframework.beans.factory.InitializingBean) {
            ((org.springframework.beans.factory.InitializingBean) bean).afterPropertiesSet();
        }
        SecureRandom secureRandom = bean.getObject();

        // Assert: the SecureRandom instance is not null and uses the requested algorithm
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("SecureRandom should be created with the algorithm set via setAlgorithm",
                     expectedAlgorithm, secureRandom.getAlgorithm());
    }
}
