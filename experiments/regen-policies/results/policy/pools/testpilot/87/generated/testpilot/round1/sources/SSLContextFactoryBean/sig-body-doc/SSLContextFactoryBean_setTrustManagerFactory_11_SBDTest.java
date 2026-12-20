package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_SBDTest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: set the trust‑manager‑factory on the bean
        bean.setTrustManagerFactory(mockFactory);

        // Assert: verify that the internal reference was stored.
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        try {
            Method getter = SSLContextFactoryBean.class.getMethod("getTrustManagerFactory");
            Object returned = getter.invoke(bean);
            assertSame("Getter should return the same instance that was set", mockFactory, returned);
        } catch (NoSuchMethodException ignored) {
            // No public getter – inspect the private field directly.
            Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
            field.setAccessible(true);
            Object fieldValue = field.get(bean);
            assertSame("Private field should hold the same instance that was set", mockFactory, fieldValue);
        }
    }
}
