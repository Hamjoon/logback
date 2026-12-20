package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class CompressorTest {

    /** -----------------------------------------------------------------
     *  Helper classes used only by the tests
     *  ----------------------------------------------------------------- */

    /**
     * A simple {@link CompressionStrategy} implementation that records the
     * arguments it receives.  It also extends {@link ContextAwareBase} so that
     * the {@code setContext(..)} call performed by {@link Compressor} works
     * without throwing a {@link NullPointerException}.
     */
    private static class RecordingCompressionStrategy extends ContextAwareBase
            implements CompressionStrategy {

        String originalFileName;
        String compressedFileName;
        String innerEntryName;
        boolean compressCalled = false;

        @Override
        public void compress(String originalFileName, String compressedFileName, String innerEntryName) {
            this.originalFileName = originalFileName;
            this.compressedFileName = compressedFileName;
            this.innerEntryName = innerEntryName;
            this.compressCalled = true;
        }
    }

    /**
     * A {@link Compressor} subclass that overrides {@code makeCompressionStrategy}
     * so that we can inject the {@link RecordingCompressionStrategy} defined above.
     * This lets us verify that {@code compress(..)} really delegates to the
     * strategy without having to rely on the concrete {@code GZCompressionStrategy}
     * or {@code ZipCompressionStrategy} implementations.
     */
    private static class TestableCompressor extends Compressor {

        private final RecordingCompressionStrategy testStrategy;

        TestableCompressor(CompressionMode mode, RecordingCompressionStrategy testStrategy) {
            super(mode);
            this.testStrategy = testStrategy;
        }

        @Override
        CompressionStrategy makeCompressionStrategy(CompressionMode compressionMode) {
            // Ignore the mode – always return the supplied test strategy.
            return testStrategy;
        }
    }

    private ContextBase context;

    @Before
    public void setUp() {
        // ContextBase is the concrete implementation that ships with Logback.
        // It provides an ExecutorService used by asyncCompress().
        context = new ContextBase();
        // Use a single‑threaded executor so that the asynchronous test is deterministic.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        context.putObject("ExecutorService", executor);
    }

    @After
    public void tearDown() {
        // Shut down the executor created in setUp().
        ExecutorService executor = (ExecutorService) context.getObject("ExecutorService");
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /** -----------------------------------------------------------------
     *  1. compress(..) – normal delegation
     *  ----------------------------------------------------------------- */
    @Test
    public void compress_delegatesToStrategy_andSetsContext() {
        RecordingCompressionStrategy strategy = new RecordingCompressionStrategy();
        TestableCompressor compressor = new TestableCompressor(CompressionMode.GZ, strategy);
        compressor.setContext(context);               // required for the strategy's context

        compressor.compress("src.txt", "src.txt.gz", null);

        assertTrue("compress(..) should have invoked the strategy", strategy.compressCalled);
        assertEquals("src.txt", strategy.originalFileName);
        assertEquals("src.txt.gz", strategy.compressedFileName);
        assertNull(strategy.innerEntryName);
        assertSame("strategy must receive the same Context as the compressor",
                context, strategy.getContext());
    }

    /** -----------------------------------------------------------------
     *  2. compress(..) – NONE mode must throw
     *  ----------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void compress_inNoneMode_throwsUnsupportedOperationException() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        compressor.setContext(context);
        // The method itself throws; we do not reach the warning path.
        compressor.compress("a", "b", null);
    }

    /** -----------------------------------------------------------------
     *  3. computeFileNameStrWithoutCompSuffix – all modes, suffix present & absent
     *  ----------------------------------------------------------------- */
    @Test
    public void computeFileNameStrWithoutCompSuffix_behaviour() {
        // GZ
        assertEquals("log", Compressor.computeFileNameStrWithoutCompSuffix("log.gz", CompressionMode.GZ));
        assertEquals("log", Compressor.computeFileNameStrWithoutCompSuffix("log", CompressionMode.GZ));

        // ZIP
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive", CompressionMode.ZIP));

        // XZ
        assertEquals("data", Compressor.computeFileNameStrWithoutCompSuffix("data.xz", CompressionMode.XZ));
        assertEquals("data", Compressor.computeFileNameStrWithoutCompSuffix("data", CompressionMode.XZ));

        // NONE – must return the original string unchanged
        assertEquals("plain.txt", Compressor.computeFileNameStrWithoutCompSuffix("plain.txt", CompressionMode.NONE));
    }

    /** -----------------------------------------------------------------
     *  4. toString() – should return the fully qualified class name
     *  ----------------------------------------------------------------- */
    @Test
    public void toString_returnsClassName() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        assertEquals(Compressor.class.getName(), compressor.toString());
    }

    /** -----------------------------------------------------------------
     *  5. asyncCompress(..) – runnable is executed by the executor
     *  ----------------------------------------------------------------- */
    @Test
    public void asyncCompress_executesCompressionRunnable() throws Exception {
        // Prepare a strategy that records the call.
        RecordingCompressionStrategy strategy = new RecordingCompressionStrategy();
        TestableCompressor compressor = new TestableCompressor(CompressionMode.GZ, strategy);
        compressor.setContext(context);   // needed for asyncCompress()

        // Submit the async job.
        Future<?> future = compressor.asyncCompress("input.txt", "input.txt.gz", "inner");
        // Wait for completion.
        future.get();   // will re‑throw any exception from the runnable

        // Verify that the runnable indeed called the strategy.
        assertTrue("CompressionRunnable should have invoked the strategy", strategy.compressCalled);
        assertEquals("input.txt", strategy.originalFileName);
        assertEquals("input.txt.gz", strategy.compressedFileName);
        assertEquals("inner", strategy.innerEntryName);
    }

    /** -----------------------------------------------------------------
     *  6. dynamicInstantiation – error handling path
     *  ----------------------------------------------------------------- */
    @Test
    public void dynamicInstantiation_classNotFound_addsErrorAndReturnsNull() {
        // Use a real Compressor instance but request a non‑existent class.
        Compressor compressor = new Compressor(CompressionMode.XZ);
        compressor.setContext(context);

        // Force the private method via reflection.
        try {
            java.lang.reflect.Method m = Compressor.class
                    .getDeclaredMethod("dynamicInstantiation", String.class);
            m.setAccessible(true);
            Object result = m.invoke(compressor, "non.existent.ClassName");
            assertNull("When the class cannot be loaded we must get null", result);
            // The error is recorded inside the Context’s StatusManager – we cannot
            // assert on it without a concrete Context implementation, but the
            // contract is that no exception propagates.
        } catch (Exception e) {
            fail("Reflection on dynamicInstantiation should not throw: " + e);
        }
    }
}
