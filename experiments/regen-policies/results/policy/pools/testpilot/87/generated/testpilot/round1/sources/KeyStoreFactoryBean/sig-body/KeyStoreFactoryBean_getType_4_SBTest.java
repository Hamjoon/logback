package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_SBTest {

    @Test
    public void testGetType() {
        // Scenario 1: type not set (null) -> should return the default keystore type
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertEquals("When type is null, getType() should return SSL.DEFAULT_KEYSTORE_TYPE",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // Scenario 2: type explicitly set -> should return the supplied value
        String customType = "JKS";
        bean.setType(customType);
        assertEquals("When type is set, getType() should return the configured value",
                customType, bean.getType());
    }
}
