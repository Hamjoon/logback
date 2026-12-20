package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class KeyManagerFactoryFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Verify the initial state (algorithm field should be null)
        Field algorithmField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        assertNull("Algorithm should be null before being set", algorithmField.get(bean));

        // Act: set a custom algorithm name
        String expectedAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the internal field now holds the supplied value
        Object actual = algorithmField.get(bean);
        assertEquals("Algorithm field should contain the value passed to setAlgorithm",
                     expectedAlgorithm, actual);
    }
}
