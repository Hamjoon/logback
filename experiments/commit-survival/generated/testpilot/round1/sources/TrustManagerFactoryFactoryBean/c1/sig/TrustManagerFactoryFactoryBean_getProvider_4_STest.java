package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TrustManagerFactoryFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // 1. Verify the default state (no provider set)
        assertNull("Provider should be null when not configured", bean.getProvider());

        // 2. Set a provider name and verify that getProvider() returns it
        String expectedProvider = "TestProvider";
        // Assuming a standard JavaBean setter exists; if not, reflection could be used.
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());

        // 3. Additionally, demonstrate Hamcrest usage (optional but allowed)
        assertThat("Provider should be the expected string", bean.getProvider(), Matchers.is(expectedProvider));
    }
}
