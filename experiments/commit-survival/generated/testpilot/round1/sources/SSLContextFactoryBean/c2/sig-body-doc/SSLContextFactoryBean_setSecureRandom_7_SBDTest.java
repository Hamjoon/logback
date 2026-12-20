package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setSecureRandom(SecureRandomFactoryBean)}.
 */
public class SSLContextFactoryBean_setSecureRandom_7_SBDTest {

    @Test
    public void testSetSecureRandom() throws Exception {
        // Arrange: create the bean under test and a mock SecureRandomFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);

        // Act: set the mock into the SSLContextFactoryBean
        sslContextFactoryBean.setSecureRandom(mockSecureRandom);

        // Assert: the private field 'secureRandom' now references the mock instance
        Field secureRandomField = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        secureRandomField.setAccessible(true);
        Object actual = secureRandomField.get(sslContextFactoryBean);
        assertSame("The secureRandom field should be set to the provided mock instance",
                mockSecureRandom, actual);
    }
}
