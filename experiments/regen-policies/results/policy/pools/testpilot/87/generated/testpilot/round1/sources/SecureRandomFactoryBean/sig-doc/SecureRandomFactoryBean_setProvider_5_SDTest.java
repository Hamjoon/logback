package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 */
public class SecureRandomFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Choose a provider that is guaranteed to exist on any standard JDK.
        // The first provider returned by Security.getProviders() is always present.
        Provider firstProvider = Security.getProviders()[0];
        String providerName = firstProvider.getName();

        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // set the provider name
        bean.setProvider(providerName);

        // trigger creation of the SecureRandom instance
        bean.afterPropertiesSet();

        // obtain the generated SecureRandom
        SecureRandom secureRandom = bean.getObject();

        // basic sanity checks
        assertNotNull("SecureRandom instance should not be null after initialization", secureRandom);
        assertNotNull("Provider of the SecureRandom instance should not be null", secureRandom.getProvider());

        // verify that the provider used matches the one we set
        assertEquals("SecureRandom should be created with the provider set via setProvider",
                     providerName, secureRandom.getProvider().getName());
    }
}
