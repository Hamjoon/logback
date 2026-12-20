package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_STest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Create a mock Context and inject it via reflection (setContext is not public)
        Context mockContext = Mockito.mock(Context.class);
        Field contextField = SSLContextFactoryBean.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(bean, mockContext);

        // Create a mock TrustManagerFactoryFactoryBean
        TrustManagerFactoryFactoryBean mockTrustFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: set the trust manager factory
        bean.setTrustManagerFactory(mockTrustFactory);

        // Assert: the internal field must reference the mock instance
        Field f = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        f.setAccessible(true);
        Object fieldValue = f.get(bean);
        assertSame("trustManagerFactory field should be set to the supplied bean", mockTrustFactory, fieldValue);

        // Assert: the mock trust factory should have received the bean's context
        verify(mockTrustFactory, times(1)).setContext(mockContext);
        verifyNoMoreInteractions(mockTrustFactory);

        // Act: clear the trust manager factory by passing null
        bean.setTrustManagerFactory(null);

        // Assert: the internal field is now null
        Object clearedValue = f.get(bean);
        assertNull("trustManagerFactory field should be cleared when null is supplied", clearedValue);
        // No additional interaction with the mock after the null call
        verifyNoMoreInteractions(mockTrustFactory);
    }
}
