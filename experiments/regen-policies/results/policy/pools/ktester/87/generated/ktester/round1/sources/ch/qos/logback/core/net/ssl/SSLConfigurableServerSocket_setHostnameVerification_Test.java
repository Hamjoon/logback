package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLServerSocket;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setHostnameVerification_Test {

    @Mock
    private SSLServerSocket // mocked delegate used by the wrapper
    mockDelegate;

    // class under test
    private SSLConfigurableServerSocket configurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // The wrapper is created with the mocked delegate before each test.
        configurableSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @Test
    @DisplayName("setHostnameVerification(true) should not interact with the delegate")
    void setHostnameVerification_true_noInteraction() {
        // Given – the wrapper is already instantiated in @BeforeEach
        // When
        configurableSocket.setHostnameVerification(true);
        // Then – the delegate must not have been touched
        verifyNoInteractions(mockDelegate);
    }

    @Test
    @DisplayName("setHostnameVerification(false) should not interact with the delegate")
    void setHostnameVerification_false_noInteraction() {
        // Given – the wrapper is already instantiated in @BeforeEach
        // When
        configurableSocket.setHostnameVerification(false);
        // Then – the delegate must not have been touched
        verifyNoInteractions(mockDelegate);
    }

    @Test
    @DisplayName("need‑client‑auth flag remains unchanged after setHostnameVerification(true)")
    void needClientAuth_preservedAfterHostnameVerification() {
        // Arrange – set need‑client‑auth to true
        configurableSocket.setNeedClientAuth(true);
        // Verify the delegate received the configuration call
        verify(mockDelegate).setNeedClientAuth(true);
        // Reset interactions so that we can assert that the next call does nothing
        clearInvocations(mockDelegate);
        // Act – invoke the no‑op method
        configurableSocket.setHostnameVerification(true);
        // Assert – no further interaction with the delegate
        verifyNoInteractions(mockDelegate);
    }

    @Test
    @DisplayName("enabled cipher suites stay unchanged after setHostnameVerification(false)")
    void enabledCipherSuites_preservedAfterHostnameVerification() {
        // Arrange – configure a custom cipher suite list
        String[] suites = { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        configurableSocket.setEnabledCipherSuites(suites);
        verify(mockDelegate).setEnabledCipherSuites(suites);
        clearInvocations(mockDelegate);
        // Act
        configurableSocket.setHostnameVerification(false);
        // Assert – the delegate was not touched again
        verifyNoInteractions(mockDelegate);
    }

    @Test
    @DisplayName("sequence of two hostnameVerification calls leaves socket unchanged")
    void sequence_twoHostnameVerificationCalls_noSideEffect() {
        // Act – call false then true
        configurableSocket.setHostnameVerification(false);
        configurableSocket.setHostnameVerification(true);
        // Assert – still no interaction with the delegate
        verifyNoInteractions(mockDelegate);
    }

    @Test
    @DisplayName("enabled protocols remain unchanged after setHostnameVerification(false)")
    void enabledProtocols_preservedAfterHostnameVerification() {
        // Arrange – enable a specific protocol
        String[] protocols = { "TLSv1.2" };
        configurableSocket.setEnabledProtocols(protocols);
        verify(mockDelegate).setEnabledProtocols(protocols);
        clearInvocations(mockDelegate);
        // Act
        configurableSocket.setHostnameVerification(false);
        // Assert – no additional delegate calls
        verifyNoInteractions(mockDelegate);
    }

    @Test
    @DisplayName("order of operations: configuration first, then hostname verification – no extra calls")
    void order_configurationThenHostnameVerification() {
        // Arrange – configure multiple properties
        configurableSocket.setNeedClientAuth(true);
        String[] suites = { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        configurableSocket.setEnabledCipherSuites(suites);
        String[] protocols = { "TLSv1.3" };
        configurableSocket.setEnabledProtocols(protocols);
        // Verify the three configuration calls happened in the given order
        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setNeedClientAuth(true);
        inOrder.verify(mockDelegate).setEnabledCipherSuites(suites);
        inOrder.verify(mockDelegate).setEnabledProtocols(protocols);
        clearInvocations(mockDelegate);
        // Act – invoke the no‑op method
        configurableSocket.setHostnameVerification(true);
        // Assert – no further interaction
        verifyNoInteractions(mockDelegate);
    }
}
