package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getSecureRandom()}.
 *
 * The current implementation creates a new {@link SecureRandomFactoryBean}
 * on each call when none has been supplied. After a {@code SecureRandomFactoryBean}
 * is explicitly set via {@code setSecureRandom}, the getter must return that
 * exact instance on subsequent calls. The test verifies both behaviours.
 */
public class SSLContextFactoryBean_getSecureRandom_6_STest {

    @Test
    public void testGetSecureRandom_LazyCreationAndCustomSetting() {
        // Create the bean under test.
        SSLContextFactoryBean sslFactory = new SSLContextFactoryBean();

        // 1. When no SecureRandomFactoryBean has been set, each call creates a new instance.
        SecureRandomFactoryBean firstInstance = sslFactory.getSecureRandom();
        assertNotNull("First lazy SecureRandomFactoryBean should not be null", firstInstance);

        SecureRandomFactoryBean secondInstance = sslFactory.getSecureRandom();
        assertNotNull("Second lazy SecureRandomFactoryBean should not be null", secondInstance);
        assertNotSame(
                "Subsequent lazy calls should return different SecureRandomFactoryBean instances",
                firstInstance, secondInstance);

        // 2. After explicitly setting a SecureRandomFactoryBean, the getter must return that instance.
        sslFactory.setSecureRandom(firstInstance);
        SecureRandomFactoryBean retrievedAfterSet = sslFactory.getSecureRandom();
        assertSame(
                "Getter should return the SecureRandomFactoryBean that was set via setSecureRandom",
                firstInstance, retrievedAfterSet);

        // 3. When a custom SecureRandomFactoryBean (mock) is supplied, the getter must return that exact mock.
        SecureRandomFactoryBean customSecureRandom = Mockito.mock(SecureRandomFactoryBean.class);
        sslFactory.setSecureRandom(customSecureRandom);
        SecureRandomFactoryBean retrievedCustom = sslFactory.getSecureRandom();
        assertSame(
                "Getter should return the custom SecureRandomFactoryBean after it is set",
                customSecureRandom, retrievedCustom);
    }
}
