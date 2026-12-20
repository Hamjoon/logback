package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Assert default state (no provider set)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Act: set a provider value
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Assert: getter returns the value that was set
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());
    }
}
