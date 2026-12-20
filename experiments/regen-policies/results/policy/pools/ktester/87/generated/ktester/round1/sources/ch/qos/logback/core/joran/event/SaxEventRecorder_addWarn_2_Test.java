package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addWarn_2_Test {

    private Context context;

//     private StatusChecker statusChecker;

    private SaxEventRecorder recorder;

    /**
     * Simple replacement for the missing {@code StatusChecker} test utility.
     */
    private static final class SimpleStatusChecker {

        private final Context context;

        SimpleStatusChecker(Context context) {
            this.context = context;
        }

        /**
         * Returns the highest status level found in the context's {@link StatusManager}.
         */
        int getHighestLevel(int defaultLevel) {
            StatusManager sm = context.getStatusManager();
            if (sm == null) {
                return defaultLevel;
            }
            int max = defaultLevel;
            for (Status s : sm.getCopyOfStatusList()) {
                if (s.getLevel() > max) {
                    max = s.getLevel();
                }
            }
            return max;
        }

        /**
         * Returns a copy of the status list from the context's {@link StatusManager}.
         */
        List<Status> getStatusList() {
            StatusManager sm = context.getStatusManager();
            return (sm == null) ? List.of() : sm.getCopyOfStatusList();
        }
    }

    /* --------------------------------------------------------------------- */
    private static class MyCustomException extends RuntimeException {

        MyCustomException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test so that status messages do not leak between tests
        context = new ContextBase();
        statusChecker = new SimpleStatusChecker(context);
        // the real constructor creates a ContextAwareImpl internally – we keep it for the
        // tests that rely on the real Context (status‑checking tests).  For tests that need a mock
        // we will replace the field via reflection.
        recorder = new SaxEventRecorder(context);
    }

    /* --------------------------------------------------------------------- */
    private void injectMockContextAwareImpl(ContextAwareImpl mock) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, mock);
    }

    private static Stream<Arguments> delegationTestProvider() {
        return Stream.of(Arguments.of("Test warning message", new IllegalArgumentException("illegal arg")), Arguments.of("Only message", null), Arguments.of(null, new NullPointerException()), Arguments.of(null, null));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        String longMessage = String.join("", java.util.Collections.nCopies(1000, "a"));
        return Stream.of(// empty string
        Arguments.of("", new IllegalStateException("illegal state")), // whitespace only
        Arguments.of("   \t\n", null), // very long message
        Arguments.of(longMessage, null), // null message + checked exception
        Arguments.of(null, new java.io.IOException("IO failure")));
    }

    private static Stream<Arguments> nullImplProvider() {
        return Stream.of(Arguments.of("some message", new IllegalArgumentException("bad arg")), Arguments.of(null, null));
    }

    @Test
    void addWarn_withThrowable_delegatesToContext() {
        String msg = "something went wrong";
        Throwable t = new IllegalArgumentException("illegal argument");
        recorder.addWarn(msg, t);
        // The ContextAwareImpl inside SaxEventRecorder should have added a WARN status
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "The highest status level should be WARN after addWarn is called");
        // Verify that a status containing the supplied message and throwable is present
        assertTrue(statusChecker.getStatusList().stream().anyMatch(s -> s.getMessage().contains(msg) && s.getThrowable() == t), "A WARN status containing the supplied message and throwable should be present");
    }

    @Test
    void addWarn_withNullThrowable_delegatesToContext() {
        String msg = "warning without exception";
        recorder.addWarn(msg, null);
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "The highest status level should be WARN even when throwable is null");
        assertTrue(statusChecker.getStatusList().stream().anyMatch(s -> s.getMessage().contains(msg) && s.getThrowable() == null), "A WARN status containing the supplied message and a null throwable should be present");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("delegationTestProvider")
    void addWarn_delegatesToContextAwareImpl(String msg, Throwable ex) throws Exception {
        // arrange
        ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
        injectMockContextAwareImpl(mockImpl);
        // act
        recorder.addWarn(msg, ex);
        // assert – the mock must receive exactly one call with the same arguments
        verify(mockImpl, times(1)).addWarn(msg, ex);
        verifyNoMoreInteractions(mockImpl);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("edgeCaseProvider")
    void addWarn_edgeCases(String msg, Throwable ex) throws Exception {
        ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
        injectMockContextAwareImpl(mockImpl);
        recorder.addWarn(msg, ex);
        verify(mockImpl, times(1)).addWarn(msg, ex);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_doesNotAlterInternalState() {
        // this test uses the real ContextAwareImpl (no mocking) to keep the recorder in its
        // natural state; we only verify that the saxEventList stays empty.
        assertTrue(recorder.getSaxEventList().isEmpty(), "Pre‑condition: saxEventList must be empty before the call");
        recorder.addWarn("Side‑test", null);
        assertTrue(recorder.getSaxEventList().isEmpty(), "Calling addWarn must not modify saxEventList");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_forwardsExactThrowableInstance() throws Exception {
        MyCustomException custom = new MyCustomException("custom");
        ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
        injectMockContextAwareImpl(mockImpl);
        recorder.addWarn("Identity test", custom);
        // verify that the same instance (==) is used
        verify(mockImpl).addWarn(eq("Identity test"), same(custom));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("nullImplProvider")
    void addWarn_nullContextAwareImpl_throwsNPE(String msg, Throwable ex) throws Exception {
        // make the internal field null
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, null);
        assertThrows(NullPointerException.class, () -> recorder.addWarn(msg, ex), "When contextAwareImpl is null a NullPointerException must be thrown");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_underlyingIllegalArgumentException_propagates() throws Exception {
        ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
        doThrow(new IllegalArgumentException("triggered")).when(mockImpl).addWarn(anyString(), any());
        injectMockContextAwareImpl(mockImpl);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> recorder.addWarn("trigger IllegalArgumentException", new RuntimeException("cause")), "IllegalArgumentException from the delegate must propagate");
        assertEquals("triggered", thrown.getMessage());
    }

    @Test
    void addWarn_underlyingAssertionError_propagates() throws Exception {
        ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
        doThrow(new AssertionError("assertion failed")).when(mockImpl).addWarn(anyString(), any());
        injectMockContextAwareImpl(mockImpl);
        AssertionError thrown = assertThrows(AssertionError.class, () -> recorder.addWarn("trigger AssertionError", null), "AssertionError from the delegate must propagate");
        assertEquals("assertion failed", thrown.getMessage());
    }
}