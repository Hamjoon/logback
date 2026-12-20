package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;

import java.security.KeyStore;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_STest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // Arrange: create the bean and configure a simple in‑memory KeyStore
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);                     // initialise an empty keystore
        String password = "changeit";

        sslBean.setKeyStore(ks);
        sslBean.setKeyStorePassword(password);

        // Act: obtain the nested KeyManagerFactoryFactoryBean
        SSLContextFactoryBean.KeyManagerFactoryFactoryBean kmfBean = sslBean.getKeyManagerFactory();

        // Assert: the nested bean is created and correctly reflects the outer bean's configuration
        assertNotNull("KeyManagerFactoryFactoryBean should not be null", kmfBean);
        assertSame("KeyStore should be the same instance as set on the outer bean", ks, kmfBean.getKeyStore());
        assertEquals("KeyStore password should be propagated to the nested bean", password, kmfBean.getKeyStorePassword());
    }
}
