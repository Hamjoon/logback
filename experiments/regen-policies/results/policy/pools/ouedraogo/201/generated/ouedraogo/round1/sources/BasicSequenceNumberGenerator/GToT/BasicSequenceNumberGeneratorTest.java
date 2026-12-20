package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.*;
import java.util.*;

public class BasicSequenceNumberGeneratorTest {

    /*** 1. Basic functionality – first call ***/
    @Test
    public void firstSequenceNumberIsOne() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        assertEquals(1L, gen.nextSequenceNumber());
    }

    /*** 2. Basic functionality – monotonic increase ***/
    @Test
    public void sequenceIsStrictlyIncreasing() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        long previous = gen.nextSequenceNumber(); // 1
        for (int i = 0; i < 1000; i++) {
            long current = gen.nextSequenceNumber();
            assertTrue("Sequence did not increase", current == previous + 1);
            previous = current;
        }
    }

    /*** 3. Edge case – overflow handling ***/
    @Test
    public void overflowBehaviourIsAsAtomicLongSpecifies() throws Exception {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();

        // Access the private AtomicLong field via reflection
        java.lang.reflect.Field field = BasicSequenceNumberGenerator.class.getDeclaredField("atomicLong");
        field.setAccessible(true);
        AtomicLong atomic = (AtomicLong) field.get(gen);

        // Initialise it to Long.MAX_VALUE - 1
        atomic.set(Long.MAX_VALUE - 1L);

        long first = gen.nextSequenceNumber();   // should be Long.MAX_VALUE
        long second = gen.nextSequenceNumber();  // should wrap to Long.MIN_VALUE

        assertEquals(Long.MAX_VALUE, first);
        assertEquals(Long.MIN_VALUE, second);
    }

    /*** 4. Edge case – concurrent access ***/
    @Test
    public void concurrentCallsYieldUniqueSequenceNumbers() throws Exception {
        final BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        final int threadCount = 20;
        final int callsPerThread = 500;

        Set<Long> results = Collections.synchronizedSet(new HashSet<Long>());
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                for (int j = 0; j < callsPerThread; j++) {
                    results.add(gen.nextSequenceNumber());
                }
                return null;
            });
        }

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));

        int expectedCount = threadCount * callsPerThread;
        assertEquals("Some sequence numbers were duplicated or lost", expectedCount, results.size());

        long min = Collections.min(results);
        long max = Collections.max(results);
        assertEquals(1L, min);
        assertEquals((long) expectedCount, max);
    }

    /*** 5. Interface contract verification ***/
    @Test
    public void implementsDeclaredInterfaces() {
        BasicSequenceNumberGenerator gen = new BasicSequenceNumberGenerator();
        assertTrue(gen instanceof SequenceNumberGenerator);
        assertTrue(gen instanceof ContextAware);
    }
}
