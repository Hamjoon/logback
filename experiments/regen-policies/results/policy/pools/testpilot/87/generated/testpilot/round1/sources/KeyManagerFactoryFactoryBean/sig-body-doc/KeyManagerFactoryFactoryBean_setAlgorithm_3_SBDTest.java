package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class KeyManagerFactoryFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act – set a non‑null algorithm name
        String expectedAlgorithm = "MyAlgorithm";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert – the private field 'algorithm' should contain the value we set
        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        assertEquals("Algorithm should be set to the provided value", expectedAlgorithm,
                algorithmField.get(bean));

        // Act – set a null algorithm name
        bean.setAlgorithm(null);

        // Assert – the field should now be null
        assertNull("Algorithm should be null after setting null", algorithmField.get(bean));
    }
}
