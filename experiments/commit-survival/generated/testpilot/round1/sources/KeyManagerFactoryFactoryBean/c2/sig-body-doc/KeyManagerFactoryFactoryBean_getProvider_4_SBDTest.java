package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class KeyManagerFactoryFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // By default no provider should be set (null)
        assertThat(bean.getProvider(), Matchers.nullValue());

        // Set a concrete provider name and verify the getter returns it
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertThat(bean.getProvider(), Matchers.is(expectedProvider));
    }
}
