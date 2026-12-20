package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBDTest {

    @Test
    public void testGetType() {
        // Arrange: create a fresh bean with no type configured
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act & Assert: when no type is set, the default SSL keystore type is returned
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Arrange: configure a custom keystore type
        String customType = "PKCS12";
        bean.setType(customType);

        // Act & Assert: the bean now returns the configured type
        assertEquals(customType, bean.getType());
    }
}
