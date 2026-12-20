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
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandomFactoryBean = Mockito.mock(SecureRandomFactoryBean.class);

        // Act: set the SecureRandomFactoryBean on the SSLContextFactoryBean
        sslContextFactoryBean.setSecureRandom(mockSecureRandomFactoryBean);

        // Assert: the private field 'secureRandom' should now reference the mock instance
        Field secureRandomField = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        secureRandomField.setAccessible(true);
        Object fieldValue = secureRandomField.get(sslContextFactoryBean);
        assertSame("The secureRandom field should be set to the provided mock instance",
                mockSecureRandomFactoryBean, fieldValue);
    }
}
