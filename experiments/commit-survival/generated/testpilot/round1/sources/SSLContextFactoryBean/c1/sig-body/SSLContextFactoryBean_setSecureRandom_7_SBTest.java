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
public class SSLContextFactoryBean_setSecureRandom_7_SBTest {

    @Test
    public void testSetSecureRandom() throws Exception {
        // Arrange: create the bean under test and a mock SecureRandomFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);

        // Act: invoke the setter
        bean.setSecureRandom(mockSecureRandom);

        // Assert: the private field "secureRandom" should now reference the mock
        Field field = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        field.setAccessible(true);
        Object actual = field.get(bean);
        assertSame("The secureRandom field should be set to the provided mock instance",
                mockSecureRandom, actual);
    }
}
