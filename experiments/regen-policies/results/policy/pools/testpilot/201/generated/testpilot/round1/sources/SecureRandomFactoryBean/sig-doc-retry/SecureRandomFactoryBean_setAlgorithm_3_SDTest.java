package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import java.lang.reflect.Field;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Verify the private 'algorithm' field is initially null
        Field algField = SecureRandomFactoryBean.class.getDeclaredField("algorithm");
        algField.setAccessible(true);
        assertNull("algorithm should be null before setting", algField.get(bean));

        // Act: set a known algorithm
        String expectedAlgorithm = "SHA1PRNG";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the private field now holds the value we set
        assertEquals("algorithm field should contain the value set via setAlgorithm",
                expectedAlgorithm, algField.get(bean));

        // Initialise the bean – SecureRandomFactoryBean implements LifeCycle,
        // so we start it instead of calling afterPropertiesSet()
        bean.start();

        // Retrieve the created SecureRandom instance
        SecureRandom sr = bean.getObject();

        // Verify that a SecureRandom was created and that it uses the expected algorithm
        assertNotNull("SecureRandom instance should not be null after initialization", sr);
        assertEquals("SecureRandom should be created with the algorithm set via setAlgorithm",
                expectedAlgorithm, sr.getAlgorithm());
    }
}
