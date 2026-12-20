package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SDTest {

    @Test
    public void testGetType() {
        // Create a fresh bean – no type configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When no type is set, the default defined in SSL should be returned.
        assertEquals("Default type should be SSL.DEFAULT_KEYSTORE_TYPE",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Configure an explicit type and verify that the getter returns it.
        String explicitType = "PKCS12";
        bean.setType(explicitType);
        assertEquals("Explicitly set type should be returned", explicitType, bean.getType());
    }
}
