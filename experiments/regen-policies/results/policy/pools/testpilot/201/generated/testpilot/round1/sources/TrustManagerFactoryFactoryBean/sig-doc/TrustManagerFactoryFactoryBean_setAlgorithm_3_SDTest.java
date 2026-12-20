package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedAlgorithm = "MyTestAlgorithm";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Assert
        // Prefer a public getter if it exists
        try {
            // If a getAlgorithm() method is present, use it
            String actual = (String) bean.getClass()
                                         .getMethod("getAlgorithm")
                                         .invoke(bean);
            assertEquals("Algorithm should be set via getter", expectedAlgorithm, actual);
        } catch (NoSuchMethodException e) {
            // Fallback to reflection on the private field named "algorithm"
            Field algorithmField = bean.getClass().getDeclaredField("algorithm");
            algorithmField.setAccessible(true);
            Object actual = algorithmField.get(bean);
            assertEquals("Algorithm should be set via private field", expectedAlgorithm, actual);
        }
    }
}
