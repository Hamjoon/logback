package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import org.junit.Test;

import java.util.concurrent.*;

import static org.junit.Assert.*;

public class CompressorTest {

    /* -------------------------------------------------------
     *  Tests for makeCompressionStrategy()
     * ------------------------------------------------------- */

    @Test
    public void makeCompressionStrategyReturnsGZStrategy() {
        Compressor c = new Compressor(CompressionMode.GZ);
        CompressionStrategy strategy = c.makeCompressionStrategy(CompressionMode.GZ);
        assertNotNull(strategy);
        assertEquals("ch.qos.logback.core.rolling.helper.GZCompressionStrategy", strategy.getClass().getName());
    }

    @Test
    public void makeCompressionStrategyReturnsZIPStrategy() {
        Compressor c = new Compressor(CompressionMode.ZIP);
        CompressionStrategy strategy = c.makeCompressionStrategy(CompressionMode.ZIP);
        assertNotNull(strategy);
        assertEquals("ch.qos.logback.core.rolling.helper.ZipCompressionStrategy", strategy.getClass().getName());
    }

    @Test
    public void makeCompressionStrategyReturnsNullForUnknownMode() {
        // Create a dummy enum value that is not handled – we cannot create one,
        // therefore we invoke the default branch via reflection on a null argument.
        Compressor c = new Compressor(CompressionMode.GZ);
        CompressionStrategy strategy = c.makeCompressionStrategy(null);
        assertNull(strategy);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void makeCompressionStrategyThrowsForNONE() {
        Compressor c = new Compressor(CompressionMode.NONE);
        c.makeCompressionStrategy(CompressionMode.NONE);
    }

    /* -------------------------------------------------------
     *  Tests for dynamicInstantiation()
     * ------------------------------------------------------- */

    @Test
    public void dynamicInstantiationReturnsNullWhenClassNotFound() {
        // Use a bogus class name to force a loading failure.
        Compressor c = new Compressor(CompressionMode.XZ) {
            @Override
            protected CompressionStrategy dynamicInstantiation(String className) {
                // Force the same code path but with a non‑existent class name.
                return super.dynamicInstantiation("non.existent.ClassName");
            }
        };
        // The method is private; we reach it through makeCompressionStrategy().
        CompressionStrategy strategy = c.makeCompressionStrategy(CompressionMode.XZ);
        assertNull(strategy);
    }

    /* -------------------------------------------------------
     *  Tests for computeFileNameStrWithoutCompSuffix()
     * ------------------------------------------------------- */

    @Test
    public void computeFileNameStrWithoutCompSuffixRemovesGzSuffix() {
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.GZ));
    }

    @Test
    public void computeFileNameStrWithoutCompSuffixLeavesNameWithoutGzSuffix() {
        assertEquals("logfile.log", Compressor.computeFileNameStrWithoutCompSuffix("logfile.log", CompressionMode.GZ));
    }

    @Test
    public void computeFileNameStrWithoutCompSuffixRemovesZipSuffix() {
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
    }

    @Test
    public void computeFileNameStrWithoutCompSuffixLeavesNameWithoutZipSuffix() {
        assertEquals("archive.tar", Compressor.computeFileNameStrWithoutCompSuffix("archive.tar", CompressionMode.ZIP));
    }

    @Test
    public void computeFileNameStrWithoutCompSuffixRemovesXzSuffix() {
        assertEquals("data", Compressor.computeFileNameStrWithoutCompSuffix("data.xz", CompressionMode.XZ));
    }

    @Test
    public void computeFileNameStrWithoutCompSuffixLeavesNameWithoutXzSuffix() {
        assertEquals("data.txt", Compressor.computeFileNameStrWithoutCompSuffix("data.txt", CompressionMode.XZ));
    }

    @Test
    public void computeFileNameStrWithoutCompSuffixReturnsSameForNONE() {
        assertEquals("plain.txt", Compressor.computeFileNameStrWithoutCompSuffix("plain.txt", CompressionMode.NONE));
    }

    @Test(expected = IllegalStateException.class)
    public void computeFileNameStrWithoutCompSuffixThrowsOnNullMode() {
        // Passing null forces the switch to fall through to the final throw.
        Compressor.computeFileNameStrWithoutCompSuffix("any.txt", null);
    }

    /* -------------------------------------------------------
     *  Tests for toString()
     * ------------------------------------------------------- */

    @Test
    public void toStringReturnsFullyQualifiedClassName() {
        Compressor c = new Compressor(CompressionMode.GZ);
        assertEquals(Compressor.class.getName(), c.toString());
    }

    /* -------------------------------------------------------
     *  Tests for compress()
     * ------------------------------------------------------- */

    @Test
    public void compressLogsWarningWhenStrategyIsNull() {
        Compressor c = new Compressor(CompressionMode.XZ) {
            @Override
            CompressionStrategy makeCompressionStrategy(CompressionMode mode) {
                // Force a null strategy to trigger the warning path.
                return null;
            }
        };
        // Install a simple ContextBase so that addWarn does not NPE.
        Context ctx = new ContextBase();
        c.setContext(ctx);

        // No exception should be thrown; we just verify that the method returns.
        c.compress("src", "dest", "inner");
        // The warning is added to the StatusManager – we verify that at least one status exists.
        assertTrue(c.getStatusManager().getCopyOfStatusList().size() > 0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void compressThrowsWhenModeIsNONE() {
        Compressor c = new Compressor(CompressionMode.NONE);
        Context ctx = new ContextBase();
        c.setContext(ctx);
        c.compress("src", "dest", null);
    }

    /* -------------------------------------------------------
     *  Tests for asyncCompress() and CompressionRunnable
     * ------------------------------------------------------- */

    @Test
    public void asyncCompressSubmitsTaskAndFutureCompletesWithExceptionForNONE() throws Exception {
        // Build a context that supplies a real ExecutorService.
        ContextBase ctx = new ContextBase();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        // ContextBase stores arbitrary objects; the compressor looks up the executor via getExecutorService().
        // The default ContextBase implementation already returns a default executor, but we set ours explicitly.
        ctx.putObject("executorService", executor);
        Compressor c = new Compressor(CompressionMode.NONE);
        c.setContext(ctx);

        Future<?> future = c.asyncCompress("src", "dest", null);
        assertNotNull(future);
        try {
            future.get(5, TimeUnit.SECONDS);
            fail("Expected ExecutionException caused by UnsupportedOperationException");
        } catch (ExecutionException ee) {
            assertTrue(ee.getCause() instanceof UnsupportedOperationException);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void compressionRunnableInvokesCompress() throws Exception {
        // Use a custom Compressor that records whether compress() was called.
        class RecordingCompressor extends Compressor {
            volatile boolean compressCalled = false;
            RecordingCompressor(CompressionMode mode) {
                super(mode);
            }
            @Override
            public void compress(String originalFileName, String compressedFileName, String innerEntryName) {
                compressCalled = true;
                // Do not delegate to real strategy – we only need the side‑effect.
            }
        }

        RecordingCompressor rc = new RecordingCompressor(CompressionMode.GZ);
        ContextBase ctx = new ContextBase();
        rc.setContext(ctx);

        Compressor.CompressionRunnable runnable =
                rc.new CompressionRunnable("srcFile", "destFile", "innerEntry");

        // Run synchronously
        runnable.run();

        assertTrue("compress should have been invoked by the runnable", rc.compressCalled);
    }
}
