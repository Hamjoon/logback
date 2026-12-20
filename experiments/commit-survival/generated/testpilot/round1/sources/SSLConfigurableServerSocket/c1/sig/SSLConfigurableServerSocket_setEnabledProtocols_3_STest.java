package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableServerSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket and wrap it with SSLConfigurableServerSocket
        SSLServerSocket mockSslServerSocket = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(mockSslServerSocket);

        // Define the protocols we want to enable
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test
        configurableSocket.setEnabledProtocols(expectedProtocols);

        // Assert: verify that the underlying SSLServerSocket received the same call
        Mockito.verify(mockSslServerSocket).setEnabledProtocols(expectedProtocols);
    }
}
