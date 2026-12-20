package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.security.KeyStore;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Fixed test for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 *
 * The original test used non‑existent setter methods {@code setKeyStore(...)} and
 * {@code setPassword(...)}.  The current Logback implementation exposes the
 * underlying fields directly (they are package‑private) and provides no public
 * setters for them.  To keep the test simple and independent of Logback's internal
 * API we set the required fields via reflection.
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SDTest {

    @Test
    public void testCreateKeyManagerFactory()
            throws NoSuchAlgorithmException, NoSuchProviderException, Exception {

        // --------------------------------------------------------------------
        // 1. Prepare a minimal in‑memory KeyStore (empty is fine for this test)
        // --------------------------------------------------------------------
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // initialise the keystore

        // --------------------------------------------------------------------
        // 2. Configure the factory bean
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setAlgorithm("SunX509");               // a standard algorithm present on most JDKs

        // The bean does not expose public setters for the keystore and its password.
        // We therefore set the private fields directly via reflection.
        setPrivateField(bean, "keyStore", ks);
        setPrivateField(bean, "password", "changeit".toCharArray());

        // --------------------------------------------------------------------
        // 3. Invoke the method under test
        // --------------------------------------------------------------------
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // --------------------------------------------------------------------
        // 4. Verify the result
        // --------------------------------------------------------------------
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm should match the one set on the bean",
                "SunX509", kmf.getAlgorithm());
        // The provider may be the default one; just ensure it is non‑null
        assertNotNull("Provider should not be null", kmf.getProvider());
    }

    /**
     * Utility method that sets a (possibly private) field on the given target
     * object using reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the new value for the field
     * @throws Exception if the field cannot be accessed or set
     */
    private static void setPrivateField(Object target, String fieldName, Object value)
            throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
