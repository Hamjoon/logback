package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setSecureRandom(SecureRandomFactoryBean)}.
 */
public class SSLContextFactoryBean_setSecureRandom_7_STest {

    @Test
    public void testSetSecureRandom() throws Exception {
        // Arrange: create the bean under test and a mock SecureRandomFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);

        // Act: set the mock into the bean
        bean.setSecureRandom(mockSecureRandom);

        // Assert: the private field "secureRandomFactoryBean" must now reference the mock
        Field field = SSLContextFactoryBean.class.getDeclaredField("secureRandomFactoryBean");
        field.setAccessible(true);
        Object actual = field.get(bean);
        assertSame("secureRandomFactoryBean should be the mock instance set via setter", mockSecureRandom, actual);

        // Act again: set null and verify the field is cleared
        bean.setSecureRandom(null);
        Object afterNull = field.get(bean);
        assertNull("secureRandomFactoryBean should be null after setting null", afterNull);
    }
}
