package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class KeyManagerFactoryFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Use reflection to reach the private 'algorithm' field (no public getter is guaranteed)
        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);

        // Assert: initial state should be null
        assertNull("Algorithm should be null before any call to setAlgorithm()", algorithmField.get(bean));

        // Act: set a non‑null algorithm
        String expected = "MyAlgorithm";
        bean.setAlgorithm(expected);

        // Assert: the field now holds the supplied value
        assertEquals("Algorithm should be set to the provided value", expected, algorithmField.get(bean));

        // Act: set the algorithm to null
        bean.setAlgorithm(null);

        // Assert: the field is cleared (null)
        assertNull("Algorithm should be null after setting null", algorithmField.get(bean));
    }
}
