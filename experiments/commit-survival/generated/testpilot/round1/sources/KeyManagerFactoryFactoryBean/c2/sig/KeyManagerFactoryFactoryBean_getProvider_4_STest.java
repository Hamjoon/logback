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
        // Arrange: create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Assert default state (no provider set)
        assertThat("Provider should be null before being set", bean.getProvider(), Matchers.nullValue());

        // Act: set a provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Assert: getProvider returns the value that was set
        assertThat("Provider should return the value that was set", bean.getProvider(),
                Matchers.is(expectedProvider));
    }
}
