package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_getContext_Test {

    private TestResilientOutputStreamBase instance;

    @Mock
    private Context mockContext;

    @Mock
    private Context secondMockContext;

    /**
     * Concrete implementation of the abstract class under test.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test-output-stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // For the purpose of the test we simply return a fresh ByteArrayOutputStream.
            return new ByteArrayOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        instance = new TestResilientOutputStreamBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current test scenario.
        instance = null;
    }

    @Test
    @DisplayName("getContext() returns the Context that was set via setContext()")
    void getContextReturnsSetContext() {
        // given
        instance.setContext(mockContext);
        // when
        Context returned = instance.getContext();
        // then
        assertSame(mockContext, returned, "The Context returned by getContext() should be the same instance that was set.");
    }

    @Test
    @DisplayName("getContext() returns null when no Context has been set")
    void getContextReturnsNullWhenNotSet() {
        // given – no call to setContext()
        // when
        Context returned = instance.getContext();
        // then
        assertNull(returned, "When no Context has been set, getContext() should return null.");
    }

    @Test
    @DisplayName("getContext() reflects the latest Context after a second setContext() call")
    void getContextReflectsLatestAfterSecondSet() {
        // given
        instance.setContext(mockContext);
        // when we replace it
        instance.setContext(secondMockContext);
        // then
        assertSame(secondMockContext, instance.getContext(), "After a second setContext() call, getContext() must return the most recent Context.");
    }

    @Test
    @DisplayName("setContext(null) results in getContext() returning null")
    void setContextNullResultsInNull() {
        // given
        instance.setContext(null);
        // when
        Context returned = instance.getContext();
        // then
        assertNull(returned, "Calling setContext(null) should make getContext() return null.");
    }

    @Test
    @DisplayName("Calling setContext with the same instance does not change the stored reference")
    void setContextSameInstanceNoChange() {
        // given
        instance.setContext(mockContext);
        Context before = instance.getContext();
        // when
        // same reference again
        instance.setContext(mockContext);
        Context after = instance.getContext();
        // then
        assertSame(before, after, "Re‑setting the same Context instance should not alter the stored reference.");
    }

    @Test
    @DisplayName("A user‑defined Context implementation is stored and returned correctly")
    void customContextImplementationIsReturned() {
        // given – ContextBase is a concrete implementation of Context
        Context customContext = new ContextBase();
        // when
        instance.setContext(customContext);
        Context returned = instance.getContext();
        // then
        assertSame(customContext, returned, "The custom Context implementation should be returned unchanged.");
    }

    @Test
    @DisplayName("Concurrent setContext calls result in a non‑null Context and no exceptions")
    void concurrentSetContextDoesNotCorruptState() throws InterruptedException, ExecutionException {
        // given
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Void> task1 = () -> {
            // signal ready
            ready.countDown();
            // wait for the start signal
            start.await();
            instance.setContext(mockContext);
            return null;
        };
        Callable<Void> task2 = () -> {
            ready.countDown();
            start.await();
            instance.setContext(secondMockContext);
            return null;
        };
        // ensure both threads are ready before starting
        Future<Void> f1 = executor.submit(task1);
        Future<Void> f2 = executor.submit(task2);
        // both threads are waiting on start
        ready.await();
        // let them proceed
        start.countDown();
        // when – wait for both tasks to finish
        f1.get();
        f2.get();
        executor.shutdownNow();
        // then – getContext should be one of the two mocks and must not be null
        Context result = instance.getContext();
        assertNotNull(result, "After concurrent setContext calls, getContext() must not be null.");
        assertTrue(result == mockContext || result == secondMockContext, "The returned Context should be either of the two contexts supplied concurrently.");
    }
}
