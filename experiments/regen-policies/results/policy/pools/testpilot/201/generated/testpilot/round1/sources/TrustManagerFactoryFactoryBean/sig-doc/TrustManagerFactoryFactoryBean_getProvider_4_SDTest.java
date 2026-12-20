package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act & Assert: default provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Arrange: set a known provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Act & Assert: getter should return the value that was set
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());
    }
}
