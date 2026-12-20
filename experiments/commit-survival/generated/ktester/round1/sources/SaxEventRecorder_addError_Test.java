package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_Test {

    private static ContextBase context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase so that status lists do not interfere.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid leakage between tests.
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
    }

    /**
     * Helper that injects a (mock) {@link ContextAwareImpl} into the recorder
     * via reflection, bypassing the final modifier.
     */
    private void injectContextAwareImpl(SaxEventRecorder target, ContextAwareImpl impl) throws Exception {
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        // Attempt to clear the FINAL modifier if the underlying JDK still
        // provides the "modifiers" field.  If it does not exist (Java 12+),
        // we simply ignore the exception – the subsequent set() will still
        // succeed for test purposes.
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (NoSuchFieldException ignored) {
            // No "modifiers" field – nothing to do.
        }
        field.set(target, impl);
    }

    /* --------------------------------------------------------------
     *  Edge‑case strings – parameterised test.
     *  Also checks that no internal state (saxEventList, locator) changes.
     * -------------------------------------------------------------- */
    private static Stream<String> edgeCaseMessages() {
        return Stream.of(// very long string
        "a".repeat(10_000), // various line breaks
        "Line1\nLine2\r\nLine3", // non‑ASCII + emoji
        "Unicode test – 測試 – 🚀", // format‑like placeholders
        "Message with format specifiers %s %d", // whitespace preservation
        "   leading and trailing spaces   ", // control characters
        "\u0000\u0001\u001F control chars");
    }

    /**
     * Verify that a normal, non‑null message results in an ERROR status
     * with the same message.
     */
    @Test
    void addErrorWithMessageCreatesErrorStatus() {
        // given
        String errorMessage = "something went wrong";
        // when
        recorder.addError(errorMessage);
        // then
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        Assertions.assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        Status lastStatus = statusList.get(statusList.size() - 1);
        Assertions.assertEquals(Status.ERROR, lastStatus.getLevel(), "The status level should be ERROR");
        Assertions.assertEquals(errorMessage, lastStatus.getMessage(), "The status message should match the supplied error message");
    }

    /**
     * Verify that an empty string is still recorded as an ERROR status.
     */
    @Test
    void addErrorWithEmptyMessageCreatesErrorStatus() {
        // given
        String errorMessage = "";
        // when
        recorder.addError(errorMessage);
        // then
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        Assertions.assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        Status lastStatus = statusList.get(statusList.size() - 1);
        Assertions.assertEquals(Status.ERROR, lastStatus.getLevel(), "The status level should be ERROR");
        Assertions.assertEquals(errorMessage, lastStatus.getMessage(), "The status message should be the empty string supplied");
    }

    /**
     * Verify that a {@code null} message does not cause a NullPointerException
     * and results in an ERROR status whose message is {@code null}.
     */
    @Test
    void addErrorWithNullMessageCreatesErrorStatus() {
        // given
        String errorMessage = null;
        // when
        recorder.addError(errorMessage);
        // then
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        Assertions.assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        Status lastStatus = statusList.get(statusList.size() - 1);
        Assertions.assertEquals(Status.ERROR, lastStatus.getLevel(), "The status level should be ERROR");
        Assertions.assertNull(lastStatus.getMessage(), "The status message should be null when a null message is supplied");
    }

    @Test
    void delegationWithNormalMessage() throws Exception {
        // arrange
        String msg = "Configuration file loaded successfully";
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        injectContextAwareImpl(recorder, mockImpl);
        // act
        recorder.addError(msg);
        // assert
        Mockito.verify(mockImpl, Mockito.times(1)).addError(msg);
    }

    @Test
    void delegationWithEmptyMessage() throws Exception {
        String msg = "";
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        injectContextAwareImpl(recorder, mockImpl);
        recorder.addError(msg);
        Mockito.verify(mockImpl, Mockito.times(1)).addError(msg);
    }

    @Test
    void delegationWithNullMessage() throws Exception {
        String msg = null;
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        injectContextAwareImpl(recorder, mockImpl);
        recorder.addError(msg);
        Mockito.verify(mockImpl, Mockito.times(1)).addError(Mockito.isNull());
    }

    @ParameterizedTest
    @MethodSource("edgeCaseMessages")
    void delegationWithEdgeCaseMessagesDoesNotMutateState(String msg) throws Exception {
        // arrange – mock impl and capture pre‑state
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        injectContextAwareImpl(recorder, mockImpl);
        int beforeSize = recorder.getSaxEventList().size();
        Locator beforeLocator = recorder.getLocator();
        // act
        recorder.addError(msg);
        // assert – delegation
        Mockito.verify(mockImpl, Mockito.times(1)).addError(msg);
        // assert – no side effects
        Assertions.assertEquals(beforeSize, recorder.getSaxEventList().size(), "saxEventList size must remain unchanged after addError");
        Assertions.assertSame(beforeLocator, recorder.getLocator(), "Locator reference must remain unchanged after addError");
    }

    @Test
    void whenContextAwareImplIsNull_NullPointerExceptionIsThrown() throws Exception {
        // arrange – force the internal field to null
        injectContextAwareImpl(recorder, null);
        // act & assert
        Assertions.assertThrows(NullPointerException.class, () -> recorder.addError("any message"), "Calling addError when contextAwareImpl is null should throw NPE");
    }

    @Test
    void whenContextAwareImplThrowsIllegalArgumentException_exceptionPropagates() throws Exception {
        // arrange – mock that throws for a specific message
        String trigger = "trigger";
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Mockito.doThrow(new IllegalArgumentException("illegal arg")).when(mockImpl).addError(trigger);
        injectContextAwareImpl(recorder, mockImpl);
        // act & assert
        Assertions.assertThrows(IllegalArgumentException.class, () -> recorder.addError(trigger), "IllegalArgumentException from ContextAwareImpl must propagate unchanged");
    }

    @Test
    void whenContextAwareImplThrowsNullPointerExceptionOnNullMessage_exceptionPropagates() throws Exception {
        // arrange – mock that throws NPE when argument is null
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Mockito.doThrow(new NullPointerException("null arg")).when(mockImpl).addError(Mockito.isNull());
        injectContextAwareImpl(recorder, mockImpl);
        // act & assert
        Assertions.assertThrows(NullPointerException.class, () -> recorder.addError(null), "NullPointerException from ContextAwareImpl for null message must propagate");
    }
}
