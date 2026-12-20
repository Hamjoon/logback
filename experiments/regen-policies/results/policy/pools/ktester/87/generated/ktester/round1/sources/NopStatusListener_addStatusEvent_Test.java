package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NopStatusListener_addStatusEvent_Test {

    private NopStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new NopStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference.
        listener = null;
    }

    /**
     * Supplies the arguments for {@link #addStatusEvent_shouldDoNothing_andNotInteractWithStatus(Status)}.
     *
     * @return a stream of {@link Arguments}, each containing a {@link Status} (or {@code null})
     */
    static Stream<Arguments> statusProvider() {
        // a null argument
        Arguments nullArg = Arguments.of((Status) null);
        // a mocked Status instance (represents a "valid" Status object)
        Status mockStatus = mock(Status.class);
        Arguments mockArg = Arguments.of(mockStatus);
        return Stream.of(nullArg, mockArg);
    }

    @Test
    void addStatusEvent_shouldDoNothing_andNotInteractWithStatus() {
        // given: a mock Status instance
        Status mockStatus = mock(Status.class);
        // when: the method under test is invoked
        assertDoesNotThrow(() -> listener.addStatusEvent(mockStatus));
        // then: verify that the mock was never interacted with
        verifyNoInteractions(mockStatus);
    }
}
