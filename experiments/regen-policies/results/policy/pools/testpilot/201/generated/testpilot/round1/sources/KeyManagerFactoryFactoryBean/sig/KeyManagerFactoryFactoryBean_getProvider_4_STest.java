package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getProvider()}.
 */
public class KeyManagerFactoryFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // By default the provider should be null (or empty, depending on implementation)
        // We accept both possibilities to keep the test robust.
        String defaultProvider = bean.getProvider();
        assertTrue("Default provider should be null or empty", defaultProvider == null || defaultProvider.isEmpty());

        // Set a known provider name and verify that getProvider returns it unchanged
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        String actualProvider = bean.getProvider();

        // Use both JUnit and Hamcrest assertions for clarity
        assertEquals("Provider should match the value set via setProvider", expectedProvider, actualProvider);
        assertThat("Provider should match the value set via setProvider", actualProvider, Matchers.equalTo(expectedProvider));
    }
}
