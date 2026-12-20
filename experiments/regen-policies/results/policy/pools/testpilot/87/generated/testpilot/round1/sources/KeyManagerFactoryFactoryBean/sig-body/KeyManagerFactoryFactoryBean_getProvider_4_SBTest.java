package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act & Assert: default provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Arrange: set a specific provider
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Act & Assert: getProvider should return the value that was set
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());

        // Additionally verify using Hamcrest matcher
        assertThat("Provider should match expected value (Hamcrest)", bean.getProvider(), Matchers.is(expectedProvider));
    }
}
