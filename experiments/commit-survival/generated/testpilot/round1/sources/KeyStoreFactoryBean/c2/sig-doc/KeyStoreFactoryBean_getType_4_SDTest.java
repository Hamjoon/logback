package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SDTest {

    @Test
    public void testGetType() {
        // Scenario 1: no explicit type configured – should return the default type
        KeyStoreFactoryBean beanWithDefault = new KeyStoreFactoryBean();
        String defaultType = beanWithDefault.getType();
        assertNotNull("Default type should not be null", defaultType);
        assertEquals("When no type is set, getType() must return SSL.DEFAULT_KEYSTORE_TYPE",
                SSL.DEFAULT_KEYSTORE_TYPE, defaultType);

        // Scenario 2: an explicit type is configured – should return that exact value
        KeyStoreFactoryBean beanWithCustom = new KeyStoreFactoryBean();
        String customType = "PKCS12";
        beanWithCustom.setType(customType);
        assertEquals("When a type is set, getType() must return the configured value",
                customType, beanWithCustom.getType());
    }
}
