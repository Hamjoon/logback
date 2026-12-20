package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class CompressorTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Simple in‑memory StatusManager that records messages. */
    private static class RecordingStatusManager implements StatusManager {
        final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void addInfo(String msg) { /* ignore */ }
        @Override public void addInfo(String msg, Throwable ex) { /* ignore */ }
        @Override public void addWarn(String msg) { /* ignore */ }
        @Override public void addWarn(String msg, Throwable ex) { /* ignore */ }
        @Override public void addError(String msg) { /* ignore */ }
        @Override public void addError(String msg, Throwable ex) { /* ignore */ }
        @Override public void add(Status status, int i) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void add(Status status, Throwable t) { statusList.add(status); }
        @Override public void add(Status status, int i, Throwable t) { statusList.add(status); }
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addInfo(String s) {}
        @Override public void addWarn(String s) {}
        @Override public void addError(String s) {}
    }

    /** Minimal Context implementation required by ContextAwareBase. */
    private static class SimpleContext implements Context {
        private final ExecutorService executorService = Executors.newSingleThreadExecutor();
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public ExecutorService getExecutorService() { return executorService; }
        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining Context methods are not needed for the tests – provide no‑op stubs.
        @Override public String getName() { return "test-context"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void reset() {}
        @Override public void setName(String name) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContextName(String contextName) {}
        @Override public String getContextName() { return null; }
        @Override public void setConfigurationLock(Object lock) {}
        @Override public Object getConfigurationLock() { return null; }
    }

    /** Stub CompressionStrategy that records the arguments it receives. */
    private static class RecordingCompressionStrategy implements CompressionStrategy {
        String originalFileName;
        String compressedFileName;
        String innerEntryName;
        private Context context;

        @Override public void compress(String originalFileName, String compressedFileName, String innerEntryName) {
            this.originalFileName = originalFileName;
            this.compressedFileName = compressedFileName;
            this.innerEntryName = innerEntryName;
        }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Subclass of Compressor that injects a stub CompressionStrategy. */
    private static class TestCompressor extends Compressor {
        final RecordingCompressionStrategy stubStrategy = new RecordingCompressionStrategy();

        public TestCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        CompressionStrategy makeCompressionStrategy(CompressionMode compressionMode) {
            // For all modes except NONE we return the stub so that we can verify the call.
            if (compressionMode == CompressionMode.NONE) {
                return super.makeCompressionStrategy(compressionMode);
            }
            return stubStrategy;
        }
    }

    private SimpleContext testContext;

    @Before
    public void setUp() {
        testContext = new SimpleContext();
    }

    @After
    public void tearDown() throws Exception {
        testContext.getExecutorService().shutdownNow();
        testContext.getExecutorService().awaitTermination(5, TimeUnit.SECONDS);
    }

    /* --------------------------------------------------------------------- */
    /* 1. List of public methods (extracted for documentation)               */
    /* --------------------------------------------------------------------- */
    //
    // public Compressor(CompressionMode compressionMode)
    // public void compress(String originalFileName, String compressedFileName, String innerEntryName)
    // public static String computeFileNameStrWithoutCompSuffix(String fileNamePatternStr, CompressionMode compressionMode)
    // public Future<?> asyncCompress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName) throws RolloverFailure
    // public String toString()
    //
    // The tests below exercise each of these methods together with edge cases.

    /* --------------------------------------------------------------------- */
    /* 2. Basic functional test for compress (using a stub strategy)      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCompressCallsStrategyWithCorrectParameters() {
        TestCompressor compressor = new TestCompressor(CompressionMode.GZ);
        compressor.setContext(testContext);

        String original = "src.txt";
        String compressed = "src.txt.gz";
        String inner = "inner.txt";

        compressor.compress(original, compressed, inner);

        RecordingCompressionStrategy strategy = compressor.stubStrategy;
        assertEquals(original, strategy.originalFileName);
        assertEquals(compressed, strategy.compressedFileName);
        assertEquals(inner, strategy.innerEntryName);
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge case: compress called when mode is NONE – should throw       */
    /* --------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testCompressWithNoneModeThrowsException() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        compressor.setContext(testContext);
        compressor.compress("a", "b", "c"); // should throw
    }

    /* --------------------------------------------------------------------- */
    /* 4. computeFileNameStrWithoutCompSuffix – normal and edge cases       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testComputeFileNameStrWithoutCompSuffix_GZ() {
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.GZ));
        // no suffix – unchanged
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile", CompressionMode.GZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_ZIP() {
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive", CompressionMode.ZIP));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_XZ() {
        assertEquals("data", Compressor.computeFileNameStrWithoutCompSuffix("data.xz", CompressionMode.XZ));
        assertEquals("data", Compressor.computeFileNameStrWithoutCompSuffix("data", CompressionMode.XZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_NONE() {
        String pattern = "myfile.log";
        assertEquals(pattern, Compressor.computeFileNameStrWithoutCompSuffix(pattern, CompressionMode.NONE));
    }

    @Test(expected = IllegalStateException.class)
    public void testComputeFileNameStrWithoutCompSuffix_IllegalState() {
        // Pass a null mode – the switch will fall through and hit the final throw.
        // This is a synthetic way to trigger the IllegalStateException.
        Compressor.computeFileNameStrWithoutCompSuffix("file", null);
    }

    /* --------------------------------------------------------------------- */
    /* 5. asyncCompress – ensure the runnable is executed via the executor */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAsyncCompressExecutesRunnable() throws Exception {
        // Subclass that overrides compress to set a flag.
        class FlagCompressor extends Compressor {
            volatile boolean compressCalled = false;

            FlagCompressor() { super(CompressionMode.GZ); }

            @Override
            public void compress(String originalFileName, String compressedFileName, String innerEntryName) {
                compressCalled = true;
            }
        }

        FlagCompressor compressor = new FlagCompressor();
        compressor.setContext(testContext);

        Future<?> future = compressor.asyncCompress("orig", "comp", "inner");
        // wait for completion
        future.get(5, TimeUnit.SECONDS);

        assertTrue("compress should have been called by the runnable", compressor.compressCalled);
    }

    /* --------------------------------------------------------------------- */
    /* 6. toString – simple sanity check                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringReturnsClassName() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        assertEquals(Compressor.class.getName(), compressor.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 7. Edge case for XZ mode where dynamic instantiation fails            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCompressXZWhenStrategyCannotBeInstantiatedLogsWarning() {
        // We deliberately use a Compressor with XZ mode. The real XZCompressionStrategy
        // class is not present in the test classpath, so dynamicInstantiation should
        // return null and a warning should be added.
        Compressor compressor = new Compressor(CompressionMode.XZ);
        compressor.setContext(testContext);

        // invoke compress – it should add a warning and return without NPE
        compressor.compress("orig", "comp", "inner");

        // Verify that a warning message was recorded in the context's status manager.
        RecordingStatusManager sm = (RecordingStatusManager) testContext.getStatusManager();
        boolean warningFound = sm.getCopyOfStatusList().stream()
                .anyMatch(status -> status.getMessage().contains(Compressor.COULD_NOT_OBTAIN_COMPRESSION_STRATEGY_MESSAGE));
        assertTrue("A warning about missing compression strategy should be logged", warningFound);
    }
}
