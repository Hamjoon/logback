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
        String expectedAlgorithm = "PKIX";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Assert – verify that the internal 'algorithm' field now holds the expected value.
        // The class provides a public getter in recent versions, but we fall back to reflection
        // to keep the test robust against API changes.
        String actualAlgorithm;
        try {
            // Prefer the public getter if it exists.
            actualAlgorithm = (String) bean.getClass()
                                            .getMethod("getAlgorithm")
                                            .invoke(bean);
        } catch (NoSuchMethodException e) {
            // No public getter – access the private field directly.
            Field algorithmField = TrustManagerFactoryFactoryBean.class
                    .getDeclaredField("algorithm");
            algorithmField.setAccessible(true);
            actualAlgorithm = (String) algorithmField.get(bean);
        }

        assertEquals("The algorithm set via setAlgorithm should be stored correctly",
                     expectedAlgorithm, actualAlgorithm);
    }
}
