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

        // By default the provider should be null (or empty depending on implementation)
        // We accept both possibilities but prefer null as the typical default.
        assertNull("Provider should be null before any configuration", bean.getProvider());

        // Set a known provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value we set
        assertThat("Provider should match the value set via setProvider", bean.getProvider(),
                Matchers.equalTo(expectedProvider));
    }
}
