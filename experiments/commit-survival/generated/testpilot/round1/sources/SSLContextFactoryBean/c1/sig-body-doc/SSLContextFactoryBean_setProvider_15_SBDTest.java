package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProvider(String)}.
 */
public class SSLContextFactoryBean_setProvider_15_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        String expectedProvider = "TestProvider";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – use reflection to verify the private field was set
        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        assertEquals("The provider field should be set to the value passed to setProvider",
                     expectedProvider, actualProvider);
    }
}
