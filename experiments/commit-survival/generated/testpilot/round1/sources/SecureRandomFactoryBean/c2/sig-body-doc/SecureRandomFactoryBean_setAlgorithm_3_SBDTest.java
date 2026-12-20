package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Assert – verify that the private field "algorithm" was set correctly
        Field algorithmField = SecureRandomFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actualValue = algorithmField.get(bean);

        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                expectedAlgorithm, actualValue);
    }
}
