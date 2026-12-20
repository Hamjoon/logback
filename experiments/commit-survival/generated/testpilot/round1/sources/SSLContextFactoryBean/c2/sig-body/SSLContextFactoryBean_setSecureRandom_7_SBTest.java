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

        // Act: set the mock into the bean
        bean.setSecureRandom(mockSecureRandom);

        // Assert: the private field 'secureRandom' now references the mock instance
        Field secureRandomField = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        secureRandomField.setAccessible(true);
        Object fieldValue = secureRandomField.get(bean);
        assertSame("secureRandom field should contain the mock instance after setSecureRandom",
                mockSecureRandom, fieldValue);

        // Additional check: setting null should clear the field
        bean.setSecureRandom(null);
        Object clearedValue = secureRandomField.get(bean);
        assertNull("secureRandom field should be null after setting null", clearedValue);
    }
}
