package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBDTest {

    @Test
    public void testGetType() {
        // Create a fresh bean – no type configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When no type is set, the default SSL key‑store type must be returned.
        String defaultType = bean.getType();
        assertEquals("Expected default key store type when none is configured",
                     SSL.DEFAULT_KEYSTORE_TYPE, defaultType);

        // Configure a custom type and verify that the getter returns it.
        String customType = "PKCS12";
        bean.setType(customType);
        String retrieved = bean.getType();
        assertEquals("Expected the custom key store type to be returned after setting it",
                     customType, retrieved);
    }
}
