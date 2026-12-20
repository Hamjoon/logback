package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addStatus_Test {

    /**
     * The Logback context used by the recorder.
     */
    private ContextBase context;

    /**
     * The recorder under test.
     */
    private SaxEventRecorder recorder;

    /**
     * The private {@code ContextAwareImpl} field of {@link SaxEventRecorder}.
     */
    private Field contextAwareImplField;

    /**
     * Helper concrete status class used for the custom‑status tests.
     */
    private static class CustomStatus extends StatusBase {

        CustomStatus(String msg, int level, Object origin) {
//             super(msg, level, origin);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh context guarantees an empty StatusManager for each test.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        // Obtain the private final field once – we will reuse it in several tests.
        contextAwareImplField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        contextAwareImplField.setAccessible(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the context to avoid cross‑test contamination.
        context.stop();
    }

    /**
     * Verify that {@link SaxEventRecorder#addStatus(Status)} forwards the call to the
     * underlying {@link ch.qos.logback.core.spi.ContextAwareImpl}. The forwarding is
     * observable through the {@link ch.qos.logback.core.status.StatusManager} attached
     * to the {@link ContextBase}.
     */
//     @Test
//     void addStatus_delegatesToContext() {
//         // GIVEN – a mock status object
//         Status mockStatus = mock(Status.class);
//         // WHEN – the recorder receives the status
//         recorder.addStatus(mockStatus);
//         // THEN – the status manager of the context must contain the same instance
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         assertTrue(statusList.contains(mockStatus), "The status manager should contain the status that was added via SaxEventRecorder");
//     }

    /**
     * The same delegation works with a concrete {@code InfoStatus} instance.
     * This also checks that the status level is preserved.
     */
    @Test
    void addStatus_withConcreteStatus_isRecorded() {
        // GIVEN – a concrete InfoStatus (level INFO)
        Status infoStatus = new InfoStatus("test info", recorder);
        // WHEN
        recorder.addStatus(infoStatus);
        // THEN – the status manager should hold the InfoStatus and its level should be INFO
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been recorded");
        assertSame(infoStatus, statusList.get(0), "The recorded status must be the one that was added");
        assertEquals(Status.INFO, statusList.get(0).getLevel(), "The recorded status must retain its original level (INFO)");
    }

//     @Test
//     void addStatus_nullStatus_isForwardedWithoutException() throws Exception {
//         // Replace the real ContextAwareImpl with a Mockito mock.
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         contextAwareImplField.set(recorder, mockImpl);
//         // WHEN – null is passed
//         assertDoesNotThrow(() -> recorder.addStatus(null), "addStatus(null) should not throw");
//         // THEN – the mock must have received exactly one call with null.
//         verify(mockImpl, times(1)).addStatus(null);
//     }

//     @Test
//     void addStatus_multipleCalls_preservesOrder() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         contextAwareImplField.set(recorder, mockImpl);
//         Status first = new ch.qos.logback.core.status.WarnStatus("first", recorder);
//         Status second = new ch.qos.logback.core.status.ErrorStatus("second", recorder);
//         recorder.addStatus(first);
//         recorder.addStatus(second);
//         InOrder inOrder = inOrder(mockImpl);
//         inOrder.verify(mockImpl).addStatus(first);
//         inOrder.verify(mockImpl).addStatus(second);
//     }

//     @Test
//     void addStatus_customAnonymousStatus_isDelegated() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         contextAwareImplField.set(recorder, mockImpl);
//         Status custom = new CustomStatus("custom", StatusBase.INFO, recorder);
//         recorder.addStatus(custom);
//         verify(mockImpl, times(1)).addStatus(custom);
//     }

//     @Test
//     void addStatus_statusWithNullMessage_isDelegated() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         contextAwareImplField.set(recorder, mockImpl);
//         // Message is null – allowed by StatusBase constructor.
//         Status nullMsgStatus = new CustomStatus(null, StatusBase.WARN, recorder);
//         recorder.addStatus(nullMsgStatus);
//         verify(mockImpl, times(1)).addStatus(nullMsgStatus);
//     }

//     @Test
//     void addStatus_emptyMessage_isDelegated() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         contextAwareImplField.set(recorder, mockImpl);
//         Status emptyMsg = new InfoStatus("", recorder);
//         recorder.addStatus(emptyMsg);
//         verify(mockImpl, times(1)).addStatus(emptyMsg);
//     }

//     @Test
//     void addStatus_runtimeException_isPropagated() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         doThrow(new RuntimeException("boom")).when(mockImpl).addStatus(any());
//         contextAwareImplField.set(recorder, mockImpl);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> recorder.addStatus(new InfoStatus("boom", recorder)));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void addStatus_assertionError_isPropagated() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         doThrow(new AssertionError("assert error")).when(mockImpl).addStatus(any());
//         contextAwareImplField.set(recorder, mockImpl);
//         AssertionError err = assertThrows(AssertionError.class, () -> recorder.addStatus(new ch.qos.logback.core.status.WarnStatus("errorTest", recorder)));
//         assertEquals("assert error", err.getMessage());
//     }

//     @Test
//     void addStatus_illegalArgumentException_isPropagated() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         doThrow(new IllegalArgumentException("illegal")).when(mockImpl).addStatus(any());
//         contextAwareImplField.set(recorder, mockImpl);
//         IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> recorder.addStatus(new ch.qos.logback.core.status.ErrorStatus("illegal", recorder)));
//         assertEquals("illegal", iae.getMessage());
//     }

    @Test
    void addStatus_nullContextAwareImpl_throwsNPE() throws Exception {
        // Force the private field to null via reflection.
        contextAwareImplField.set(recorder, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> recorder.addStatus(new InfoStatus("test", recorder)));
        // Message is not defined by the JDK; we only assert the type.
    }

//     @Test
//     void addStatus_concurrentCalls_allInvoked() throws Exception {
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         contextAwareImplField.set(recorder, mockImpl);
//         ExecutorService executor = Executors.newFixedThreadPool(3);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(3);
//         Runnable task = () -> {
//             try {
//                 // wait for the go‑signal
//                 startLatch.await();
//                 recorder.addStatus(new InfoStatus(Thread.currentThread().getName(), recorder));
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         // launch three threads
//         executor.submit(task);
//         executor.submit(task);
//         executor.submit(task);
//         // release all threads simultaneously
//         startLatch.countDown();
//         // wait for completion
//         doneLatch.await();
//         // Verify that addStatus was called three times (order across threads is not guaranteed)
//         verify(mockImpl, times(3)).addStatus(any(Status.class));
//         executor.shutdownNow();
//     }
}