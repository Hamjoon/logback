package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import java.security.KeyStore;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_STest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // Arrange: create the bean and configure a simple in‑memory KeyStore
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        // create an empty keystore
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);
        String password = "changeit";

        // wrap the keystore in the factory‑bean expected by SSLContextFactoryBean
        SSLContextFactoryBean.KeyStoreFactoryBean ksFactoryBean = new SSLContextFactoryBean.KeyStoreFactoryBean();
        ksFactoryBean.setKeyStore(ks);
        ksFactoryBean.setPassword(password);

        // inject the keystore factory‑bean into the SSLContextFactoryBean
        sslBean.setKeyStore(ksFactoryBean);
        sslBean.setKeyStorePassword(password);   // propagate the password to the outer bean

        // Act: obtain the nested KeyManagerFactoryFactoryBean
        SSLContextFactoryBean.KeyManagerFactoryFactoryBean kmfBean = sslBean.getKeyManagerFactory();

        // Assert: the nested bean is created and correctly reflects the outer bean's configuration
        assertNotNull("KeyManagerFactoryFactoryBean should not be null", kmfBean);
        assertSame("KeyStoreFactoryBean should be the same instance as set on the outer bean",
                ksFactoryBean, kmfBean.getKeyStore());
        assertEquals("KeyStore password should be propagated to the nested bean",
                password, kmfBean.getKeyStorePassword());
    }
}
