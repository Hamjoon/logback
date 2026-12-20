package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyStore;

public class KeyStoreFactoryBean_getType_4_STest {

    @Test
    public void testGetType() {
        // Create bean with no explicit type set
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // The default should be the JVM's default keystore type (usually "JKS")
        String defaultType = KeyStore.getDefaultType();
        assertEquals("Default type should match KeyStore.getDefaultType()", defaultType, bean.getType());

        // Set a custom type and verify that the getter returns it
        String customType = "PKCS12";
        bean.setType(customType);
        assertEquals("Custom type should be returned after setting", customType, bean.getType());
    }
}
