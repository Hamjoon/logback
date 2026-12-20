package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.InOrder;
import org.junit.jupiter.api.extension.ExtendWith;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;
// corrected import
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addInfo_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

//     private StatusChecker statusChecker;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh Context, Recorder and StatusChecker for every test
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
//         statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the context does not leak state between tests
        context.stop();
    }

    private static Stream<Arguments> provideDelegationMessages() {
        return Stream.of(// regular non‑empty message
        Arguments.of("Standard informational message"), // empty string
        Arguments.of(""), // null (must be cast to Object to avoid varargs ambiguity)
        Arguments.of((Object) null), // whitespace only
        Arguments.of("   "), // control characters (newlines, carriage returns)
        Arguments.of("Line1\nLine2\r\nLine3"), // special punctuation characters
        Arguments.of("Special chars: !@#$%^&*()_+-=[]{}|;':,./<>?"), // Unicode characters, emoji, CJK
        Arguments.of("Unicode test: 測試, 🚀, 😊"), // format‑like pattern (no arguments)
        Arguments.of("%s %d %b"));
    }

    /**
     * Replaces the {@code contextAwareImpl} field of the given {@link SaxEventRecorder}
     * instance with the supplied object (mock, null, etc.).
     *
     * @param recorder the recorder whose field should be altered
     * @param impl     the new value for {@code contextAwareImpl}
     * @throws Exception if reflection fails
     */
    private static void injectContextAwareImpl(SaxEventRecorder recorder, Object impl) throws Exception {
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, impl);
    }

    @Test
    void addInfo_ShouldCreateInfoStatus() {
        // given
        String msg = "hello world";
        // when
        recorder.addInfo(msg);
        // then
        // the highest level status recorded in the context should be INFO
        assertEquals(Status.INFO, statusChecker.getHighestLevel(0), "Expected an INFO level status after addInfo");
        // the message of the recorded status should match the one we passed
        assertEquals(msg, statusChecker.getHighestMessage(0), "Expected the INFO status message to match the argument");
    }

    @Test
    void addInfo_MultipleCalls_ShouldAccumulateStatuses() {
        // given
        String first = "first message";
        String second = "second message";
        // when
        recorder.addInfo(first);
        recorder.addInfo(second);
        // then
        // Two INFO statuses should be present; the most recent one is the highest index
        assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        assertEquals(second, statusChecker.getHighestMessage(0));
        // Verify that the first message is also recorded (index 1)
        assertEquals(first, statusChecker.getMessage(1));
        assertEquals(Status.INFO, statusChecker.getLevel(1));
    }

    @Test
    void addInfo_NullMessage_ShouldNotThrowAndRecordNull() {
        // when
        recorder.addInfo(null);
        // then
        // Logback treats a null message as a literal "null" string in the status
        assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        assertEquals("null", statusChecker.getHighestMessage(0));
    }

    /* --------------------------------------------------------------
     *  Delegation tests – verify that the exact argument is passed to
     *  the internal ContextAwareImpl instance.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "addInfo delegates message: \"{0}\"")
//     @MethodSource("provideDelegationMessages")
//     void addInfo_DelegatesToContextAwareImpl(String msg) throws Exception {
//         // Arrange: replace the internal ContextAwareImpl with a Mockito mock
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectContextAwareImpl(recorder, mockImpl);
//         // Act
//         recorder.addInfo(msg);
//         // Assert: the mock received the same argument (including null)
//         verify(mockImpl, times(1)).addInfo(msg);
//     }

//     @Test
//     void addInfo_LongString_DelegatesWithoutTruncation() throws Exception {
//         // Arrange a 10 000‑character string
//         StringBuilder sb = new StringBuilder(10_000);
//         sb.append("a".repeat(10_000));
//         String longMsg = sb.toString();
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectContextAwareImpl(recorder, mockImpl);
//         // Act
//         recorder.addInfo(longMsg);
//         // Assert
//         verify(mockImpl, times(1)).addInfo(longMsg);
//     }

//     @Test
//     void addInfo_TwoConsecutiveCalls_PreservesOrder() throws Exception {
//         // Arrange a mock and inject it
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectContextAwareImpl(recorder, mockImpl);
//         // Act
//         recorder.addInfo("First message");
//         recorder.addInfo("Second message");
//         // Assert: verify order of invocations
//         InOrder inOrder = inOrder(mockImpl);
//         inOrder.verify(mockImpl).addInfo("First message");
//         inOrder.verify(mockImpl).addInfo("Second message");
//     }

    /* --------------------------------------------------------------
     *  Exception scenario tests
     * -------------------------------------------------------------- */
    @Test
    void addInfo_NullContextAwareImpl_ThrowsNullPointerException() throws Exception {
        // Force the internal field to null
        injectContextAwareImpl(recorder, null);
        // Expect NPE when delegating
        assertThrows(NullPointerException.class, () -> recorder.addInfo("test message"));
    }

//     @Test
//     void addInfo_ContextAwareImplThrowsException_PropagatesIt() throws Exception {
//         // Mock that throws IllegalStateException on any addInfo call
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         doThrow(new IllegalStateException("boom")).when(mockImpl).addInfo(anyString());
//         injectContextAwareImpl(recorder, mockImpl);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> recorder.addInfo("trigger exception"));
//         assertEquals("boom", ex.getMessage());
//     }
}