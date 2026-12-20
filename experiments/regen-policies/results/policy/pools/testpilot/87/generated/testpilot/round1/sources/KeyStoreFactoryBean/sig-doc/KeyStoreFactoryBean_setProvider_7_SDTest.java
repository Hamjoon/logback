package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setProvider_7_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act: set a custom provider name
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Assert: the private 'provider' field should contain the value we set
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("The provider field should be set to the value passed to setProvider()", 
                     expectedProvider, actualProvider);
    }
}
