package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.InfoStatus;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.params.provider.MethodSource;   // <-- added missing semicolon
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Assertions;
import java.util.stream.Stream;
import org.mockito.*;
import org.mockito.InOrder;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addInfo_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

    // a mock that will replace the real ContextAwareImpl inside the recorder
    @Mock
    private ContextAwareImpl mockAwareImpl;

    /**
     * List that would normally contain SAX events; the tests only verify its size.
     */
    private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The delegate that implements the {@code ContextAware} contract.
     * It is deliberately *non‑final* so that the test class can replace it
     * with a Mockito mock via reflection.
     */
    private ContextAwareImpl contextAwareImpl;

    // -----------------------------------------------------------------------
    public static class SaxEvent {
        // No behaviour required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh context for each test to avoid cross‑test contamination.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        // Replace the final field `contextAwareImpl` with our mock via reflection.
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, mockAwareImpl);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list to keep the context clean for the next test.
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
    }

    private static Stream<Arguments> edgeCaseMessages() {
        String longMsg = "a".repeat(10_000);
        String unicode = "Unicode test: 測試 🚀 🌟";
        String control = "Line1\nLine2\tTabbed";
        String placeholders = "Formatting placeholders: %s %d %f";
        return Stream.of(
                Arguments.of(longMsg, "10,000‑character string"),
                Arguments.of(unicode, "Unicode characters"),
                Arguments.of(control, "control characters (newline, tab)"),
                Arguments.of(placeholders, "raw format placeholders")
        );
    }

    /**
     * Returns an immutable view of the internal SAX‑event list.
     *
     * @return the list of recorded events
     */
    public List<SaxEvent> getSaxEventList() {
        return Collections.unmodifiableList(saxEventList);
    }

    @Test
    void addInfoShouldCreateInfoStatus() {
        // GIVEN
        String expectedMessage = "sample info message";
        // WHEN
        recorder.addInfo(expectedMessage);
        // THEN
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        Assertions.assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        Status status = statusList.get(0);
        Assertions.assertEquals(Status.INFO, status.getLevel(), "The recorded status level should be INFO");
        Assertions.assertEquals(expectedMessage, status.getMessage(), "The recorded status message should match the supplied message");
    }

    @Test
    void addInfoWithEmptyMessageShouldStillRecordInfoStatus() {
        // GIVEN
        String expectedMessage = "";
        // WHEN
        recorder.addInfo(expectedMessage);
        // THEN
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        Assertions.assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        Status status = statusList.get(0);
        Assertions.assertEquals(Status.INFO, status.getLevel(), "The recorded status level should be INFO even for empty messages");
        Assertions.assertEquals(expectedMessage, status.getMessage(), "The recorded status message should be the empty string");
    }

    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @CsvSource({ // empty string
            // literal null – will be converted to null by the provider
            "'Normal informational message'",
            "''",
            "null"
    })
    void addInfoDelegatesToContextAwareImpl(String msg) {
        // GIVEN – msg may be null (handled by the provider)
        // WHEN
        recorder.addInfo(msg);
        // THEN – verify exactly one delegation with the same argument
        Mockito.verify(mockAwareImpl, Mockito.times(1)).addInfo(msg);
    }

    @Test
    void addInfoWhenInternalImplIsNull_thenThrowsNPE() throws Exception {
        // GIVEN – force the internal field to null
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, null);
        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class,
                () -> recorder.addInfo("any message"),
                "Calling addInfo with a null internal ContextAwareImpl should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("edgeCaseMessages")
    void addInfoForEdgeCaseMessages(String msg, String description) {
        // WHEN
        recorder.addInfo(msg);
        // THEN – delegate exactly once with the same message
        Mockito.verify(mockAwareImpl, Mockito.times(1)).addInfo(msg);
    }

    @Test
    void addInfoConsecutiveCallsAreAllDelegated() {
        // GIVEN
        String first = "first call";
        String second = "second call";
        // WHEN
        recorder.addInfo(first);
        recorder.addInfo(second);
        // THEN – verify order and count
        InOrder inOrder = Mockito.inOrder(mockAwareImpl);
        inOrder.verify(mockAwareImpl).addInfo(first);
        inOrder.verify(mockAwareImpl).addInfo(second);
        Mockito.verifyNoMoreInteractions(mockAwareImpl);
    }

    @Test
    void addInfoDoesNotAlterSaxEventList() {
        // GIVEN
        int beforeSize = recorder.getSaxEventList().size();
        // WHEN
        recorder.addInfo("No state change");
        // THEN
        int afterSize = recorder.getSaxEventList().size();
        Assertions.assertEquals(beforeSize, afterSize, "addInfo must not modify the internal saxEventList");
    }

    @Test
    void addInfoPropagatesIllegalStateExceptionFromDelegate() {
        // GIVEN
        String msg = "Message causing exception";
        Mockito.doThrow(new IllegalStateException("delegate failure"))
                .when(mockAwareImpl).addInfo(msg);
        // WHEN / THEN
        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class,
                () -> recorder.addInfo(msg),
                "IllegalStateException from ContextAwareImpl should propagate");
        Assertions.assertEquals("delegate failure", ex.getMessage());
    }

    @Test
    void addInfoPropagatesNullPointerExceptionWhenDelegateReceivesNull() {
        // GIVEN
        Mockito.doThrow(new NullPointerException("null arg"))
                .when(mockAwareImpl).addInfo((String) Mockito.isNull());
        // WHEN / THEN
        NullPointerException ex = Assertions.assertThrows(NullPointerException.class,
                () -> recorder.addInfo(null),
                "NullPointerException from delegate should propagate");
        Assertions.assertEquals("null arg", ex.getMessage());
    }

    @Test
    void addInfoPropagatesIllegalArgumentExceptionFromDelegate() {
        // GIVEN
        String msg = "Invalid message format";
        Mockito.doThrow(new IllegalArgumentException("bad format"))
                .when(mockAwareImpl).addInfo(msg);
        // WHEN / THEN
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> recorder.addInfo(msg),
                "IllegalArgumentException from delegate should propagate");
        Assertions.assertEquals("bad format", ex.getMessage());
    }

    @Test
    void addInfoPropagatesUnsupportedOperationExceptionFromDelegate() {
        // GIVEN
        String msg = "Unsupported operation test";
        Mockito.doThrow(new UnsupportedOperationException("not supported"))
                .when(mockAwareImpl).addInfo(msg);
        // WHEN / THEN
        UnsupportedOperationException ex = Assertions.assertThrows(UnsupportedOperationException.class,
                () -> recorder.addInfo(msg),
                "UnsupportedOperationException from delegate should propagate");
        Assertions.assertEquals("not supported", ex.getMessage());
    }
}