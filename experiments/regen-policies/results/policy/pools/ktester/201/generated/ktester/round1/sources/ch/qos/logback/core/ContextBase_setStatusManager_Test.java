package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.StatusManager;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ContextBase_setStatusManager_Test {

    private ContextBase context;

    @Mock
    private StatusManager mockStatusManager;

    /**
     * Simple concrete {@link StatusManager} that records whether it has been
     * invoked. It extends {@link BasicStatusManager} to avoid having to implement
     * all abstract methods.
     */
    static class RecordingStatusManager extends BasicStatusManager {

        private boolean called = false;

        void markCalled() {
            called = true;
        }

        boolean wasCalled() {
            return called;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that performs its own initialization.
        context = new ContextBase();
    }

    static List<Object[]> nullArgumentProvider() {
        return List.of(new Object[][] { { null, "null StatusManager not allowed" } });
    }

    @Test
    void setStatusManager_withNull_throwsIllegalArgumentException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> context.setStatusManager(null), "Expected setStatusManager(null) to throw, but it didn't");
        assertEquals("null StatusManager not allowed", thrown.getMessage(), "Exception message must match the specification exactly");
    }

    @Test
    void setStatusManager_withValidStatusManager_replacesExistingOne() {
        // The default StatusManager is a BasicStatusManager; we replace it with a mock.
        assertNotNull(context.getStatusManager(), "Default StatusManager should not be null");
        // Act
        context.setStatusManager(mockStatusManager);
        // Assert
        assertSame(mockStatusManager, context.getStatusManager(), "The StatusManager returned by getStatusManager() should be the one that was set");
    }

    @Test
    void setStatusManager_replaceExistingManager_successful() {
        StatusManager first = new BasicStatusManager();
        StatusManager second = new BasicStatusManager();
        context.setStatusManager(first);
        assertSame(first, context.getStatusManager(), "First manager should be stored after first set");
        context.setStatusManager(second);
        assertSame(second, context.getStatusManager(), "Second manager should replace the first one");
        assertNotSame(first, context.getStatusManager(), "The stored manager must be different from the first one");
    }

    @Test
    void setStatusManager_idempotentSameInstance_multipleCalls() {
        // Use the mock created by MockitoExtension
        context.setStatusManager(mockStatusManager);
        assertSame(mockStatusManager, context.getStatusManager(), "First set should store the mock");
        // Call again with the same reference – should be a no‑op but also legal
        context.setStatusManager(mockStatusManager);
        assertSame(mockStatusManager, context.getStatusManager(), "Second set with the same instance must keep the same reference");
    }

    @Test
    void setStatusManager_customImplementation_isStored() {
        RecordingStatusManager custom = new RecordingStatusManager();
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager(), "Custom RecordingStatusManager must be stored and returned");
    }

    @Test
    void setStatusManager_concurrentUpdates_doNotCorruptState() throws Exception {
        // Two distinct managers that will be set from separate threads
        StatusManager managerA = new BasicStatusManager();
        StatusManager managerB = new RecordingStatusManager();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable taskA = () -> {
            try {
                // wait for the signal to start simultaneously
                startLatch.await();
                context.setStatusManager(managerA);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable taskB = () -> {
            try {
                startLatch.await();
                context.setStatusManager(managerB);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(taskA);
        executor.submit(taskB);
        // Release both threads at the same time
        startLatch.countDown();
        // Wait for both threads to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        // The final manager must be either A or B – the method is not synchronized,
        // but it must not leave the field in a corrupted (null) state.
        StatusManager finalManager = context.getStatusManager();
        List<StatusManager> allowed = Arrays.asList(managerA, managerB);
        assertTrue(allowed.contains(finalManager), "Final StatusManager should be one of the two instances set concurrently");
        executor.shutdownNow();
    }

    @ParameterizedTest
    @MethodSource("nullArgumentProvider")
    void setStatusManager_nullArgument_parameterized(StatusManager arg, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> context.setStatusManager(arg));
        assertEquals(expectedMessage, ex.getMessage(), "Exception message must match the expected exact string");
    }
}