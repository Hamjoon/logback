package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getType_4_STest {

    @Test
    public void testGetType() {
        // Arrange: create the bean and define a custom keystore type
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedType = "PKCS12";

        // Act: set the type and retrieve it
        bean.setType(expectedType);
        String actualType = bean.getType();

        // Assert: the retrieved type matches the one that was set
        assertEquals("The getType() method should return the type that was set via setType()", 
                     expectedType, actualType);
    }
}
