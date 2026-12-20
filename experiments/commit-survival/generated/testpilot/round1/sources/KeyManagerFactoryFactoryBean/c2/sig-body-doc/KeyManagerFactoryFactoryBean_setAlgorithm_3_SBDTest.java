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
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act: set a specific algorithm name
        String expectedAlgorithm = "SunX509";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the private field 'algorithm' must contain the value we set
        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actual = algorithmField.get(bean);
        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                     expectedAlgorithm, actual);
    }
}
