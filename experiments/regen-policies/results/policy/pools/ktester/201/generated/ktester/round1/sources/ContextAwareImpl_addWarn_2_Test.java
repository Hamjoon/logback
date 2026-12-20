package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addWarn_2_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // The object used as the “origin” for the ContextAwareImpl instance.
    private final Object origin = new Object();

    // Instance under test.
    private ContextAwareImpl contextAwareImpl;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the context to return the mocked StatusManager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the class under test with the mocked Context and a concrete origin.
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        clearInvocations(mockContext, mockStatusManager);
    }

    /**
     * Supplies the four combinations required by the specification:
     * <ul>
     *   <li>both non‑null,</li>
     *   <li>message null, throwable non‑null,</li>
     *   <li>message non‑null, throwable null,</li>
     *   <li>both null.</li>
     * </ul>
     */
    private static Stream<Arguments> provideWarnParameters() {
        return Stream.of(Arguments.of("Test warning", new IllegalArgumentException("bad")), Arguments.of(null, new NullPointerException()), Arguments.of("Only message", null), Arguments.of(null, null));
    }

    @Test
    void addWarn_WithMessageAndThrowable_ShouldCreateWarnStatusAndAddIt() {
        // GIVEN
        String warningMessage = "test warning";
        Throwable cause = new RuntimeException("boom");
        // WHEN
        contextAwareImpl.addWarn(warningMessage, cause);
        // THEN
        // Capture the Status object handed to the StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof WarnStatus, "The status added should be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) capturedStatus;
        assertEquals(warningMessage, warnStatus.getMessage(), "WarnStatus should contain the supplied message");
        assertEquals(cause, warnStatus.getThrowable(), "WarnStatus should contain the supplied throwable");
        assertEquals(origin, warnStatus.getOrigin(), "WarnStatus should contain the origin supplied to ContextAwareImpl");
    }

    /**
     * Parameterised test that covers all combinations of {@code msg} and {@code ex}
     * being {@code null} or non‑null.
     *
     * For each combination we verify that:
     * <ul>
     *   <li>a {@link WarnStatus} is created,</li>
     *   <li>its message matches the supplied {@code msg},</li>
     *   <li>its throwable matches the supplied {@code ex},</li>
     *   <li>its origin equals the {@code origin} field of the instance,</li>
     *   <li>the status is added exactly once to the {@link StatusManager}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("provideWarnParameters")
    void addWarn_StatusCreationAndForwarding(String msg, Throwable ex) {
        // WHEN
        contextAwareImpl.addWarn(msg, ex);
        // THEN – capture the status handed to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof WarnStatus, "The status added should be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) captured;
        assertEquals(msg, warnStatus.getMessage(), "WarnStatus should contain the supplied message (including null)");
        assertEquals(ex, warnStatus.getThrowable(), "WarnStatus should contain the supplied throwable (including null)");
        assertEquals(origin, warnStatus.getOrigin(), "WarnStatus should contain the origin supplied to ContextAwareImpl");
    }

    /**
     * When the {@link Context} is {@code null} the call to {@code addWarn}
     * should propagate a {@link NullPointerException} that originates from
     * {@code addStatus}.
     */
    @Test
    void addWarn_WhenContextIsNull_throwsNullPointerException() {
        // GIVEN – explicitly remove the context
        contextAwareImpl.setContext(null);
        String msg = "Warning without context";
        RuntimeException ex = new RuntimeException("boom");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextAwareImpl.addWarn(msg, ex), "Expected NullPointerException when context is not set");
        // No interaction with a StatusManager should have happened.
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * When a {@link Context} is present but its {@link StatusManager} is {@code null},
     * {@code addWarn} should throw an {@link IllegalStateException}.
     */
    @Test
    void addWarn_WhenStatusManagerIsNull_throwsIllegalStateException() {
        // GIVEN – make the Context return a null StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        String msg = "Warning with empty status manager";
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> contextAwareImpl.addWarn(msg, null), "Expected IllegalStateException when StatusManager is null");
        // Optional: check that the exception message mentions the missing manager.
        assertTrue(thrown.getMessage().toLowerCase().contains("statusmanager"), "Exception message should indicate missing StatusManager");
        // No status should have been added.
        verifyNoInteractions(mockStatusManager);
    }
}
