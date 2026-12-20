package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NopStatusListener_addStatusEvent_Test {

    private NopStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        listener = new NopStatusListener();
    }

    /**
     * Supplies the arguments for {@link #addStatusEvent_shouldDoNothing(Status, boolean)}.
     *
     * @return a stream of {@link Arguments} – one with a mock {@link Status},
     *         another with {@code null}.
     */
    static Stream<Arguments> statusProvider() {
        // Create a mock Status instance – no behaviour is needed
        Status mockStatus = mock(Status.class);
        return Stream.of(// non‑null case
        Arguments.of(mockStatus, false), // null case
        Arguments.of(null, true));
    }

    @Test
    void addStatusEvent_shouldDoNothing_whenStatusIsProvided(@Mock Status mockStatus) {
        // Given: a mock Status (no behaviour needed)
        // When: the method is invoked
        assertDoesNotThrow(() -> listener.addStatusEvent(mockStatus));
        // Then: there should be no interaction with the mock Status
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatusEvent_shouldDoNothing_whenStatusIsNull() {
        // When: the method is invoked with null
        assertDoesNotThrow(() -> listener.addStatusEvent(null));
        // Then: nothing to verify – the call should simply succeed
    }

    /**
     * Parameterized test that verifies {@code addStatusEvent} does nothing
     * regardless of whether the supplied {@link Status} is {@code null} or a mock.
     *
     * @param status   the {@link Status} argument passed to the method under test
     * @param isNull   flag indicating whether {@code status} is {@code null}
     */
    @ParameterizedTest(name = "[{index}] status is {1}")
    @MethodSource("statusProvider")
    void addStatusEvent_shouldDoNothing(Status status, boolean isNull) {
        // When: the method is invoked with the supplied argument
        assertDoesNotThrow(() -> listener.addStatusEvent(status));
        // Then: if the argument is a mock, there must be no interaction with it
        if (!isNull) {
            verifyNoInteractions(status);
        }
        // No further verification is required for the null case
    }
}
