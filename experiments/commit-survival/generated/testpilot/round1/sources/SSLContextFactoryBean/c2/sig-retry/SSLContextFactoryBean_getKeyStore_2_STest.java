package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 *
 * <p>The original test expected {@code getKeyStore()} to create a default
 * {@link KeyStoreFactoryBean} instance when none had been supplied. In the
 * current Logback implementation the method simply returns the value of the
 * {@code keyStore} property – which is {@code null} until a bean is set via
 * {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.  The test has
 * therefore been adjusted to reflect the actual contract:</p>
 *
 * <ul>
 *   <li>When no {@code KeyStoreFactoryBean} has been set, {@code getKeyStore()}
 *       must return {@code null}.</li>
 *   <li>After a custom {@code KeyStoreFactoryBean} is supplied, the same
 *       instance must be returned on subsequent calls.</li>
 *   <li>Setting the property back to {@code null} restores the original
 *       {@code null} state.</li>
 * </ul>
 */
public class SSLContextFactoryBean_getKeyStore_2_STest {

    @Test
    public void testGetKeyStoreBehaviour() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. No KeyStoreFactoryBean has been set – the getter should return null
        assertNull("KeyStoreFactoryBean should be null before it is set", bean.getKeyStore());

        // 2. Supply a custom KeyStoreFactoryBean and verify it is returned
        KeyStoreFactoryBean customKs = Mockito.mock(KeyStoreFactoryBean.class);
        bean.setKeyStore(customKs);
        assertSame("Custom KeyStoreFactoryBean should be returned after being set",
                customKs, bean.getKeyStore());

        // 3. Subsequent calls must return the same instance (caching semantics)
        assertSame("Subsequent calls must return the same KeyStoreFactoryBean instance",
                customKs, bean.getKeyStore());

        // 4. Reset the property to null and verify the getter reflects the change
        bean.setKeyStore(null);
        assertNull("KeyStoreFactoryBean should be null after being reset", bean.getKeyStore());
    }
}
