package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link SSLContextFactoryBean#setProvider(String)}.
 */
public class SSLContextFactoryBean_setProvider_15_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        String expectedProvider = "MyCustomProvider";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – use reflection to read the private field 'provider'
        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String actualProvider = (String) providerField.get(bean);

        assertEquals("The provider should be set to the value passed to setProvider()", 
                     expectedProvider, actualProvider);
    }
}
