package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class TimestampModelHandler_getSupportedModelClass_Test {

    /**
     * The handler under test.
     */
    private TimestampModelHandler handler;

    /**
     * Mocked Logback context – required by the handler constructor.
     */
    @Mock
    private Context mockContext;

    /**
     * A tiny concrete subclass that simply forwards the protected
     * {@code getSupportedModelClass()} method so the test can call it
     * without using reflection.
     */
    private static class TestableTimestampModelHandler extends TimestampModelHandler {

        TestableTimestampModelHandler(Context context) {
            super(context);
        }

        /**
         * Public wrapper for the protected method in the superclass.
         */
        public Class<TimestampModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a small concrete subclass that exposes the protected method.
        handler = new TestableTimestampModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsTimestampModelClass() {
        // WHEN
        Class<TimestampModel> result = ((TestableTimestampModelHandler) handler).exposeGetSupportedModelClass();
        // THEN
        assertEquals(TimestampModel.class, result, "The handler should report TimestampModel as the supported model class.");
    }

    @Test
    void getSupportedModelClass_isAssignableToModel() {
        // WHEN
        Class<TimestampModel> result = ((TestableTimestampModelHandler) handler).exposeGetSupportedModelClass();
        // THEN
        assertTrue(Model.class.isAssignableFrom(result), "TimestampModel must implement/extend Model.");
    }

    @Test
    void getSupportedModelClass_isIdempotent() {
        // WHEN: invoke the method twice on the same instance
        Class<TimestampModel> first = ((TestableTimestampModelHandler) handler).exposeGetSupportedModelClass();
        Class<TimestampModel> second = ((TestableTimestampModelHandler) handler).exposeGetSupportedModelClass();
        // THEN: both references must be the exact same object
        assertSame(first, second, "Consecutive calls should return the identical Class object.");
    }

    @Test
    void getSupportedModelClass_threadSafety() throws InterruptedException, ExecutionException {
        // GIVEN: a pool of threads that will concurrently call the method
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Class<TimestampModel>>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                // Wait until all threads are ready to start together
                startLatch.await();
                // Call the method under test
                return ((TestableTimestampModelHandler) handler).exposeGetSupportedModelClass();
            }));
        }
        // Release all threads at once
        startLatch.countDown();
        // Collect results
        List<Class<TimestampModel>> results = Collections.synchronizedList(new ArrayList<>());
        for (Future<Class<TimestampModel>> f : futures) {
            // propagate any exception
            results.add(f.get());
        }
        // Shutdown executor
        executor.shutdownNow();
        // THEN: every returned Class reference must be the same as the first one
        Class<TimestampModel> reference = results.get(0);
        for (Class<TimestampModel> cls : results) {
            assertSame(reference, cls, "All threads must receive the identical Class instance.");
        }
    }
}
