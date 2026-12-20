package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addWarn_Test {

    /**
     * A minimal concrete implementation of the abstract {@link DynamicConverter}.
     */
    private static class DummyDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion needed for this test.
            return null;
        }
    }

    /**
     * Supplies the different message variations required by the parameterized test.
     */
    private static Stream<Arguments> provideMessagesForAddWarn() {
        String longMessage = "a".repeat(5_000);
        return Stream.of(Arguments.of("Test warning", "A WarnStatus containing the message \"Test warning\" is added"), // empty string
        Arguments.// empty string
        of(// empty string
        "", "A WarnStatus with an empty message is added"), Arguments.of(null, "A WarnStatus with a null message is added (no NPE)"), Arguments.of("Warning with newline\ncharacter", "Message with newline is preserved"), Arguments.of("   leading and trailing spaces   ", "Message retains leading/trailing whitespace"), Arguments.of("⚠️ Unicode warning 🚀", "Unicode characters are stored correctly"), Arguments.of(longMessage, "Very long message (5000 chars) is stored without truncation"), Arguments.of("Warning with %s placeholder", "Literal placeholder text is stored unchanged"));
    }

    @Test
    void addWarn_delegatesToContextAwareBase() {
        // given
        DummyDynamicConverter converter = new DummyDynamicConverter();
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        // replace the internal ContextAwareBase with a mock – the field has package visibility,
        // therefore it can be accessed directly from this test class (same package).
        converter.cab = mockCab;
        String warningMessage = "test warning";
        // when
        converter.addWarn(warningMessage);
        // then
        verify(mockCab, times(1)).addWarn(warningMessage);
    }

    /**
     * Parameterized test covering normal, empty, null and various special‑character messages.
     * For each input we verify that a {@link WarnStatus} with the expected message is added
     * to the {@link StatusManager}.
     */
    @ParameterizedTest(name = "{index}: msg=''{0}''")
    @MethodSource("provideMessagesForAddWarn")
    void addWarn_createsWarnStatus(String message, String description) {
        // given
        DummyDynamicConverter converter = new DummyDynamicConverter();
        // Mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Inject the mocked context into the converter (via ContextAwareBase)
        converter.setContext(mockContext);
        // when
        converter.addWarn(message);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof WarnStatus, "Captured status should be a WarnStatus");
        assertEquals(message, captured.getMessage(), description);
    }

    /**
     * Verify that {@code addWarn} does not throw when the converter has no {@link Context}
     * set (i.e., the internal {@code ContextAwareBase} holds a null context).
     */
    @Test
    void addWarn_withoutContextDoesNotThrow() {
        // given
        DummyDynamicConverter converter = new DummyDynamicConverter();
        // Ensure no context is set
        converter.setContext(null);
        // when / then – simply ensure no exception propagates
        assertDoesNotThrow(() -> converter.addWarn("Warning without context"));
    }

    /**
     * Simulate a {@link StatusManager} that throws a {@link RuntimeException}
     * when {@code add(Status)} is invoked. The exception should propagate out of
     * {@code addWarn}.
     */
    @Test
    void addWarn_statusManagerThrowsRuntimeException() {
        // given
        DummyDynamicConverter converter = new DummyDynamicConverter();
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Configure the mock to throw when add is called
        RuntimeException expected = new RuntimeException("status manager failure");
        doThrow(expected).when(mockStatusManager).add(any(Status.class));
        converter.setContext(mockContext);
        // when / then
        RuntimeException actual = assertThrows(RuntimeException.class, () -> converter.addWarn("Test warning triggering exception"));
        assertSame(expected, actual, "Exception from StatusManager should be propagated");
    }

    /**
     * When the {@link Context}'s {@link StatusManager} is {@code null},
     * {@code addWarn} ultimately results in a {@link NullPointerException}
     * (the behaviour of {@link ContextAwareBase} in this situation).
     */
    @Test
    void addWarn_nullStatusManagerResultsInNPE() {
        // given
        DummyDynamicConverter converter = new DummyDynamicConverter();
        Context mockContext = mock(Context.class);
        // Return null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        converter.setContext(mockContext);
        // when / then
        assertThrows(NullPointerException.class, () -> converter.addWarn("Another warning"));
    }
}
