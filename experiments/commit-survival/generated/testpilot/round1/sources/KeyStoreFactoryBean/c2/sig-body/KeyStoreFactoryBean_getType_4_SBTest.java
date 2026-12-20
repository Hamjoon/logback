package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBTest {

    @Test
    public void testGetType() {
        // Create the bean with default configuration (type == null)
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When no type is set, getType() should return the default keystore type
        assertEquals("Expected default keystore type when type is null",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Set a custom type and verify that getType() returns the custom value
        String customType = "JKS";
        bean.setType(customType);
        assertEquals("Expected custom keystore type after setting it",
                customType, bean.getType());
    }
}
