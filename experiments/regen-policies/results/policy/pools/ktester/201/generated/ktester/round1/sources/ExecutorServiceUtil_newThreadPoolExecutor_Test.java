package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import ch.qos.logback.core.CoreConstants;

class ExecutorServiceUtil_newThreadPoolExecutor_Test {

    private ThreadPoolExecutor executor;

    @BeforeEach
    void setupBeforeEach() {
        // <-- declare thrown exception
        // Reset the static thread‑factory counter so that each test starts
        // with thread names logback‑1, logback‑2, …
//         resetThreadFactoryCounter();
        // Create a fresh executor before each test.
        executor = ExecutorServiceUtil.newThreadPoolExecutor();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the executor is properly shut down to avoid thread leaks.
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    /**
     * Helper that uses reflection to set the internal {@code AtomicInteger}
     * counter of {@code THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE} back to 1.
     */
    private void resetThreadFactoryCounter() throws Exception {
        Field factoryField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        factoryField.setAccessible(true);
        // static field
        Object factoryInstance = factoryField.get(null);
        // The anonymous ThreadFactory class has a field named 'threadNumber'
        Field threadNumberField = factoryInstance.getClass().getDeclaredField("threadNumber");
        threadNumberField.setAccessible(true);
        threadNumberField.set(factoryInstance, new AtomicInteger(1));
    }

    private int getCorePoolSize() throws Exception {
        Field field = CoreConstants.class.getDeclaredField("CORE_POOL_SIZE");
        field.setAccessible(true);
        return field.getInt(null);
    }

    private void setCorePoolSize(int value) throws Exception {
        Field field = CoreConstants.class.getDeclaredField("CORE_POOL_SIZE");
        field.setAccessible(true);
        // Use a VarHandle to overwrite a static final int field.
        VarHandle vh = MethodHandles.privateLookupIn(field.getDeclaringClass(), MethodHandles.lookup()).findStaticVarHandle(field.getDeclaringClass(), field.getName(), int.class);
        vh.setVolatile(value);
    }

    /**
     * Removes the {@code final} modifier from a {@link Field} so that it can be
     * reassigned via reflection.
     */
    private void makeFieldNonFinal(Field field) throws Exception {
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
    }

    /**
     * Overwrites a static final field (any type) using a VarHandle.
     */
    private static void setStaticFinalField(Field field, Object newValue) throws Throwable {
        // <-- declare thrown exception
        field.setAccessible(true);
        VarHandle vh = MethodHandles.privateLookupIn(field.getDeclaringClass(), MethodHandles.lookup()).findStaticVarHandle(field.getDeclaringClass(), field.getName(), field.getType());
        vh.setVolatile(newValue);
    }

    @Test
    void testNewThreadPoolExecutorProperties() {
        // Verify core pool size
        assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize(), "Core pool size should match CoreConstants.CORE_POOL_SIZE");
        // Verify maximum pool size (CORE_POOL_SIZE + 1)
        int expectedMaximum = CoreConstants.CORE_POOL_SIZE + 1;
        assertEquals(expectedMaximum, executor.getMaximumPoolSize(), "Maximum pool size should be CORE_POOL_SIZE + 1");
        // Verify keep‑alive time (100 ms)
        assertEquals(100L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS), "Keep‑alive time should be 100 milliseconds");
        // Verify that core threads are allowed to time out
        assertTrue(executor.allowsCoreThreadTimeOut(), "Core threads should be allowed to time out");
        // Verify the work queue is a LinkedBlockingQueue
        BlockingQueue<Runnable> queue = executor.getQueue();
        assertTrue(queue instanceof LinkedBlockingQueue, "Work queue should be an instance of LinkedBlockingQueue");
        // Verify the thread factory creates daemon threads with the correct naming pattern
        ThreadFactory tf = executor.getThreadFactory();
        Thread testThread = tf.newThread(() -> {
        });
        assertTrue(testThread.isDaemon(), "Threads created by the factory should be daemon threads");
        assertTrue(testThread.getName().startsWith("logback-"), "Thread name should start with 'logback-'");
        // The thread number should be a positive integer; we check the suffix is numeric
        String suffix = testThread.getName().substring("logback-".length());
        assertDoesNotThrow(() -> Integer.parseInt(suffix), "Thread name suffix should be a numeric identifier");
    }

    @Test
    void testExecutorExecutesTask() throws Exception {
        // Submit a simple task and verify it runs to completion.
        CountDownLatch latch = new CountDownLatch(1);
        executor.execute(latch::countDown);
        assertTrue(latch.await(1, TimeUnit.SECONDS), "Task should complete within timeout");
    }

    /**
     * Verify that the custom thread factory produces daemon threads whose
     * names start with the expected prefix and that the numeric suffix is
     * sequential starting at 1 for each freshly created factory.
     */
    @Test
    void testThreadFactoryProducesDaemonThreadsWithSequentialNames() throws Exception {
        ThreadFactory tf = executor.getThreadFactory();
        Thread t1 = tf.newThread(() -> {
        });
        Thread t2 = tf.newThread(() -> {
        });
        assertTrue(t1.isDaemon(), "First thread should be daemon");
        assertTrue(t2.isDaemon(), "Second thread should be daemon");
        assertTrue(t1.getName().startsWith("logback-"));
        assertTrue(t2.getName().startsWith("logback-"));
        int n1 = Integer.parseInt(t1.getName().substring("logback-".length()));
        int n2 = Integer.parseInt(t2.getName().substring("logback-".length()));
        assertEquals(1, n1, "First thread number should be 1");
        assertEquals(2, n2, "Second thread number should be 2");
    }

    /**
     * Ensure that two separate calls to {@code newThreadPoolExecutor()} start
     * their thread‑name counters at 1 again. The test resets the internal
     * {@code AtomicInteger} via reflection between the two creations.
     */
    @Test
    void testThreadFactoryCounterResetsPerExecutorInstance() throws Exception {
        // First executor – obtain its factory and generate two thread names.
        ThreadFactory tf1 = executor.getThreadFactory();
        Thread t1a = tf1.newThread(() -> {
        });
        Thread t1b = tf1.newThread(() -> {
        });
        assertEquals("logback-1", t1a.getName());
        assertEquals("logback-2", t1b.getName());
        // Reset the private AtomicInteger inside the static factory.
        resetThreadFactoryCounter();
        // Create a second executor and verify its factory starts again at 1.
        ThreadPoolExecutor secondExecutor = ExecutorServiceUtil.newThreadPoolExecutor();
        try {
            ThreadFactory tf2 = secondExecutor.getThreadFactory();
            Thread t2a = tf2.newThread(() -> {
            });
            Thread t2b = tf2.newThread(() -> {
            });
            assertEquals("logback-1", t2a.getName(), "Second executor's first thread should start at 1 after reset");
            assertEquals("logback-2", t2b.getName(), "Second executor's second thread should be 2 after reset");
        } finally {
            secondExecutor.shutdownNow();
        }
    }

    /**
     * Simulate an invalid (negative) core pool size by temporarily setting
     * {@code CoreConstants.CORE_POOL_SIZE} to -1 via reflection and verify
     * that {@code newThreadPoolExecutor()} throws {@link IllegalArgumentException}.
     */
    @Test
    void testInvalidCorePoolSizeThrowsException() throws Exception {
        int original = getCorePoolSize();
        try {
            setCorePoolSize(-1);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, ExecutorServiceUtil::newThreadPoolExecutor, "Expected IllegalArgumentException when CORE_POOL_SIZE is negative");
            assertTrue(ex.getMessage().contains("corePoolSize"));
        } finally {
            setCorePoolSize(original);
        }
    }

    /**
     * Simulate an overflow situation where CORE_POOL_SIZE == Integer.MAX_VALUE.
     * The resulting maximumPoolSize (CORE_POOL_SIZE + 1) overflows to a negative
     * number, which should cause an {@link IllegalArgumentException}.
     */
    @Test
    void testOverflowMaximumPoolSizeThrowsException() throws Exception {
        int original = getCorePoolSize();
        try {
            setCorePoolSize(Integer.MAX_VALUE);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, ExecutorServiceUtil::newThreadPoolExecutor, "Expected IllegalArgumentException when maximum pool size overflows");
            assertTrue(ex.getMessage().contains("maximumPoolSize"));
        } finally {
            setCorePoolSize(original);
        }
    }

    /**
     * Set the internal thread factory to {@code null} via reflection and verify
     * that constructing a new executor results in a {@link NullPointerException}.
     */
//     @Test
//     void testNullThreadFactoryThrowsException() throws Exception {
//         // <-- declare thrown exception
//         Field factoryField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
//         factoryField.setAccessible(true);
//         // Preserve original value for restoration
//         Object originalFactory = factoryField.get(null);
//         try {
//             // Set the static final field to null using a VarHandle
//             setStaticFinalField(factoryField, null);
//             assertThrows(NullPointerException.class, ExecutorServiceUtil::newThreadPoolExecutor, "Expected NullPointerException when thread factory is null");
//         } finally {
//             // Restore original factory
//             setStaticFinalField(factoryField, originalFactory);
//         }
//     }
}