package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 *
 * The implementation of {@code SSLContextFactoryBean#setKeyStore} simply stores the
 * supplied {@link KeyStoreFactoryBean} in a private field named {@code keyStore}.
 * This test verifies that the field is correctly populated using reflection.
 */
public class SSLContextFactoryBean_setKeyStore_3_STest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test and a dummy KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean dummyKeyStore = new KeyStoreFactoryBean();

        // Act: invoke the method under test
        sslContextFactoryBean.setKeyStore(dummyKeyStore);

        // Assert: the private field "keyStore" now references the same instance we passed
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object fieldValue = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should contain the instance passed to setKeyStore",
                dummyKeyStore, fieldValue);
    }
}
