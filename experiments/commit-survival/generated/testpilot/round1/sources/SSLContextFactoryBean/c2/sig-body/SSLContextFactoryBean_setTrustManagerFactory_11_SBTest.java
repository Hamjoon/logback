package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

/**
 * Test for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_SBTest {

    @Test
    public void testSetTrustManagerFactory() {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: invoke the setter
        bean.setTrustManagerFactory(mockFactory);

        // Assert: the private field 'trustManagerFactory' must now reference the mock instance
        try {
            Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
            field.setAccessible(true);
            Object actual = field.get(bean);
            assertSame("The trustManagerFactory field should be set to the provided mock instance",
                    mockFactory, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'trustManagerFactory' field via reflection: " + e.getMessage());
        }
    }
}
