package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a mock that invokes real (non‑abstract) methods.
        SSLConfigurableSocket socket = Mockito.mock(SSLConfigurableSocket.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that holds the hostname‑verification flag.
        Field hostnameVerificationField = SSLConfigurableSocket.class.getDeclaredField("hostnameVerification");
        hostnameVerificationField.setAccessible(true);

        // By default the flag should be false.
        assertThat(hostnameVerificationField.getBoolean(socket), Matchers.is(false));

        // Enable hostname verification and verify the internal state changes.
        socket.setHostnameVerification(true);
        assertThat(hostnameVerificationField.getBoolean(socket), Matchers.is(true));

        // Disable hostname verification again and verify.
        socket.setHostnameVerification(false);
        assertThat(hostnameVerificationField.getBoolean(socket), Matchers.is(false));
    }
}
