package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setTrustManagerFactory_11_SBDTest {

    @Test
    public void testSetTrustManagerFactory() {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockTrustMgrFactory = new TrustManagerFactoryFactoryBean();

        // Act: set the trust manager factory on the SSLContextFactoryBean
        sslContextFactoryBean.setTrustManagerFactory(mockTrustMgrFactory);

        // Assert: the internal field should now reference the same instance we passed in
        // The SSLContextFactoryBean provides a getter for verification.
        assertSame("The trust manager factory should be set correctly",
                mockTrustMgrFactory,
                sslContextFactoryBean.getTrustManagerFactory());
    }
}
