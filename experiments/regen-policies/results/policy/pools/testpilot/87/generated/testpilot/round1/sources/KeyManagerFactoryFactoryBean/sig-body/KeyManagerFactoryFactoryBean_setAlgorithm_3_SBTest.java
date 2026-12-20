package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class KeyManagerFactoryFactoryBean_setAlgorithm_3_SBTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedAlgorithm = "MyCustomAlgorithm";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Assert – use reflection to read the private 'algorithm' field
        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actual = algorithmField.get(bean);

        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                     expectedAlgorithm, actual);
    }
}
