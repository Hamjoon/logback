package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;
import java.lang.reflect.Method;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the factory bean and define a known algorithm
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";

        // Act: set the algorithm
        bean.setAlgorithm(expectedAlgorithm);

        // Initialise the bean if it provides an afterPropertiesSet() method
        try {
            Method afterProps = bean.getClass().getMethod("afterPropertiesSet");
            afterProps.invoke(bean);
        } catch (NoSuchMethodException ignore) {
            // No explicit initialization method – nothing to do
        }

        // Obtain the SecureRandom instance (try the typical Spring‑style method first,
        // fall back to a Logback‑specific accessor if necessary)
        SecureRandom secureRandom;
        try {
            Method getObject = bean.getClass().getMethod("getObject");
            secureRandom = (SecureRandom) getObject.invoke(bean);
        } catch (NoSuchMethodException e) {
            // Logback's SecureRandomFactoryBean also provides a getSecureRandom() method
            Method getSecureRandom = bean.getClass().getMethod("getSecureRandom");
            secureRandom = (SecureRandom) getSecureRandom.invoke(bean);
        }

        // Assert: the SecureRandom instance is not null and uses the requested algorithm
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals(
                "SecureRandom should be created with the algorithm set via setAlgorithm",
                expectedAlgorithm,
                secureRandom.getAlgorithm()
        );
    }
}
