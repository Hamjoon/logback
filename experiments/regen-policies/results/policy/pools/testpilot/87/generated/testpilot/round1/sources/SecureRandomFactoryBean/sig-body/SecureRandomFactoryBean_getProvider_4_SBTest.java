package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SecureRandomFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // 2. After setting a non‑empty provider, the getter must return the same value
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter", expectedProvider, bean.getProvider());

        // 3. Setting an empty string should be reflected as such
        bean.setProvider("");
        assertThat("Provider getter should return an empty string when set to empty", bean.getProvider(),
                Matchers.isEmptyString());
    }
}
