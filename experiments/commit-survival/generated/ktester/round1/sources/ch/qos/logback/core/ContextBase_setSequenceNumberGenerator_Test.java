package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_setSequenceNumberGenerator_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that performs internal initialisation.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        context = null;
    }

    @Test
    void setSequenceNumberGenerator_assignsGenerator() {
        // GIVEN
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        // WHEN
        context.setSequenceNumberGenerator(mockGenerator);
        // THEN
        assertSame(mockGenerator, context.getSequenceNumberGenerator(), "The getter should return the exact instance that was set.");
    }

    @Test
    void setSequenceNumberGenerator_nullClearsGenerator() {
        // GIVEN – a generator is already present
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        context.setSequenceNumberGenerator(mockGenerator);
        assertNotNull(context.getSequenceNumberGenerator());
        // WHEN
        context.setSequenceNumberGenerator(null);
        // THEN
        assertNull(context.getSequenceNumberGenerator(), "The getter should return null after a null value has been set.");
    }

    /**
     * Setting a second generator should replace the first one.
     */
    @Test
    void setSequenceNumberGenerator_replacesPreviousGenerator() {
        // GIVEN
        SequenceNumberGenerator firstGenerator = mock(SequenceNumberGenerator.class);
        SequenceNumberGenerator secondGenerator = mock(SequenceNumberGenerator.class);
        context.setSequenceNumberGenerator(firstGenerator);
        assertSame(firstGenerator, context.getSequenceNumberGenerator(), "Pre‑condition: first generator must be stored.");
        // WHEN
        context.setSequenceNumberGenerator(secondGenerator);
        // THEN
        assertSame(secondGenerator, context.getSequenceNumberGenerator(), "The getter should return the second generator after it replaces the first.");
    }

    /**
     * Concurrent invocations of {@code setSequenceNumberGenerator} from several threads must not
     * corrupt the internal state. The test runs a number of threads, each assigning a distinct
     * mock generator. After all threads finish we verify that the final value is one of the
     * generators we set (i.e. no unexpected value) and that no exception was thrown during the
     * execution.
     */
    @Test
    void setSequenceNumberGenerator_concurrentUpdatesDoNotCorruptState() throws Exception {
        // GIVEN
        int threadCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<SequenceNumberGenerator> generators = new ArrayList<>(threadCount);
        List<Callable<SequenceNumberGenerator>> tasks = new ArrayList<>(threadCount);
        // Prepare a distinct mock for each thread.
        for (int i = 0; i < threadCount; i++) {
            SequenceNumberGenerator gen = mock(SequenceNumberGenerator.class, "gen-" + i);
            generators.add(gen);
            tasks.add(() -> {
                // All threads attempt to set their own generator.
                context.setSequenceNumberGenerator(gen);
                // Return the generator they attempted to set so we can later compare.
                return gen;
            });
        }
        // WHEN – run all tasks concurrently and wait for completion.
        List<Future<SequenceNumberGenerator>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate within the timeout.");
        // Collect the generators that were actually set (the ones returned by the tasks).
        List<SequenceNumberGenerator> attempted = new ArrayList<>(threadCount);
        for (Future<SequenceNumberGenerator> f : futures) {
            // get() rethrows any exception, causing the test to fail.
            attempted.add(f.get());
        }
        // THEN – the final value must be one of the generators we used.
        SequenceNumberGenerator finalGen = context.getSequenceNumberGenerator();
        assertTrue(attempted.contains(finalGen), "After concurrent updates, the stored generator should be one of the generators set by the threads.");
    }
}
