package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyManagerFactory(KeyManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyManagerFactory_9_SDTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock Context
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        Context mockContext = Mockito.mock(Context.class);

        // The SSLContextFactoryBean does not expose a public setContext method,
        // so we set the private 'context' field via reflection.
        Field contextField = SSLContextFactoryBean.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(sslContextFactoryBean, mockContext);

        // Arrange: create a mock KeyManagerFactoryFactoryBean
        KeyManagerFactoryFactoryBean mockKmfBean = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: invoke the method under test
        sslContextFactoryBean.setKeyManagerFactory(mockKmfBean);

        // Assert 1: the passed bean should have received the same Context.
        // Since KeyManagerFactoryFactoryBean also does not expose a public setContext,
        // we verify the private 'context' field via reflection.
        Field kmfContextField = KeyManagerFactoryFactoryBean.class.getDeclaredField("context");
        kmfContextField.setAccessible(true);
        Object kmfContextValue = kmfContextField.get(mockKmfBean);
        assertSame("The KeyManagerFactoryFactoryBean should have the same Context as the SSLContextFactoryBean",
                mockContext, kmfContextValue);

        // Assert 2: the private field 'keyManagerFactory' must now reference the mock bean
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object fieldValue = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should be set to the supplied bean",
                mockKmfBean, fieldValue);
    }
}
