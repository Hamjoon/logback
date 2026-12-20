package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SecureRandomFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedAlgorithm = "SHA1PRNG";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Use reflection to read the private 'algorithm' field
        Field algorithmField = SecureRandomFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actualAlgorithm = algorithmField.get(bean);

        // Assert
        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                     expectedAlgorithm, actualAlgorithm);
    }
}
