package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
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
    Context // dependency of ContextAwareImpl
    mockContext;

    // the origin object passed to the constructor
    private Object origin;

    // spy of the class under test
    private ContextAwareImpl spy;

    @BeforeEach
    void setupBeforeEach() {
        // initialise the origin and the spy instance before each test
        origin = new Object();
        // Create a real instance and then spy on it so we can verify the internal call to addStatus(...)
        spy = spy(new ContextAwareImpl(mockContext, origin));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interference.
        reset(mockContext);
    }

    /**
     * Supplies the four test cases described in the JSON specification.
     *
     * @return a stream of arguments: description, message, throwable
     */
    private static Stream<Arguments> provideAddWarnParameters() {
        return Stream.of(Arguments.of("Standard case: non‑null message and non‑null throwable", "Normal warning message", new IllegalArgumentException("illegal argument")), Arguments.of("Message is null while throwable is present", null, new RuntimeException("runtime")), Arguments.of("Throwable is null while message is non‑null", "Warning without throwable", null), Arguments.of("Both parameters are null", null, null));
    }

    @Test
    void testAddWarn_WithThrowable_DelegatesToAddStatusWithWarnStatus() {
        // given
        String warningMessage = "something went wrong";
        Throwable cause = new IllegalStateException("root cause");
        // when
        spy.addWarn(warningMessage, cause);
        // then
        // capture the Status object passed to addStatus(...)
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spy, times(1)).addStatus(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof WarnStatus, "Status should be an instance of WarnStatus");
        // verify the content of the WarnStatus
        WarnStatus warnStatus = (WarnStatus) captured;
        assertEquals(warningMessage, warnStatus.getMessage(), "Message should be preserved");
        assertEquals(cause, warnStatus.getThrowable(), "Throwable should be preserved");
        assertEquals(origin, warnStatus.getOrigin(), "Origin should be the one supplied to the constructor");
    }

    /**
     * Parameterised test that covers:
     * <ul>
     *   <li>normal non‑null message & non‑null throwable</li>
     *   <li>null message & non‑null throwable</li>
     *   <li>non‑null message & null throwable</li>
     *   <li>null message & null throwable</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAddWarnParameters")
    void testAddWarn_WithThrowable_VariousScenarios(String description, String msg, Throwable ex) {
        // Ensure no leftover interactions from previous invocations of the same test instance.
        clearInvocations(spy);
        // Act
        spy.addWarn(msg, ex);
        // Assert – capture the Status passed to addStatus(...)
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spy, times(1)).addStatus(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof WarnStatus, "The captured status should be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) captured;
        assertEquals(msg, warnStatus.getMessage(), "WarnStatus should contain the exact message supplied to addWarn");
        assertEquals(ex, warnStatus.getThrowable(), "WarnStatus should contain the exact throwable supplied to addWarn");
        assertEquals(origin, warnStatus.getOrigin(), "WarnStatus should contain the origin object supplied to the constructor");
    }
}
