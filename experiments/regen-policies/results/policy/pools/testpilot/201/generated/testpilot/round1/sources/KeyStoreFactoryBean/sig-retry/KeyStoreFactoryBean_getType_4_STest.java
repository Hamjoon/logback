package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_STest {

    @Test
    public void testGetType() {
        // Create a fresh bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default, the bean uses the JKS keystore type
        String defaultType = "JKS";
        assertEquals("The default type should be JKS before any configuration",
                defaultType, bean.getType());

        // Configure a specific keystore type
        String expectedType = "PKCS12";
        bean.setType(expectedType);

        // The getter must now return the value that was set
        assertEquals("The getter should return the type that was configured",
                expectedType, bean.getType());
    }
}
