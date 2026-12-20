package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SSLContextFactoryBean_getProvider_14_STest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the provider should be null
        assertThat("Default provider should be null", bean.getProvider(), Matchers.nullValue());

        // Set a custom provider and verify the getter returns it
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());
    }
}
