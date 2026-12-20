package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the factory bean and specify a known algorithm
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";
        bean.setAlgorithm(expectedAlgorithm);

        // Act: initialise the bean (it implements InitializingBean) and obtain the SecureRandom instance
        bean.afterPropertiesSet();               // triggers creation of the SecureRandom
        SecureRandom secureRandom = bean.getObject();

        // Assert: the SecureRandom instance is not null and uses the algorithm we set
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("Algorithm should match the value supplied via setAlgorithm",
                     expectedAlgorithm, secureRandom.getAlgorithm());
    }
}
