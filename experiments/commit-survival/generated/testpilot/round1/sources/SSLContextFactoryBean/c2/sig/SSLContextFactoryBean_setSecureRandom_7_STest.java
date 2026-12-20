package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setSecureRandom(SecureRandomFactoryBean)}.
 */
public class SSLContextFactoryBean_setSecureRandom_7_STest {

    @Test
    public void testSetSecureRandom() throws Exception {
        // Arrange: create the bean under test and a mock SecureRandomFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);

        // Act: set the mock SecureRandomFactoryBean
        bean.setSecureRandom(mockSecureRandom);

        // Assert: the private field "secureRandom" must now reference the mock instance
        Field secureRandomField = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        secureRandomField.setAccessible(true);
        Object fieldValue = secureRandomField.get(bean);
        assertSame("secureRandom field should be set to the provided bean", mockSecureRandom, fieldValue);

        // Act: reset the property to null
        bean.setSecureRandom(null);

        // Assert: the private field should now be null
        Object fieldValueAfterNull = secureRandomField.get(bean);
        assertNull("secureRandom field should be null after setting null", fieldValueAfterNull);
    }
}
