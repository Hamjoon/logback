package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests that {@link SSLConfigurableServerSocket#setEnabledProtocols(String[])} correctly
 * delegates the call to the underlying {@link SSLServerSocket}.
 */
public class SSLConfigurableServerSocket_setEnabledProtocols_3_SBTest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket and wrap it.
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket wrapper = new SSLConfigurableServerSocket(mockDelegate);

        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test.
        wrapper.setEnabledProtocols(expectedProtocols);

        // Assert: the delegate received exactly the same call.
        Mockito.verify(mockDelegate, Mockito.times(1)).setEnabledProtocols(expectedProtocols);
        Mockito.verifyNoMoreInteractions(mockDelegate);
    }
}
