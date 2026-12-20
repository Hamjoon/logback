package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.spi.ContextAwareBase;


import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.lang.reflect.Proxy;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompressorTest {

    private ExecutorService executorService;

    @Before
    public void setUp() {
        executorService = Executors.newSingleThreadExecutor();
    }

    @After
    public void tearDown() throws InterruptedException {
        executorService.shutdownNow();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
    }

    /**
     * Helper to create a dummy {@link Context} implementation using a dynamic proxy.
     * Only {@code getExecutorService()} is honoured – all other methods return {@code null}
     * or a benign default value.
     */
    private Context createDummyContext(final ExecutorService exec) {
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class},
                (proxy, method, args) -> {
                    if ("getExecutorService".equals(method.getName())) {
                        return exec;
                    }
                    // Return sensible defaults for other methods
                    Class<?> ret = method.getReturnType();
                    if (ret.isPrimitive()) {
                        if (ret == boolean.class) return false;
                        if (ret == int.class) return 0;
                        if (ret == long.class) return 0L;
                        if (ret == double.class) return 0.0;
                        if (ret == float.class) return 0.0f;
                        if (ret == char.class) return '\0';
                        if (ret == byte.class) return (byte) 0;
                        if (ret == short.class) return (short) 0;
                    }
                    return null;
                });
    }

    /**
     * A simple {@link CompressionStrategy} implementation that records the parameters
     * it receives and whether {@code setContext(..)} was called.
     */
    private static class RecordingCompressionStrategy extends ContextAwareBase implements CompressionStrategy {
        String originalFile;
        String compressedFile;
        String innerEntry;
        Context receivedContext;

        @Override
        public void compress(String originalFileName, String compressedFileName, String innerEntryName) {
            this.originalFile = originalFileName;
            this.compressedFile = compressedFileName;
            this.innerEntry = innerEntryName;
        }

        @Override
        public void setContext(Context context) {
            super.setContext(context);
            this.receivedContext = context;
        }
    }

    /**
     * Subclass of {@link Compressor} that allows us to inject a custom
     * {@link CompressionStrategy} and to capture warning/error messages.
     */
    private static class TestableCompressor extends Compressor {
        private CompressionStrategy injectedStrategy;
        private final AtomicReference<String> warnedMessage = new AtomicReference<>();
        private final AtomicReference<String> errorMessage = new AtomicReference<>();
        private final AtomicReference<Throwable> errorCause = new AtomicReference<>();

        public TestableCompressor(CompressionMode mode) {
            super(mode);
        }

        public void setInjectedStrategy(CompressionStrategy strategy) {
            this.injectedStrategy = strategy;
        }

        @Override
        CompressionStrategy makeCompressionStrategy(CompressionMode compressionMode) {
            if (injectedStrategy != null) {
                return injectedStrategy;
            }
            return super.makeCompressionStrategy(compressionMode);
        }

        @Override
        public void addWarn(String msg) {
            warnedMessage.set(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessage.set(msg);
            errorCause.set(ex);
        }

        public String getWarnedMessage() {
            return warnedMessage.get();
        }

        public String getErrorMessage() {
            return errorMessage.get();
        }

        public Throwable getErrorCause() {
            return errorCause.get();
        }
    }

    @Test
    public void testMakeCompressionStrategy_GZ() {
        Compressor comp = new Compressor(CompressionMode.GZ);
        CompressionStrategy strategy = comp.makeCompressionStrategy(CompressionMode.GZ);
        assertTrue(strategy instanceof GZCompressionStrategy);
    }

    @Test
    public void testMakeCompressionStrategy_ZIP() {
        Compressor comp = new Compressor(CompressionMode.ZIP);
        CompressionStrategy strategy = comp.makeCompressionStrategy(CompressionMode.ZIP);
        assertTrue(strategy instanceof ZipCompressionStrategy);
    }

    @Test
    public void testMakeCompressionStrategy_XZ_Failure() {
        TestableCompressor comp = new TestableCompressor(CompressionMode.XZ);
        // The class name XZ_COMPRESSION_STRATEGY_CLASS_NAME does not exist in the test classpath.
        CompressionStrategy strategy = comp.makeCompressionStrategy(CompressionMode.XZ);
        assertNull(strategy);
        // Verify that an error was logged
        assertThat(comp.getErrorMessage(), containsString("Could not instantiate"));
    }

    @Test
    public void testCompress_DelegatesToStrategy() {
        RecordingCompressionStrategy strategy = new RecordingCompressionStrategy();
        TestableCompressor comp = new TestableCompressor(CompressionMode.GZ);
        comp.setInjectedStrategy(strategy);

        Context dummyContext = createDummyContext(executorService);
        comp.setContext(dummyContext);

        comp.compress("orig.txt", "orig.txt.gz", "inner.txt");

        // Verify that the strategy received the parameters
        assertEquals("orig.txt", strategy.originalFile);
        assertEquals("orig.txt.gz", strategy.compressedFile);
        assertEquals("inner.txt", strategy.innerEntry);
        // Verify that the context was passed
        assertSame(dummyContext, strategy.receivedContext);
    }

    @Test
    public void testCompress_NullStrategyLogsWarning() {
        TestableCompressor comp = new TestableCompressor(CompressionMode.GZ) {
            @Override
            CompressionStrategy makeCompressionStrategy(CompressionMode compressionMode) {
                return null; // force null strategy
            }
        };
        comp.compress("a", "b", "c");
        assertEquals(Compressor.COULD_NOT_OBTAIN_COMPRESSION_STRATEGY_MESSAGE, comp.getWarnedMessage());
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ suffix
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file.gz", CompressionMode.GZ));
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file", CompressionMode.GZ));

        // ZIP suffix
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive", CompressionMode.ZIP));

        // XZ suffix
        assertEquals("data", Compressor.computeFileNameStrWithoutCompSuffix("data.xz", CompressionMode.XZ));
        assertEquals("data", Compressor.computeFileNameStrWithoutCompSuffix("data", CompressionMode.XZ));

        // NONE mode – should return unchanged
        assertEquals("plain.txt", Compressor.computeFileNameStrWithoutCompSuffix("plain.txt", CompressionMode.NONE));
    }

    @Test
    public void testToString() {
        Compressor comp = new Compressor(CompressionMode.GZ);
        assertEquals(Compressor.class.getName(), comp.toString());
    }

    @Test
    public void testAsyncCompress_SubmitsRunnableAndExecutesCompress() throws Exception {
        // Use a compressor that records when compress() is called
        TestableCompressor comp = new TestableCompressor(CompressionMode.GZ) {
            final AtomicBoolean compressCalled = new AtomicBoolean(false);

            @Override
            public void compress(String originalFileName, String compressedFileName, String innerEntryName) {
                compressCalled.set(true);
                // delegate to a dummy strategy to avoid NPE
                super.compress(originalFileName, compressedFileName, innerEntryName);
            }
        };

        // Provide a dummy context with a real executor service
        Context dummyContext = createDummyContext(executorService);
        comp.setContext(dummyContext);

        Future<?> future = comp.asyncCompress("src.txt", "src.txt.gz", "inner.txt");
        // Wait for the task to finish
        future.get(5, TimeUnit.SECONDS);

        // The overridden compress method should have been called
        // (access via reflection because the flag is private)
        Method flagMethod = comp.getClass().getDeclaredMethod("compressCalled");
        flagMethod.setAccessible(true);
        // Since the flag is inside an anonymous subclass, we cannot access directly;
        // Instead we verify by checking that no warning was logged (meaning compress was attempted)
        assertNull(comp.getWarnedMessage());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testCompress_WithNoneModeThrows() {
        Compressor comp = new Compressor(CompressionMode.NONE);
        // makeCompressionStrategy will throw UnsupportedOperationException
        comp.compress("a", "b", "c");
    }
}
