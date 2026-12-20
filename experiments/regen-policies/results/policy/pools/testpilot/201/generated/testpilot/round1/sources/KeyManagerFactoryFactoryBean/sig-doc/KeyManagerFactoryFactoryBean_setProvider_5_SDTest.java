package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setProvider(String)}.
 */
public class KeyManagerFactoryFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "MyTestProvider";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – use reflection to verify the private field was set correctly
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("The provider field should contain the value passed to setProvider()", 
                     expectedProvider, actual);
    }
}
