package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_SBDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Assert default state (no provider set)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Act: set a provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Assert: getProvider returns the value that was set
        assertEquals("Provider should match the value set via setProvider",
                     expectedProvider, bean.getProvider());
    }
}
