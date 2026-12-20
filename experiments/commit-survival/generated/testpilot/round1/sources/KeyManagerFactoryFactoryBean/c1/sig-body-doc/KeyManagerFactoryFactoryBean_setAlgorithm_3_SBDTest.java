package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class KeyManagerFactoryFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act & Assert 1: set a non‑null algorithm and verify the internal state
        String algo = "MyCustomAlgorithm";
        bean.setAlgorithm(algo);

        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object storedValue = algorithmField.get(bean);
        assertEquals("The algorithm field should contain the value passed to setAlgorithm()", algo, storedValue);

        // Act & Assert 2: set null and verify that the field is cleared
        bean.setAlgorithm(null);
        storedValue = algorithmField.get(bean);
        assertNull("The algorithm field should be null after setting null", storedValue);
    }
}
