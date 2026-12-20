package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProvider_15_STest {

    @Test
    public void testSetProvider() {
        // Arrange: create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: set a provider name
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Assert: the provider field should be updated accordingly
        assertEquals("Provider should be set to the value passed to setProvider",
                     expectedProvider, bean.getProvider());
    }
}
