package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedProvider = "SUN";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – use reflection to verify the private 'provider' field was set
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("The provider field should be set to the value passed to setProvider()", 
                     expectedProvider, actual);
    }
}
