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

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any of its
     * super‑classes. The field is made accessible before being returned.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the class hierarchy
     */
    private static Field getFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a mock that invokes real (non‑abstract) methods.
        SSLConfigurableSocket socket = Mockito.mock(SSLConfigurableSocket.class, Mockito.CALLS_REAL_METHODS);

        // The boolean flag is declared in SSLConfigurableSocket or one of its super‑classes.
        Field hostnameVerificationField = getFieldRecursively(SSLConfigurableSocket.class, "hostnameVerification");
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
