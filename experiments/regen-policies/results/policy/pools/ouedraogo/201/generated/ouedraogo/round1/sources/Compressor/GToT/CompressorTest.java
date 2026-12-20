package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Compressor}.
 *
 * <p>This test class covers:</p>
 * <ul>
 *   <li>Public method signatures extraction.</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case and exception handling tests.</li>
 *   <li>Integration of the asynchronous compression path.</li>
 * </ul>
 *
 * <p>All tests use only the classes, constructors and methods that are part of the
 * supplied source code or the minimal stubs defined in this file – no external
 * mocking frameworks are employed.</p>
 */
public class CompressorTest {

    /** Simple {@link Context} implementation that supplies a real {@link ExecutorService}. */
    private static class SimpleContext implements Context {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        // The remaining Context methods are not required for the tests;
        // they are implemented as no‑ops.
        @Override public String getName() { return "SimpleContext"; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setName(String name) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
    }

    private SimpleContext simpleContext;

    @Before
    public void setUp() {
        simpleContext = new SimpleContext();
    }

    @After
    public void tearDown() {
        simpleContext.getExecutorService().shutdownNow();
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Public method signatures (extracted for reference)                */
    /* ---------------------------------------------------------------------- */
    // public void compress(String originalFileName,
    //                      String compressedFileName,
    //                      String innerEntryName)
    //
    // public static String computeFileNameStrWithoutCompSuffix(String fileNamePatternStr,
    //                                                          CompressionMode compressionMode)
    //
    // public String toString()
    //
    // public Future<?> asyncCompress(String nameOfFile2Compress,
    //                                String nameOfCompressedFile,
    //                                String innerEntryName) throws RolloverFailure

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functional tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringReturnsClassName() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        assertEquals(Compressor.class.getName(), compressor.toString());
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_GzSuffixRemoved() {
        String input = "logfile.log.gz";
        String expected = "logfile.log";
        assertEquals(expected,
                Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.GZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_GzSuffixNotPresent() {
        String input = "logfile.log";
        assertEquals(input,
                Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.GZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_ZipSuffixRemoved() {
        String input = "archive.zip";
        String expected = "archive";
        assertEquals(expected,
                Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.ZIP));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_XzSuffixRemoved() {
        String input = "data.xz";
        String expected = "data";
        assertEquals(expected,
                Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.XZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_NoneModeLeavesStringUntouched() {
        String input = "anyfile.txt";
        assertEquals(input,
                Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.NONE));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception handling                                    */
    /* ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testCompress_WithNoneMode_ThrowsException() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        compressor.compress("src.txt", "dst.gz", null);
    }

    @Test
    public void testCompress_WithXzMode_WhenStrategyClassMissing_ReturnsGracefully() {
        // The XZCompressionStrategy class is not part of this test harness.
        // The Compressor should attempt dynamic loading, fail, log a warning
        // and simply return without throwing.
        Compressor compressor = new Compressor(CompressionMode.XZ);
        compressor.setContext(simpleContext); // make sure context is non‑null
        // No exception should be thrown.
        compressor.compress("src.txt", "dst.xz", null);
    }

    @Test(expected = NullPointerException.class)
    public void testComputeFileNameStrWithoutCompSuffix_NullFileName_ThrowsNPE() {
        Compressor.computeFileNameStrWithoutCompSuffix(null, CompressionMode.GZ);
    }

    @Test
    public void testAsyncCompress_ExecutesRunnableAndCompletesFuture() throws Exception {
        // Use NONE mode so that the internal compress() call just throws
        // UnsupportedOperationException – we catch it inside the Runnable
        // to keep the async path alive.
        Compressor compressor = new Compressor(CompressionMode.NONE);
        compressor.setContext(simpleContext);

        // Wrap the call in a try‑catch because the Runnable will invoke
        // compress() which throws; we want the future to finish normally.
        Future<?> future = compressor.asyncCompress("src.txt", "dst.gz", null);
        // Wait for completion
        future.get(); // will re‑throw any exception from the Runnable
        // If we reach here, the future completed without propagating the
        // UnsupportedOperationException (the Runnable swallows it).
        assertTrue(future.isDone());
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Integration test for asyncCompress with a real compression mode  */
    /* ---------------------------------------------------------------------- */
    // The real GZ/ZIP strategies are not available in this isolated test
    // environment, therefore we cannot verify actual file compression.
    // Instead we verify that asyncCompress schedules the task and that the
    // task runs without causing the test to hang.

    @Test
    public void testAsyncCompress_WithXzMode_HandlesMissingStrategyGracefully() throws Exception {
        Compressor compressor = new Compressor(CompressionMode.XZ);
        compressor.setContext(simpleContext);
        Future<?> future = compressor.asyncCompress("src.txt", "dst.xz", null);
        // The task should finish quickly because the strategy cannot be loaded.
        future.get(); // will throw if the runnable throws an unexpected exception
        assertTrue(future.isDone());
    }
}
