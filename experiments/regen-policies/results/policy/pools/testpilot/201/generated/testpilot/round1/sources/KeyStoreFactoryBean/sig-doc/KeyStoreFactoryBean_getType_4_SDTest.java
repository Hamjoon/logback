package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SDTest {

    @Test
    public void testGetType() {
        // Create a fresh factory bean – no type has been configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // The default type defined in SSL should be returned.
        assertEquals("When no type is set, the default should be returned",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Configure a custom type and verify that the getter reflects the change.
        String customType = "PKCS12";
        bean.setType(customType);
        assertEquals("When a type is explicitly set, the same value should be returned",
                customType, bean.getType());
    }
}
