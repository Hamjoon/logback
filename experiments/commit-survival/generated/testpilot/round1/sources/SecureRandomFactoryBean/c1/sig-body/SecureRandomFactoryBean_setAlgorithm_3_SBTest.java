package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_setAlgorithm_3_SBTest {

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
        Object actualValue = algorithmField.get(bean);

        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                     expectedAlgorithm, actualValue);
    }
}
