package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyStore;

/**
 * Test for {@link KeyStoreFactoryBean#getType()}.
 *
 * The {@link KeyStoreFactoryBean} defaults to the classic "JKS" keystore type,
 * regardless of the JVM's default keystore type (which may be "PKCS12" on newer
 * Java versions). This test verifies that default and custom type handling
 * works as expected.
 */
public class KeyStoreFactoryBean_getType_4_STest {

    @Test
    public void testGetType() {
        // Create bean with no explicit type set
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // The bean's default type is defined by Logback as "JKS"
        String expectedDefault = "JKS";
        assertEquals("Default type should be JKS as defined by KeyStoreFactoryBean",
                     expectedDefault, bean.getType());

        // Set a custom type and verify that the getter returns it
        String customType = "PKCS12";
        bean.setType(customType);
        assertEquals("Custom type should be returned after setting", customType, bean.getType());
    }
}
