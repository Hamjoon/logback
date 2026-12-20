package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import javax.net.ssl.SSLServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLConfigurableServerSocket}.
 *
 * <p>The tests are organised as follows:</p>
 * <ul>
 *   <li>Basic behaviour – each public method is exercised once with a normal, non‑edge value.</li>
 *   <li>Edge‑case handling – null arguments, empty arrays and verification that no
 *       unexpected interactions occur.</li>
 *   <li>Exception propagation – ensure that runtime exceptions thrown by the underlying
 *       {@link SSLServerSocket} are propagated unchanged.</li>
 * </ul>
 *
 * <p>All tests use a Mockito mock of {@link SSLServerSocket}.  The class under test simply
 * forwards calls to the delegate, therefore the mock allows us to verify that forwarding
 * is performed correctly without needing a real SSL socket.</p>
 */
@RunWith(MockitoJUnitRunner.class)
public class SSLConfigurableServerSocketTest {

    @Mock
    private SSLServerSocket mockDelegate;

    /**
     * Helper to create the class under test with the injected mock delegate.
     */
    private SSLConfigurableServerSocket createSUT() {
        return new SSLConfigurableServerSocket(mockDelegate);
    }

    // -------------------------------------------------------------------------
    // 1.  getDefaultProtocols()
    // -------------------------------------------------------------------------

    @Test
    public void getDefaultProtocols_returnsDelegateValue() {
        // Arrange
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(expected);
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        String[] actual = sut.getDefaultProtocols();

        // Assert
        assertArrayEquals("The returned protocol array must match the delegate's value", expected, actual);
        Mockito.verify(mockDelegate).getEnabledProtocols();
    }

    @Test
    public void getDefaultProtocols_delegateReturnsNull_isHandled() {
        // Arrange
        Mockito.when(mockDelegate.getEnabledProtocols()).thenReturn(null);
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        String[] actual = sut.getDefaultProtocols();

        // Assert
        assertNull("When delegate returns null the wrapper should also return null", actual);
    }

    // -------------------------------------------------------------------------
    // 2.  getSupportedProtocols()
    // -------------------------------------------------------------------------

    @Test
    public void getSupportedProtocols_returnsDelegateValue() {
        // Arrange
        String[] expected = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };
        Mockito.when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        String[] actual = sut.getSupportedProtocols();

