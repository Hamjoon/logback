package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a provider value
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value that was set
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());

        // Also verify using Hamcrest matcher for completeness
        assertThat("Provider should be the expected string", bean.getProvider(), Matchers.is(expectedProvider));
    }
}
