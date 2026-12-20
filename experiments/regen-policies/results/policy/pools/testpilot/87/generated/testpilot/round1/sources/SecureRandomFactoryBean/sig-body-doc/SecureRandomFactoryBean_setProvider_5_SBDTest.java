package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;
import java.security.SecureRandom;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean and set a known JCA provider
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");

        // Act & Assert 1: the private field 'provider' must contain the value we set
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String actualProvider = (String) providerField.get(bean);
        assertEquals("SUN", actualProvider);

        // Act & Assert 2: the produced SecureRandom instance must be created with the same provider
        SecureRandom secureRandom = bean.getObject(); // FactoryBean contract
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("SecureRandom should be created with the SUN provider",
                "SUN", secureRandom.getProvider().getName());
    }
}
