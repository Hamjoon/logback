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
public class SSLContextFactoryBean_setSecureRandom_7_SDTest {

    @Test
    public void testSetSecureRandom() throws Exception {
        // Arrange: create the bean under test and a mock SecureRandomFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandomFactory = Mockito.mock(SecureRandomFactoryBean.class);

        // Act: set the mock into the SSLContextFactoryBean
        sslContextFactoryBean.setSecureRandom(mockSecureRandomFactory);

        // Assert: the private field 'secureRandom' should now reference the mock instance
        Field secureRandomField = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        secureRandomField.setAccessible(true);
        Object fieldValue = secureRandomField.get(sslContextFactoryBean);
        assertSame("The secureRandom field should contain the mock instance set via setSecureRandom",
                mockSecureRandomFactory, fieldValue);
    }
}
