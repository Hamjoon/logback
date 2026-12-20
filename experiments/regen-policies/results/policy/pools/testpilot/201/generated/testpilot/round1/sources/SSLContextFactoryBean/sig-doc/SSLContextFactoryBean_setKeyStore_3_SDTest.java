package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_SDTest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test and a dummy KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean dummyKeyStore = new KeyStoreFactoryBean();

        // Act: invoke the method under test
        sslContextFactoryBean.setKeyStore(dummyKeyStore);

        // Assert: the private field 'keyStore' must now reference the same instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object fieldValue = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should be set to the supplied instance",
                dummyKeyStore, fieldValue);
    }
}
