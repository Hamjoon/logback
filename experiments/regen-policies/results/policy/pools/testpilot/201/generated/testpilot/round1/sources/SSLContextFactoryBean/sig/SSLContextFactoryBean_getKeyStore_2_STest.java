package ch.qos.logback.core.net.ssl;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.net.ssl.SSLContextFactoryBean
// public KeyStoreFactoryBean getKeyStore()
public class SSLContextFactoryBean_getKeyStore_2_STest {

    @Test
    public void testGetKeyStore() {
        // Arrange: create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: obtain the KeyStoreFactoryBean for the first time
        KeyStoreFactoryBean first = bean.getKeyStore();

        // Assert: the returned object must not be null
        assertNotNull("The first call to getKeyStore() should return a non‑null instance", first);

        // Act: obtain the KeyStoreFactoryBean a second time
        KeyStoreFactoryBean second = bean.getKeyStore();

        // Assert: subsequent calls must return the same instance (lazy‑initialisation, no recreation)
        assertSame("Repeated calls to getKeyStore() must return the same instance", first, second);
    }
}
