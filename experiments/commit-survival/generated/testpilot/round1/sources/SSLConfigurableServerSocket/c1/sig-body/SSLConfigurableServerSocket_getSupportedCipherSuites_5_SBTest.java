package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_SBTest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Arrange: create a mock delegate that returns a known cipher suite array
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        String[] expectedSuites = new String[] { "TLS_FAKE_CIPHER_1", "TLS_FAKE_CIPHER_2" };
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedSuites);

        // Create a partial mock of SSLConfigurableServerSocket that invokes real methods
        SSLConfigurableServerSocket socket = Mockito.mock(SSLConfigurableServerSocket.class,
                                                          Mockito.CALLS_REAL_METHODS);

        // Inject the mock delegate into the private 'delegate' field via reflection
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

        // Act: call the method under test
        String[] actualSuites = socket.getSupportedCipherSuites();

        // Assert: the returned array must be exactly the one supplied by the mock delegate
        assertArrayEquals("Supported cipher suites should match the delegate's value",
                          expectedSuites, actualSuites);
    }
}
