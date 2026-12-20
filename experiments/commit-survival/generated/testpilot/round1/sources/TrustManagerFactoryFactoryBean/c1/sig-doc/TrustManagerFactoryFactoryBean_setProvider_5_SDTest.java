package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and configure it
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Use a standard algorithm that is guaranteed to exist on any JDK
        bean.setAlgorithm("PKIX");

        // Use a standard provider that is present on the reference JDK
        bean.setProvider("SunJSSE");

        // Act: initialise the bean (this will create the TrustManagerFactory)
        bean.afterPropertiesSet();
        TrustManagerFactory tmf = bean.getObject();

        // Assert: the TrustManagerFactory should have been created with the requested provider
        assertNotNull("TrustManagerFactory should not be null after initialization", tmf);
        assertEquals("Provider name should match the one set via setProvider",
                "SunJSSE", tmf.getProvider().getName());
    }
}
