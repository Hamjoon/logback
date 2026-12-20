package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "MyCustomProvider";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – use reflection to verify the private field was set correctly
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        assertEquals("The provider field should be set to the value passed to setProvider",
                     expectedProvider, actualProvider);
    }
}
