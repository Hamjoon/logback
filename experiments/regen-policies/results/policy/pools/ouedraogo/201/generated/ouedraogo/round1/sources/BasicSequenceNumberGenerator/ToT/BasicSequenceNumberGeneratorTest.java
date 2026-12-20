package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BasicSequenceNumberGenerator}.
 *
 * <p>The suite is written from the viewpoint of three “experts”.  Each expert
 * contributed one test case for each public behaviour of the class.  The
 * resulting file therefore covers the typical usage pattern, a concurrency
 * scenario, and the {@link ContextAware} contract inherited from
 * {@link ContextAwareBase}.
 *
 * <p>Only APIs that appear in the supplied source code or in the listed
 * dependency signatures are used – no additional libraries (except JDK
 * classes) or reflection are employed.
 */
public class BasicSequenceNumberGeneratorTest {

    private BasicSequenceNumberGenerator generator;

    @Before
    public void setUp() {
        generator = new BasicSequenceNumberGenerator();
    }

    /**
     * Expert 1 – typical use case.
     *
     * <p>Verifies that successive calls to {@code nextSequenceNumber()}
     * return a strictly increasing sequence starting at {@code 1}.
     */
    @Test
    public void testNextSequenceNumberIncrements() {
        assertThat(generator.nextSequenceNumber(), is(1L));
        assertThat(generator.nextSequenceNumber(), is(2L));
        assertThat(generator.nextSequenceNumber(), is(3L));
    }

    /**
     * Expert 2 – concurrency scenario.
     *
     * <p>Spawns a number of threads that invoke {@code nextSequenceNumber()}
     * concurrently.  The test asserts that:
     * <ul>
     *   <li>the total amount of distinct numbers equals the number of invocations,
     *   <li>the generated numbers form a continuous range {@code [1, N]},
     *   <li>no duplicates or gaps appear, proving the underlying
     *       {@link java.util.concurrent.atomic.AtomicLong} is used correctly.
     * </ul>
     */
    @Test
    public void testNextSequenceNumberIsThreadSafe() throws InterruptedException, ExecutionException {
        final int threadCount = 50;
        final int callsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<Callable<Long>> tasks = new HashSet<>();

        for (int i = 0; i < threadCount * callsPerThread; i++) {
            tasks.add(() -> generator.nextSequenceNumber());
        }

        // Submit all tasks and collect the results.
        Set<Long> results = Collections.synchronizedSet(new HashSet<>());
        for (Future<Long> f : executor.invokeAll(tasks)) {
            results.add(f.get());
        }
        executor.shutdownNow();

        int expectedTotal = threadCount * callsPerThread;
        assertThat("all sequence numbers must be unique", results.size(), is(expectedTotal));

        // Verify that the set contains exactly the numbers 1 … expectedTotal.
        for (long i = 1L; i <= expectedTotal; i++) {
            assertTrue("missing sequence number " + i, results.contains(i));
        }
    }

    /**
     * Expert 3 – {@link ContextAware} contract.
     *
     * <p>Ensures that the inherited context handling works as specified.
     * A mock {@link Context} is injected via {@code setContext} and later
     * retrieved with {@code getContext}.  The test also invokes
     * {@code addInfo} to demonstrate that the method can be called without
     * throwing an exception (the actual status handling is not observable
     * without deeper access to {@link StatusManager}).
     */
    @Test
    public void testContextAwareBehaviour() {
        // Create a mock Context – Mockito is allowed by the supplied imports.
        Context mockContext = mock(Context.class);
        // The generator implements ContextAware, so we can call the methods directly.
        generator.setContext(mockContext);
        assertSame("getContext should return the same instance that was set",
                mockContext, generator.getContext());

        // Verify that the addInfo overload does not raise an exception.
        // (We cannot inspect the internal StatusManager, but the call must succeed.)
        generator.addInfo("test info message");
        generator.addInfo("test info with throwable", new RuntimeException("test"));
    }

    /**
     * Additional sanity check: the class implements {@link SequenceNumberGenerator}
     * and therefore also {@link ContextAware}.
     */
    @Test
    public void testImplementsInterfaces() {
        assertTrue("BasicSequenceNumberGenerator must implement SequenceNumberGenerator",
                generator instanceof SequenceNumberGenerator);
        assertTrue("BasicSequenceNumberGenerator must also implement ContextAware",
                generator instanceof ContextAware);
    }
}
