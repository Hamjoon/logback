package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.SecureRandom;

public class SecureRandomFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Use a well‑known provider that is present on standard JDKs
        String providerName = "SUN";
        bean.setProvider(providerName);

        // Initialise the bean (calls SecureRandom.getInstance with the provider)
        bean.afterPropertiesSet();

        SecureRandom secureRandom = bean.getObject();
        assertNotNull("SecureRandom instance should be created", secureRandom);
        assertNotNull("Provider should be set on the SecureRandom instance", secureRandom.getProvider());
        assertEquals("The provider name should match the one supplied via setProvider",
                providerName, secureRandom.getProvider().getName());
    }
}
