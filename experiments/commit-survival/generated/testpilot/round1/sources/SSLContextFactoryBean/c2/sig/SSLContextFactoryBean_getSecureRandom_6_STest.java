package ch.qos.logback.core.net.ssl;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 *
 * The method is expected to lazily create a {@link SecureRandomFactoryBean}
 * when none has been supplied and to return the same instance on subsequent
 * calls. It should also return a custom instance when one is set via
 * {@code setSecureRandom}.
 */
public class SSLContextFactoryBean_getSecureRandom_6_STest {

    @Test
    public void testGetSecureRandom() {
        // Create the bean under test.
        SSLContextFactoryBean sslFactory = new SSLContextFactoryBean();

        // 1. When no SecureRandomFactoryBean has been set, the getter should
        //    lazily create a non‑null instance.
        SecureRandomFactoryBean defaultSecureRandom = sslFactory.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean should not be null", defaultSecureRandom);

        // 2. Subsequent calls must return the same instance (no new objects created).
        SecureRandomFactoryBean secondCall = sslFactory.getSecureRandom();
        assertSame("Subsequent calls should return the same SecureRandomFactoryBean instance",
                defaultSecureRandom, secondCall);

        // 3. When a custom SecureRandomFactoryBean is supplied, the getter must
        //    return that exact instance.
        SecureRandomFactoryBean customSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);
        sslFactory.setSecureRandom(customSecureRandom);
        SecureRandomFactoryBean retrieved = sslFactory.getSecureRandom();
        assertSame("Getter should return the custom SecureRandomFactoryBean after it is set",
                customSecureRandom, retrieved);
    }
}
