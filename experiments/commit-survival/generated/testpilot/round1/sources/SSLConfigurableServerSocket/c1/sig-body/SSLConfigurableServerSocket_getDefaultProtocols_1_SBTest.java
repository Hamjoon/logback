package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

public class SSLConfigurableServerSocket_getDefaultProtocols_1_SBTest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockDelegate = mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);

        // Instantiate SSLConfigurableServerSocket (using the no‑arg constructor if available)
        SSLConfigurableServerSocket socket = SSLConfigurableServerSocket.class
                .getDeclaredConstructor()
                .newInstance();

        // Inject the mock delegate via reflection
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

        // Act: invoke the method under test
        String[] actualProtocols = socket.getDefaultProtocols();

        // Assert: the returned array should match the mock's enabled protocols
        assertArrayEquals("The default protocols should be delegated correctly",
                expectedProtocols, actualProtocols);
    }
}
