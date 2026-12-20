package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBTest {

    @Test
    public void testGetType() {
        // Create a bean with no explicit type set.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When type is null, getType() should return the default keystore type.
        String expectedDefault = SSL.DEFAULT_KEYSTORE_TYPE;
        assertEquals("Expected default keystore type when none is configured",
                     expectedDefault, bean.getType());

        // Set a custom keystore type and verify that getType() returns it.
        String customType = "JKS";
        bean.setType(customType);
        assertEquals("Expected the custom keystore type after it is set",
                     customType, bean.getType());
    }
}
