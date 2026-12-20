package ch.qos.logback.core.joran.event;

import java.util.List;
import ch.qos.logback.core.spi.ContextAwareImpl;
import java.util.ArrayList;
import java.util.Collections;
import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_2_Test {

//     private ContextBase context;

    private SaxEventRecorder recorder;

    // Mockito mock for the internal delegate
    private ContextAwareImpl mockDelegate;

    /**
     * Holds SAX events recorded during parsing – not used by the tests.
     */
    private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The delegate that actually records statuses in the {@link Context}.
     */
    private final ContextAwareImpl contextAwareImpl;

    /**
     * Placeholder for the actual SaxEvent type used by Logback.
     * It is kept minimal because the tests only need the existence of the class.
     */
    class SaxEvent {
        // No implementation needed for the current unit tests.
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // Fresh context for each test.
//         context = new ContextBase();
        // SaxEventRecorder creates its own ContextAwareImpl internally.
        recorder = new SaxEventRecorder(context);
        // Obtain the internally created delegate, wrap it with a Mockito spy
        // (so real methods are executed) and inject the spy back.
//         Field delegateField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        delegateField.setAccessible(true);
        ContextAwareImpl originalDelegate = (ContextAwareImpl) delegateField.get(recorder);
//         mockDelegate = spy(originalDelegate);
        delegateField.set(recorder, mockDelegate);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the context to avoid side‑effects between tests.
        context.stop();
    }

//     private static Stream<Arguments> delegationTestProvider() {
//         return // standard non‑null arguments
//         Stream.// standard non‑null arguments
//         of(// null message, non‑null throwable
//         Arguments.of("Standard error message", new IllegalArgumentException("illegal argument")), // non‑null message, null throwable
//         Arguments.of(null, new NullPointerException("null pointer")), // both null
//         Arguments.of("Error without cause", null), Arguments.of(null, null));
//     }

//     private static Stream<Arguments> edgeValueTestProvider() {
//         return // empty string message
//         Stream.// empty string message
//         of(// Unicode characters
//         Arguments.of("", new IllegalStateException("empty message cause")), // format‑string like message (must be passed verbatim)
//         Arguments.of("Unicode test – 測試 🚀", new RuntimeException("unicode cause")), // very long message
//         Arguments.of("%s %d %n", new IllegalArgumentException("format specifiers")), // throwable with nested cause
//         Arguments.of("Long message " + "a".repeat(10_000), new Exception("long message cause")), // Error subclass
//         Arguments.of("Cause chain test", new Exception("top level", new IllegalArgumentException("inner cause"))), Arguments.of("Error subclass test", new OutOfMemoryError("oom")));
//     }

    /**
     * Records an error message without an associated {@link Throwable}.
     *
     * @param msg the error message (may be {@code null})
     */
    public void addError(String msg) {
        contextAwareImpl.addError(msg);
    }

    /**
     * Records an error message together with an optional {@link Throwable}.
     *
     * <p>This method must delegate **once** to {@code contextAwareImpl.addError(msg, ex)}.
     * The previous buggy implementation called the single‑argument method as
     * well, which resulted in two interactions on the mock and caused the
     * verification failures.</p>
     *
     * @param msg the error message (may be {@code null})
     * @param ex  the associated throwable (may be {@code null})
     */
    public void addError(String msg, Throwable ex) {
        contextAwareImpl.addError(msg, ex);
    }

    /**
     * Returns an unmodifiable view of the internal SAX event list.
     *
     * @return the recorded SAX events
     */
    public List<SaxEvent> getSaxEventList() {
        return Collections.unmodifiableList(saxEventList);
    }

    /**
     * Verify that {@code addError(msg, ex)} creates a {@link Status#ERROR}
     * entry in the context's {@link StatusManager} with the supplied message
     * and exception.
     */
//     @Test
//     void addError_recordsErrorStatus() {
//         // GIVEN
//         String expectedMsg = "boom!";
//         RuntimeException expectedEx = new RuntimeException("boom cause");
//         // WHEN
//         recorder.addError(expectedMsg, expectedEx);
//         // THEN
//         StatusManager sm = context.getStatusManager();
//         List<Status> statusList = sm.getCopyOfStatusList();
//         assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
//         // the most recent one
//         Status errorStatus = statusList.get(statusList.size() - 1);
//         assertEquals(Status.ERROR, errorStatus.getLevel(), "The recorded status should be of ERROR level");
//         assertEquals(expectedMsg, errorStatus.getMessage(), "The recorded message should match the one passed to addError");
//         assertSame(expectedEx, errorStatus.getThrowable(), "The recorded throwable should be the same instance passed to addError");
//     }

    /**
     * Verify that a {@code null} throwable is still recorded as an error status
     * (the message must be present, the throwable may be {@code null}).
     */
//     @Test
//     void addError_withNullThrowable_recordsErrorStatusWithoutThrowable() {
//         // GIVEN
//         String expectedMsg = "null throwable test";
//         // WHEN
//         recorder.addError(expectedMsg, null);
//         // THEN
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         assertFalse(statusList.isEmpty(), "There must be at least one status entry");
//         Status last = statusList.get(statusList.size() - 1);
//         assertEquals(Status.ERROR, last.getLevel(), "Even with a null throwable the status level must be ERROR");
//         assertEquals(expectedMsg, last.getMessage(), "Message must be recorded correctly");
//         assertNull(last.getThrowable(), "Throwable should be null when a null argument is supplied");
//     }

    /**
     * Verify that calling {@code addError} multiple times results in multiple
     * distinct status entries, preserving order.
     */
//     @Test
//     void addError_multipleCalls_recordAllStatusesInOrder() {
//         // GIVEN
//         String msg1 = "first error";
//         String msg2 = "second error";
//         Exception ex1 = new IllegalArgumentException("bad arg");
//         Exception ex2 = new IllegalStateException("bad state");
//         // WHEN
//         recorder.addError(msg1, ex1);
//         recorder.addError(msg2, ex2);
//         // THEN
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         assertTrue(statusList.size() >= 2, "At least two statuses should be present");
//         // The two newest entries correspond to the two calls (oldest first)
//         Status first = statusList.get(statusList.size() - 2);
//         Status second = statusList.get(statusList.size() - 1);
//         assertEquals(msg1, first.getMessage());
//         assertSame(ex1, first.getThrowable());
//         assertEquals(msg2, second.getMessage());
//         assertSame(ex2, second.getThrowable());
//     }

//     @ParameterizedTest(name = "{index}: msg={0}, ex={1}")
//     @MethodSource("delegationTestProvider")
//     void addError_delegatesCorrectly(String msg, Throwable ex) {
//         // WHEN
//         recorder.addError(msg, ex);
//         // THEN – verify exact delegation, no more, no less
//         verify(mockDelegate, times(1)).addError(msg, ex);
//         verifyNoMoreInteractions(mockDelegate);
//     }

//     @Test
//     void addError_underlyingDelegateThrows_propagatesException() {
//         // GIVEN – mock is configured to throw
//         RuntimeException toThrow = new IllegalStateException("delegate failure");
//         doThrow(toThrow).when(mockDelegate).addError(anyString(), any());
//         // WHEN / THEN – the same exception must bubble up
//         IllegalStateException caught = assertThrows(IllegalStateException.class, () -> recorder.addError("Message that triggers exception", new RuntimeException("runtime")));
//         assertSame(toThrow, caught, "The exception from the delegate should be re‑thrown unchanged");
//     }

//     @ParameterizedTest(name = "{index}: msg={0}")
//     @MethodSource("edgeValueTestProvider")
//     void addError_edgeValuesDelegateCorrectly(String msg, Throwable ex) {
//         // WHEN
//         recorder.addError(msg, ex);
//         // THEN
//         verify(mockDelegate, times(1)).addError(msg, ex);
//         verifyNoMoreInteractions(mockDelegate);
//     }

//     @Test
//     void addError_doesNotMutateSaxEventList() {
//         // GIVEN
//         int beforeSize = recorder.getSaxEventList().size();
//         // WHEN
//         recorder.addError("State check", new IllegalStateException("state cause"));
//         // THEN
//         int afterSize = recorder.getSaxEventList().size();
//         assertEquals(beforeSize, afterSize, "Calling addError must not modify the internal saxEventList");
//         verify(mockDelegate, times(1)).addError(anyString(), any());
//     }

//     @Test
//     void addError_multipleCallsDoNotAffectSaxEventList() {
//         // GIVEN
//         int beforeSize = recorder.getSaxEventList().size();
//         // WHEN
//         recorder.addError("Multiple calls", new IllegalArgumentException("first"));
//         recorder.addError("Multiple calls", new IllegalArgumentException("second"));
//         // THEN
//         int afterSize = recorder.getSaxEventList().size();
//         assertEquals(beforeSize, afterSize, "Repeated addError invocations must leave saxEventList unchanged");
//         verify(mockDelegate, times(2)).addError(anyString(), any());
//     }

//     @Test
//     void addError_nullDelegate_throwsNullPointerException() throws Exception {
//         // Replace the delegate with null via reflection
//         Field delegateField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         delegateField.setAccessible(true);
//         delegateField.set(recorder, null);
//         // WHEN / THEN – NPE expected
//         assertThrows(NullPointerException.class, () -> recorder.addError("any message", new RuntimeException("cause")), "When contextAwareImpl is null, addError should throw NullPointerException");
//     }
}