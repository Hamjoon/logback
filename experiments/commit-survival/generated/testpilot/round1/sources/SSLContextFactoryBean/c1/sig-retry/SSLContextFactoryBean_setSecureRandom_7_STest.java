package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setSecureRandom(SecureRandomFactoryBean)}.
 *
 * The original test accessed a private field named {@code secureRandomFactoryBean},
 * which does not exist in the current Logback version (the field is named
 * {@code secureRandomFactory}).  To make the test robust across Logback releases,
 * we verify the behaviour through the public getter {@code getSecureRandom()}.
 */
public class SSLContextFactoryBean_setSecureRandom_7_STest {

    @Test
    public void testSetSecureRandom() throws Exception {
        // Arrange: create the bean under test and a mock SecureRandomFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SecureRandomFactoryBean mockSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);

        // Act: set the mock into the bean
        bean.setSecureRandom(mockSecureRandom);

        // Assert: the getter should now return the mock instance
        assertSame(
                "getSecureRandom() should return the mock instance set via setter",
                mockSecureRandom,
                bean.getSecureRandom()
        );

        // Act again: set null and verify the getter returns null
        bean.setSecureRandom(null);
        assertNull(
                "getSecureRandom() should return null after setting null",
                bean.getSecureRandom()
        );
    }
}
