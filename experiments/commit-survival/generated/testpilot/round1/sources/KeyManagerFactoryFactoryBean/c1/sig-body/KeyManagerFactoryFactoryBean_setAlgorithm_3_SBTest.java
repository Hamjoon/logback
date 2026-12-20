package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyManagerFactoryFactoryBean_setAlgorithm_3_SBTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedAlgorithm = "SunX509";

        // Act – set a non‑null algorithm
        bean.setAlgorithm(expectedAlgorithm);

        // Use reflection to read the private 'algorithm' field
        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actualValue = algorithmField.get(bean);

        // Assert – the field should contain the value we set
        assertEquals("Algorithm should be set to the provided value", expectedAlgorithm, actualValue);

        // Act – set a null algorithm
        bean.setAlgorithm(null);
        Object nullValue = algorithmField.get(bean);

        // Assert – the field should now be null
        assertNull("Algorithm should be null after setting null", nullValue);
    }
}
