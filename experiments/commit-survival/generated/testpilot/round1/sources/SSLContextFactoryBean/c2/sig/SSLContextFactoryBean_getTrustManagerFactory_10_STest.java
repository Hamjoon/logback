package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.TrustManagerFactory;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getTrustManagerFactory_10_STest {

    @Test
    public void testGetTrustManagerFactory() throws Exception {
        // Arrange: create the bean and inject a mock ContextAware (required for internal logging)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        bean.setContextAware(mockContextAware);

        // Act: obtain the TrustManagerFactoryFactoryBean
        Object tmFactoryBeanObj = bean.getTrustManagerFactory();

        // Assert: the returned object must be non‑null and of the expected inner type
        assertNotNull("getTrustManagerFactory() should not return null", tmFactoryBeanObj);
        assertTrue("Returned object should be an instance of SSLContextFactoryBean.TrustManagerFactoryFactoryBean",
                tmFactoryBeanObj instanceof SSLContextFactoryBean.TrustManagerFactoryFactoryBean);

        // Cast to the inner class type
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean tmFactoryBean =
                (SSLContextFactoryBean.TrustManagerFactoryFactoryBean) tmFactoryBeanObj;

        // The inner factory bean should produce a non‑null TrustManagerFactory
        Object tmFactoryObj = tmFactoryBean.getObject();
        assertNotNull("TrustManagerFactoryFactoryBean#getObject() should not return null", tmFactoryObj);
        assertTrue("Object returned by getObject() should be a TrustManagerFactory",
                tmFactoryObj instanceof TrustManagerFactory);

        // Verify that the algorithm of the produced TrustManagerFactory matches the default algorithm
        TrustManagerFactory tmFactory = (TrustManagerFactory) tmFactoryObj;
        assertEquals("TrustManagerFactory algorithm should be the default algorithm",
                TrustManagerFactory.getDefaultAlgorithm(),
                tmFactory.getAlgorithm());
    }
}