        // Assert
        assertArrayEquals(expected, actual);
        Mockito.verify(mockDelegate).getSupportedProtocols();
    }

    // -------------------------------------------------------------------------
    // 3.  setEnabledProtocols(String[])
    // -------------------------------------------------------------------------

    @Test
    public void setEnabledProtocols_forwardsArrayToDelegate() {
        // Arrange
        String[] protocols = new String[] { "TLSv1.2" };
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        sut.setEnabledProtocols(protocols);

        // Assert
        Mockito.verify(mockDelegate).setEnabledProtocols(protocols);
    }

    @Test(expected = NullPointerException.class)
    public void setEnabledProtocols_nullArray_propagatesException() {
        // Arrange
        Mockito.doThrow(new NullPointerException("null array")).when(mockDelegate)
                .setEnabledProtocols(Mockito.isNull());
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        sut.setEnabledProtocols(null);

        // Exception is expected – verification is implicit
    }

    @Test
    public void setEnabledProtocols_emptyArray_isAccepted() {
        // Arrange
        String[] empty = new String[0];
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        sut.setEnabledProtocols(empty);

        // Assert
        Mockito.verify(mockDelegate).setEnabledProtocols(empty);
    }

    // -------------------------------------------------------------------------
    // 4.  getDefaultCipherSuites()
    // -------------------------------------------------------------------------

    @Test
    public void getDefaultCipherSuites_returnsDelegateValue() {
        // Arrange
        String[] expected = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expected);
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        String[] actual = sut.getDefaultCipherSuites();

        // Assert
        assertArrayEquals(expected, actual);
        Mockito.verify(mockDelegate).getEnabledCipherSuites();
    }

    // -------------------------------------------------------------------------
    // 5.  getSupportedCipherSuites()
    // -------------------------------------------------------------------------

    @Test
    public void getSupportedCipherSuites_returnsDelegateValue() {
        // Arrange
        String[] expected = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expected);
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        String[] actual = sut.getSupportedCipherSuites();

        // Assert
        assertArrayEquals(expected, actual);
        Mockito.verify(mockDelegate).getSupportedCipherSuites();
    }

    // -------------------------------------------------------------------------
    // 6.  setEnabledCipherSuites(String[])
    // -------------------------------------------------------------------------

    @Test
    public void setEnabledCipherSuites_forwardsArrayToDelegate() {
        // Arrange
        String[] suites = new String[] { "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384" };
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        sut.setEnabledCipherSuites(suites);

        // Assert
        Mockito.verify(mockDelegate).setEnabledCipherSuites(suites);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setEnabledCipherSuites_invalidSuite_propagatesException() {
        // Arrange
        String[] bad = new String[] { "INVALID_SUITE" };
        Mockito.doThrow(new IllegalArgumentException("unsupported suite")).when(mockDelegate)
                .setEnabledCipherSuites(bad);
        SSLConfigurableServerSocket sut = createSUT();

        // Act
        sut.setEnabledCipherSuites(bad);
    }

    // -------------------------------------------------------------------------
    // 7.  setNeedClientAuth(boolean)
    // -------------------------------------------------------------------------

    @Test
    public void setNeedClientAuth_true_isForwarded() {
        SSLConfigurableServerSocket sut = createSUT();

        sut.setNeedClientAuth(true);

        Mockito.verify(mockDelegate).setNeedClientAuth(true);
    }

    @Test
    public void setNeedClientAuth_false_isForwarded() {
        SSLConfigurableServerSocket sut = createSUT();

        sut.setNeedClientAuth(false);

        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }

    // -------------------------------------------------------------------------
    // 8.  setWantClientAuth(boolean)
    // -------------------------------------------------------------------------

    @Test
    public void setWantClientAuth_true_isForwarded() {
        SSLConfigurableServerSocket sut = createSUT();

        sut.setWantClientAuth(true);

        Mockito.verify(mockDelegate).setWantClientAuth(true);
    }

    @Test
    public void setWantClientAuth_false_isForwarded() {
        SSLConfigurableServerSocket sut = createSUT();

        sut.setWantClientAuth(false);

        Mockito.verify(mockDelegate).setWantClientAuth(false);
    }

    // -------------------------------------------------------------------------
    // 9.  setHostnameVerification(boolean) – no‑op for server sockets
    // -------------------------------------------------------------------------

    @Test
    public void setHostnameVerification_doesNotInteractWithDelegate() {
        SSLConfigurableServerSocket sut = createSUT();

        // Act – call both true and false; neither should touch the delegate
        sut.setHostnameVerification(true);
        sut.setHostnameVerification(false);

        // Assert – verify that none of the delegate's methods were invoked
        Mockito.verifyNoInteractions(mockDelegate);
    }

    // -------------------------------------------------------------------------
    // 10.  Interaction ordering sanity check (optional)
    // -------------------------------------------------------------------------

    @Test
    public void multipleCalls_areInvokedInGivenOrder() {
        SSLConfigurableServerSocket sut = createSUT();

        sut.setNeedClientAuth(true);
        sut.setWantClientAuth(false);
        sut.setEnabledProtocols(new String[] { "TLSv1.3" });

        InOrder inOrder = Mockito.inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setNeedClientAuth(true);
        inOrder.verify(mockDelegate).setWantClientAuth(false);
        inOrder.verify(mockDelegate).setEnabledProtocols(Mockito.any(String[].class));
    }

    // -------------------------------------------------------------------------
    // 11.  Constructor null‑delegate check – not required by the class but useful
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void constructor_nullDelegate_throwsException() {
        new SSLConfigurableServerSocket(null);
    }
}
