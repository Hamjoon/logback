package ch.qos.logback.core.net.ssl;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_STest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The bean implements ContextAware, but we do not need a real context for this test.
        // If the implementation tries to log, we provide a mock to avoid NPEs.
        bean.setContextAware(Mockito.mock(ContextAware.class));

        // 1. When no TrustManagerFactoryFactoryBean has been set, the getter should lazily
        //    create a default instance.
        TrustManagerFactoryFactoryBean defaultTmf = bean.getTrustManagerFactory();
        assertNotNull("Default TrustManagerFactoryFactoryBean should not be null", defaultTmf);
        assertTrue("Default instance should be of type TrustManagerFactoryFactoryBean",
                defaultTmf instanceof TrustManagerFactoryFactoryBean);

        // 2. Subsequent calls should return the same instance (i.e., the bean caches it).
        TrustManagerFactoryFactoryBean secondCall = bean.getTrustManagerFactory();
        assertSame("Subsequent calls must return the same cached instance",
                defaultTmf, secondCall);

        // 3. When a custom TrustManagerFactoryFactoryBean is supplied via the setter,
        //    the getter must return that exact instance.
        TrustManagerFactoryFactoryBean customTmf = Mockito.mock(TrustManagerFactoryFactoryBean.class);
        bean.setTrustManagerFactory(customTmf);
        TrustManagerFactoryFactoryBean retrieved = bean.getTrustManagerFactory();
        assertSame("Getter should return the custom TrustManagerFactoryFactoryBean set via setter",
                customTmf, retrieved);
    }
}
