package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Assert: default provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Act: set a specific provider
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Assert: getProvider should return the value that was set
        assertEquals("Provider should match the value set via setProvider",
                     expectedProvider, bean.getProvider());
    }
}
