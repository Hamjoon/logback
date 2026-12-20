package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

// ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean
// public void setAlgorithm(String algorithm)
public class KeyManagerFactoryFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act: set a custom algorithm name
        String expectedAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: verify that the private 'algorithm' field now holds the expected value
        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        String actualAlgorithm = (String) algorithmField.get(bean);
        assertEquals("The algorithm field should be set to the provided value",
                     expectedAlgorithm, actualAlgorithm);
    }
}
