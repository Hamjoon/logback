package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import java.lang.reflect.Field;
import java.security.KeyStore;

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare an empty KeyStore (required for bean initialisation)
        // -----------------------------------------------------------------
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // initialise an empty keystore

        // -----------------------------------------------------------------
        // 2. Create the factory bean and inject the required properties
        //    via reflection – the public API of the current Logback version
        //    does not expose setters for these fields.
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // set algorithm = "PKIX"
        Field algorithmField = bean.getClass().getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        algorithmField.set(bean, "PKIX");

        // set the keystore
        Field keyStoreField = bean.getClass().getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        keyStoreField.set(bean, ks);

        // set the keystore password (empty password)
        Field passwordField = bean.getClass().getDeclaredField("keyStorePassword");
        passwordField.setAccessible(true);
        passwordField.set(bean, new char[0]);

        // -----------------------------------------------------------------
        // 3. Obtain the KeyManagerFactory instance. The bean lazily creates
        //    the object when getObject() is called, so no explicit
        //    afterPropertiesSet() call is required.
        // -----------------------------------------------------------------
        KeyManagerFactory kmf = bean.getObject();

        // -----------------------------------------------------------------
        // 4. Assertions
        // -----------------------------------------------------------------
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm should be the one set via setAlgorithm()",
                "PKIX", kmf.getAlgorithm());
    }
}
