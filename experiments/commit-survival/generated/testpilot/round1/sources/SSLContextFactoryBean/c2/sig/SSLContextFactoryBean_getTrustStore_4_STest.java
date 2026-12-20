package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getTrustStore_4_STest {

    @Test
    public void testGetTrustStore() {
        // Create the factory bean under test
        SSLContextFactoryBean factory = new SSLContextFactoryBean();

        // Before any configuration the trust‑store bean should be null
        assertNull("TrustStore should be null before any configuration", factory.getTrustStore());

        // Configure a (dummy) trust‑store location – the actual file does not need to exist
        // because we are only interested in the bean creation/caching behaviour.
        String dummyLocation = "dummyTrustStore.jks";
        factory.setTrustStore(dummyLocation);

        // After setting the location a KeyStoreFactoryBean must be created
        assertNotNull("TrustStore bean must be created after setting a location", factory.getTrustStore());

        // Subsequent calls must return the same instance (the bean is cached)
        assertSame("Repeated calls to getTrustStore() must return the same instance",
                factory.getTrustStore(), factory.getTrustStore());
    }
}
