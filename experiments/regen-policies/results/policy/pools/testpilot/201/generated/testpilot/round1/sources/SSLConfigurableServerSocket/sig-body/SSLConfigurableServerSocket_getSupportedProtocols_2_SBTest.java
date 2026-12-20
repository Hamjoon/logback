package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

public class SSLConfigurableServerSocket_getSupportedProtocols_2_SBTest {

    @Test
    public void testGetSupportedProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Create a real‑method mock of SSLConfigurableServerSocket
        SSLConfigurableServerSocket socket = Mockito.mock(SSLConfigurableServerSocket.class,
                Mockito.CALLS_REAL_METHODS);

        // Inject the mock delegate into the private 'delegate' field
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

        // Act: invoke the method under test
        String[] actualProtocols = socket.getSupportedProtocols();

        // Assert: the returned array matches the mock's array
        assertArrayEquals("Supported protocols should be delegated correctly", expectedProtocols, actualProtocols);

        // Verify that the delegate's method was indeed called
        Mockito.verify(mockDelegate, Mockito.times(1)).getSupportedProtocols();
    }
}
