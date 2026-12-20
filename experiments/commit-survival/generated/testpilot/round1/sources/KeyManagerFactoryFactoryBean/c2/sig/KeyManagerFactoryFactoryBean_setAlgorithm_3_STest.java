package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class KeyManagerFactoryFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act: set a custom algorithm name
        String expectedAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the internal 'algorithm' field must contain the value we set.
        // Use reflection to avoid depending on a public getter (if it does not exist).
        Field algorithmField = bean.getClass().getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actual = algorithmField.get(bean);
        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                     expectedAlgorithm, actual);
    }
}
