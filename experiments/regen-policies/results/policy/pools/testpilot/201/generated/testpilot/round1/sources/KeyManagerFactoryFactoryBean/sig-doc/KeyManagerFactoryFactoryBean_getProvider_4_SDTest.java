package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyManagerFactoryFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Assert: default provider should be null (or empty depending on implementation)
        assertNull("Provider should be null before being set", bean.getProvider());

        // Act: set a known provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Assert: getProvider returns the value that was set
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());

        // Additionally verify using Hamcrest matcher
        assertThat("Provider should match expected value", bean.getProvider(), Matchers.is(expectedProvider));
    }
}
