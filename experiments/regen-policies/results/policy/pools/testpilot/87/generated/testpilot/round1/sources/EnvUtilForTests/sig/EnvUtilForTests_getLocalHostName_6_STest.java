package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;

/**
 * Test class for {@link EnvUtilForTests#getLocalHostName()}.
 * The method is expected to return a non‑null, non‑empty host name.
 * When the underlying {@link InetAddress#getLocalHost()} call succeeds,
 * the returned value should be identical to {@code InetAddress.getLocalHost().getHostName()}.
 */
public class EnvUtilForTests_getLocalHostName_6_STest {

    @Test
    public void testGetLocalHostName() throws Exception {
        // Obtain the "canonical" host name using the JDK directly.
        String jdkHostName = InetAddress.getLocalHost().getHostName();

        // Call the method under test.
        String envUtilHostName = EnvUtilForTests.getLocalHostName();

        // Basic sanity checks – never null or empty.
        assertNotNull("EnvUtilForTests.getLocalHostName() returned null", envUtilHostName);
        assertFalse("EnvUtilForTests.getLocalHostName() returned an empty string", envUtilHostName.isEmpty());

        // The host name should consist only of typical hostname characters.
        assertThat("Host name contains illegal characters",
                envUtilHostName, Matchers.matchesPattern("^[\\w.-]+$"));

        // If the JDK could resolve a host name, the two results should match.
        if (jdkHostName != null && !jdkHostName.isEmpty()) {
            assertEquals("EnvUtilForTests.getLocalHostName() differs from InetAddress.getLocalHost().getHostName()",
                    jdkHostName, envUtilHostName);
        }
    }
}
