package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLSocket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link SSLConfigurableSocket#getDefaultProtocols()}.
 */
@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getDefaultProtocols_Test {

    @Mock
    private SSLSocket mockDelegate; // mocked SSLSocket used as delegate

    // instance under test
    private SSLConfigurableSocket socket;

    private static final String[] SAMPLE_PROTOCOLS = { "TLSv1.2", "TLSv1.3" };

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (required when not using @InjectMocks)
        MockitoAnnotations.openMocks(this);
        // Default stub – individual tests may override this behaviour.
        when(mockDelegate.getEnabledProtocols()).thenReturn(SAMPLE_PROTOCOLS.clone());
        // Create the object under test with the mocked delegate.
        socket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockDelegate);
    }

    /**
     * Provides different delegate return values together with the expected result.
     */
    private static Stream<Arguments> protocolProvider() {
        return Stream.of(
                Arguments.of(
                        new String[] { "TLSv1.2", "TLSv1.3" },
                        new String[] { "TLSv1.2", "TLSv1.3" },
                        "Delegate returns multiple enabled protocols."
                ),
                Arguments.of(
                        new String[] { "TLSv1" },
                        new String[] { "TLSv1" },
                        "Delegate returns a single enabled protocol."
                ),
                Arguments.of(
                        new String[] {},
                        new String[] {},
                        "Delegate returns an empty array (no protocols enabled)."
                )
        );
    }

    @Test
    void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        // When
        String[] result = socket.getDefaultProtocols();
        // Then
        assertNotNull(result, "Result should not be null");
        assertArrayEquals(SAMPLE_PROTOCOLS, result,
                "The returned protocols must match the delegate's enabled protocols");
        // Verify that the delegate method was invoked exactly once.
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("protocolProvider")
    void getDefaultProtocols_variousScenarios(String[] delegateReturn, String[] expected, String description) {
        // Arrange: override the default stub for this specific case
        when(mockDelegate.getEnabledProtocols()).thenReturn(delegateReturn.clone());
        // Act
        String[] result = socket.getDefaultProtocols();
        // Assert
        assertNotNull(result, "Result should never be null for non‑null delegate return");
        assertArrayEquals(expected, result,
                "Returned protocols must match the delegate's enabled protocols");
        // Verify exactly one interaction with the delegate
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_delegateReturnsNull() {
        // Arrange: delegate returns null (e.g., socket not yet initialized)
        when(mockDelegate.getEnabledProtocols()).thenReturn(null);
        // Act
        String[] result = socket.getDefaultProtocols();
        // Assert
        assertNull(result, "When the delegate returns null, the method should propagate null");
        // Verify interaction
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_returnsCopyNotReference() {
        // Arrange: delegate returns a fresh clone each call (as set in @BeforeEach)
        when(mockDelegate.getEnabledProtocols()).thenReturn(SAMPLE_PROTOCOLS.clone());
        // First call – capture the array
        String[] firstCall = socket.getDefaultProtocols();
        assertArrayEquals(SAMPLE_PROTOCOLS, firstCall,
                "First call should return the delegate's protocols");
        // Mutate the returned array – this must not affect the delegate's internal state
        firstCall[0] = "MUTATED_PROTOCOL";
        // Second call – should still return the original protocols
        String[] secondCall = socket.getDefaultProtocols();
        assertArrayEquals(SAMPLE_PROTOCOLS, secondCall,
                "Second call must return the original protocols, proving a copy is returned each time");
        // Verify that the delegate method was called twice (once per call)
        verify(mockDelegate, times(2)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }
}