package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addInfo_2_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

//     private StatusChecker statusChecker;

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh Context and recorder for each test
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear any statuses that might have been added during the test
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
    }

    private static Stream<Arguments> provideDelegationCases() {
        return Stream.of(// normal non‑null parameters
        Arguments.of("Normal operation message", new IllegalArgumentException("illegal"), "normal non‑null message and throwable", false), // null throwable
        Arguments.of("Message with null throwable", null, "null throwable is passed through", false), // null message
        Arguments.of(null, new RuntimeException("runtime"), "null message is forwarded", false), // both null
        Arguments.of(null, null, "both parameters null", false), // mock throws RuntimeException
        Arguments.of("Message causing ContextAwareImpl to throw", new java.io.IOException("io error"), "ContextAwareImpl throws RuntimeException", true));
    }

    private static Stream<Arguments> provideSideEffectCases() {
        return Stream.of(Arguments.of("", new IllegalStateException("empty message"), "empty string message with exception"), Arguments.of("Message with newline\ncharacter", null, "message containing newline, null throwable"), Arguments.of("Long message " + "x".repeat(5000), new RuntimeException("big message"), "very long message with exception"), Arguments.of("Message with cause chain", new Exception("top", new IllegalArgumentException("cause")), "exception with cause chain"));
    }

    /* --------------------------------------------------------------
     *  Helper – inject (or clear) the private final field
     *  {@code contextAwareImpl} using reflection.
     * -------------------------------------------------------------- */
    private static void injectContextAwareImpl(SaxEventRecorder target, ContextAwareImpl impl) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(target, impl);
    }

    /**
     * Verify that {@code SaxEventRecorder.addInfo(String, Throwable)} forwards the
     * call to the underlying {@code ContextAwareImpl} which, in turn, adds an
     * {@link Status#INFO} entry to the {@link StatusManager} of the supplied
     * {@link ContextBase}.  The test also checks that the supplied throwable is
     * attached to the created status.
     */
    @Test
    void addInfo_WithMessageAndThrowable_AddsInfoStatus() {
        // GIVEN
        String expectedMessage = "test info message";
        Throwable expectedThrowable = new IllegalArgumentException("boom");
        // WHEN
        recorder.addInfo(expectedMessage, expectedThrowable);
        // THEN
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statusList.isEmpty(), "There should be at least one status");
        Status latestStatus = statusList.get(0);
        assertEquals(Status.INFO, latestStatus.getLevel(), "The highest status level should be INFO after addInfo");
        assertNotNull(latestStatus.getMessage(), "Status message should not be null");
        assertTrue(latestStatus.getMessage().contains(expectedMessage), "Status message should contain the original message");
        assertSame(expectedThrowable, latestStatus.getThrowable(), "The throwable stored in the status should be the one supplied to addInfo");
    }

    /* --------------------------------------------------------------
     *  Delegation tests – verify that the call is forwarded unchanged
     *  to the internal ContextAwareImpl (mocked) and that exceptions
     *  propagate correctly.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideDelegationCases")
//     void addInfo_DelegatesToContextAwareImpl(String msg, Throwable ex, String description, boolean expectException) throws Exception {
//         // GIVEN – a fresh recorder with a mocked ContextAwareImpl
//         SaxEventRecorder rec = new SaxEventRecorder(context);
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectContextAwareImpl(rec, mockImpl);
//         if (expectException) {
//             // make the mock throw a RuntimeException when addInfo is called
//             doThrow(new RuntimeException("mock failure")).when(mockImpl).addInfo(anyString(), any(Throwable.class));
//         }
//         // WHEN / THEN
//         if (expectException) {
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> rec.addInfo(msg, ex), "Expected RuntimeException to be propagated");
//             assertEquals("mock failure", thrown.getMessage());
//             // verify that the mock was indeed invoked
//             verify(mockImpl, times(1)).addInfo(msg, ex);
//         } else {
//             rec.addInfo(msg, ex);
//             // verify delegation – exactly one call with the same arguments
//             verify(mockImpl, times(1)).addInfo(msg, ex);
//         }
//         // the internal saxEventList must stay unchanged (size 0)
//         assertEquals(0, rec.getSaxEventList().size(), "addInfo must not modify the internal saxEventList");
//     }

    /* --------------------------------------------------------------
     *  Side‑effect / multiple‑call tests – ensure that the internal
     *  event list is never altered and that repeated/parallel calls
     *  are correctly delegated.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSideEffectCases")
    void addInfo_DoesNotAffectEventList(String msg, Throwable ex, String description) {
        // GIVEN – use the real recorder (no mocking)
        int beforeSize = recorder.getSaxEventList().size();
        // WHEN
        recorder.addInfo(msg, ex);
        // THEN
        assertEquals(beforeSize, recorder.getSaxEventList().size(), "addInfo must not change the size of saxEventList");
    }

//     @Test
//     void addInfo_MultipleSequentialCalls_DelegatedEachTime() {
//         // GIVEN – mock ContextAwareImpl
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectContextAwareImpl(recorder, mockImpl);
//         // first call
//         recorder.addInfo("First call", new java.io.IOException("first"));
//         // second call
//         recorder.addInfo("Second call", new NullPointerException("second"));
//         // VERIFY – two distinct invocations
//         verify(mockImpl, times(1)).addInfo("First call", new java.io.IOException("first"));
//         verify(mockImpl, times(1)).addInfo("Second call", new NullPointerException("second"));
//         verify(mockImpl, times(2)).addInfo(anyString(), any(Throwable.class));
//         // internal list unchanged
//         assertEquals(0, recorder.getSaxEventList().size(), "Multiple addInfo calls must not modify saxEventList");
//     }

//     @Test
//     void addInfo_ConcurrentCalls_ThreadSafeDelegation() throws Exception {
//         // GIVEN – mock ContextAwareImpl
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectContextAwareImpl(recorder, mockImpl);
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         Runnable task1 = () -> {
//             try {
//                 startLatch.await();
//                 recorder.addInfo("Concurrent call 1", new IllegalArgumentException("c1"));
//             } catch (InterruptedException ignored) {
//             }
//         };
//         Runnable task2 = () -> {
//             try {
//                 startLatch.await();
//                 recorder.addInfo("Concurrent call 2", new IllegalArgumentException("c2"));
//             } catch (InterruptedException ignored) {
//             }
//         };
//         Future<?> f1 = executor.submit(task1);
//         Future<?> f2 = executor.submit(task2);
//         // release both threads simultaneously
//         startLatch.countDown();
//         // wait for completion
//         f1.get(2, TimeUnit.SECONDS);
//         f2.get(2, TimeUnit.SECONDS);
//         executor.shutdownNow();
//         // VERIFY – each call was delegated exactly once
//         verify(mockImpl, times(1)).addInfo("Concurrent call 1", new IllegalArgumentException("c1"));
//         verify(mockImpl, times(1)).addInfo("Concurrent call 2", new IllegalArgumentException("c2"));
//         verify(mockImpl, times(2)).addInfo(anyString(), any(Throwable.class));
//         // internal list unchanged
//         assertEquals(0, recorder.getSaxEventList().size(), "Concurrent addInfo calls must not modify saxEventList");
//     }

    /* --------------------------------------------------------------
     *  Null internal ContextAwareImpl – the method should throw NPE.
     * -------------------------------------------------------------- */
    @Test
    void addInfo_NullContextAwareImpl_ThrowsNullPointerException() throws Exception {
        // GIVEN – force the internal field to null via reflection
        injectContextAwareImpl(recorder, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> recorder.addInfo("any message", new Exception("test")), "When contextAwareImpl is null, addInfo must throw NullPointerException");
    }
}