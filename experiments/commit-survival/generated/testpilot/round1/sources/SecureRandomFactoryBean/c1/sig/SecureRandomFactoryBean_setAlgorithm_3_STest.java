package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Assert – use reflection to verify the private field was set correctly
        Field algorithmField = SecureRandomFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actual = algorithmField.get(bean);
        assertEquals("The algorithm field should contain the value passed to setAlgorithm",
                     expectedAlgorithm, actual);
    }
}
