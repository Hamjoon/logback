package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyStoreFactoryBean_getProvider_6_SDTest {

    @Test
    public void testGetProvider() {
        // Create a fresh bean – no provider should be configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertThat("Provider should be null by default", bean.getProvider(), nullValue());

        // Configure a provider name and verify that the getter returns it.
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertThat("Provider should match the value set via setProvider()", bean.getProvider(), is(expectedProvider));

        // Reset the provider to null and verify the getter reflects the change.
        bean.setProvider(null);
        assertThat("Provider should be null after being reset", bean.getProvider(), nullValue());
    }
}
