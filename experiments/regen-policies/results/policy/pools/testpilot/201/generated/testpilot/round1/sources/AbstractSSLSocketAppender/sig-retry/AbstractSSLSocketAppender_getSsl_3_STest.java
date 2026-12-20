package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_STest {

    /**
     * Use Logback's concrete {@link SocketAppender} which already implements all
     * abstract members of {@link AbstractSSLSocketAppender}.  This allows us to
     * instantiate the class without providing dummy implementations.
     */
    @Test
    public void testGetSsl() {
        // SocketAppender is a concrete subclass of AbstractSSLSocketAppender.
        SocketAppender appender = new SocketAppender();

        // First call should return a non‑null SSLConfiguration instance.
        SSLConfiguration ssl1 = appender.getSsl();
        assertNotNull("getSsl() should not return null", ssl1);

        // Subsequent calls must return the same instance (no re‑creation).
        SSLConfiguration ssl2 = appender.getSsl();
        assertSame("getSsl() should return the same instance on repeated calls", ssl1, ssl2);

        // Changing a property on the returned configuration should be reflected
        // on the same instance obtained later.
        String testPassword = "secretPassword";
        ssl1.setKeyStorePassword(testPassword);
        assertEquals("The keyStorePassword property should be set correctly",
                testPassword, ssl2.getKeyStorePassword());
    }
}
