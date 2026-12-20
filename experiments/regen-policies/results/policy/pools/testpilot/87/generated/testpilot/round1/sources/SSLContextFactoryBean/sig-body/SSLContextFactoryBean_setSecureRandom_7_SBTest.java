package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class SSLContextFactoryBean_setSecureRandom_7_SBTest {

    @Test
    public void testSetSecureRandom() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);

        // Act – set a non‑null SecureRandomFactoryBean
        bean.setSecureRandom(mockSecureRandom);

        // Assert – the private field 'secureRandom' should reference the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("secureRandom");
        field.setAccessible(true);
        Object storedValue = field.get(bean);
        assertSame("secureRandom field should contain the mock instance", mockSecureRandom, storedValue);

        // Act – set null
        bean.setSecureRandom(null);

        // Assert – the private field should now be null
        storedValue = field.get(bean);
        assertNull("secureRandom field should be null after setting null", storedValue);
    }
}
