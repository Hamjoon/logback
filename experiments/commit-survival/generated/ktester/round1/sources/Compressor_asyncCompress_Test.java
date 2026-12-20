package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class Compressor_asyncCompress_Test {

    // Mocks for the collaborators used by Compressor
    @Mock
    Context mockContext;

    @Mock
    ExecutorService mockExecutorService;

    @Mock
    Future<?> mockFuture;

    // is not relevant for the asyncCompress test.
    @Mock
    CompressionMode mockCompressionMode;

    // System under test
    Compressor compressor;

    @BeforeEach
    void setupBeforeEach() {
        // Arrange the mock interactions that are common to all test cases.
        when(mockContext.getExecutorService()).thenReturn(mockExecutorService);
        // Use explicit generic type to satisfy Mockito's type inference.
        Mockito.<Future<?>>when(mockExecutorService.submit(any(Runnable.class))).thenReturn(mockFuture);
        // Create the Compressor instance and inject the mocked Context.
        compressor = new Compressor(mockCompressionMode);
        compressor.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that there are no unexpected interactions left on the mocks.
        // This helps to keep the tests strict and deterministic.
        verifyNoMoreInteractions(mockContext, mockExecutorService, mockFuture);
    }

    private static Stream<Arguments> nullParameterProvider() {
        return Stream.of(// null nameOfFile2Compress
        Arguments.of("nameOfFile2Compress", null, "log.txt.gz", "log.txt"), // null nameOfCompressedFile
        Arguments.of("nameOfCompressedFile", "log.txt", null, "log.txt"), // null innerEntryName
        Arguments.of("innerEntryName", "log.txt", "log.txt.gz", null));
    }

    private static Stream<Arguments> emptyStringParameterProvider() {
        return Stream.of(Arguments.of("nameOfFile2Compress", "", "log.txt.gz", "log.txt"), Arguments.of("nameOfCompressedFile", "log.txt", "", "log.txt"), Arguments.of("innerEntryName", "log.txt", "log.txt.gz", ""));
    }

    @Test
    void asyncCompress_submitsCompressionRunnableAndReturnsFuture() throws RolloverFailure {
        // GIVEN
        String fileToCompress = "raw.log";
        String compressedFile = "raw.log.gz";
        String innerEntryName = "raw.log";
        // WHEN
        Future<?> result = compressor.asyncCompress(fileToCompress, compressedFile, innerEntryName);
        // THEN
        assertSame(mockFuture, result, "The returned Future should be the one provided by the executor");
        verify(mockContext, times(1)).getExecutorService();
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutorService, times(1)).submit(runnableCaptor.capture());
        Runnable submittedRunnable = runnableCaptor.getValue();
        assertNotNull(submittedRunnable, "A Runnable must be submitted to the executor");
        assertTrue(submittedRunnable.getClass().getSimpleName().contains("CompressionRunnable"), "Submitted Runnable should be an instance of CompressionRunnable");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] null {0}")
    @MethodSource("nullParameterProvider")
    void asyncCompress_nullParameter(String nullParamName, String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName) throws Exception {
        // WHEN
        Future<?> result = compressor.asyncCompress(nameOfFile2Compress, nameOfCompressedFile, innerEntryName);
        // THEN
        assertSame(mockFuture, result, "Future must be the one returned by the executor");
        verify(mockContext).getExecutorService();
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutorService).submit(captor.capture());
        Runnable runnable = captor.getValue();
        assertNotNull(runnable);
        // Use reflection to inspect the private fields of CompressionRunnable.
        Class<?> clazz = runnable.getClass();
        Field fSource = clazz.getDeclaredField("nameOfFile2Compress");
        Field fTarget = clazz.getDeclaredField("nameOfCompressedFile");
        Field fInner = clazz.getDeclaredField("innerEntryName");
        fSource.setAccessible(true);
        fTarget.setAccessible(true);
        fInner.setAccessible(true);
        assertEquals(nameOfFile2Compress, fSource.get(runnable), "source file name should be forwarded (may be null)");
        assertEquals(nameOfCompressedFile, fTarget.get(runnable), "compressed file name should be forwarded (may be null)");
        assertEquals(innerEntryName, fInner.get(runnable), "inner entry name should be forwarded (may be null)");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] empty \"{0}\"")
    @MethodSource("emptyStringParameterProvider")
    void asyncCompress_emptyStringParameter(String emptyParamName, String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName) throws Exception {
        // WHEN
        Future<?> result = compressor.asyncCompress(nameOfFile2Compress, nameOfCompressedFile, innerEntryName);
        // THEN
        assertSame(mockFuture, result);
        verify(mockContext).getExecutorService();
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutorService).submit(captor.capture());
        Runnable runnable = captor.getValue();
        assertNotNull(runnable);
        // Reflection checks
        Class<?> clazz = runnable.getClass();
        Field fSource = clazz.getDeclaredField("nameOfFile2Compress");
        Field fTarget = clazz.getDeclaredField("nameOfCompressedFile");
        Field fInner = clazz.getDeclaredField("innerEntryName");
        fSource.setAccessible(true);
        fTarget.setAccessible(true);
        fInner.setAccessible(true);
        assertEquals(nameOfFile2Compress, fSource.get(runnable));
        assertEquals(nameOfCompressedFile, fTarget.get(runnable));
        assertEquals(innerEntryName, fInner.get(runnable));
    }

    // -------------------------------------------------------------------------
    @Test
    void asyncCompress_executorServiceNull_throwsNPE() {
        // GIVEN
        when(mockContext.getExecutorService()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"));
        verify(mockContext).getExecutorService();
    }

    // -------------------------------------------------------------------------
    @Test
    void asyncCompress_executorRejectsSubmission_propagatesException() {
        // GIVEN
        when(mockExecutorService.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("Rejected"));
        // WHEN / THEN
        RejectedExecutionException ex = assertThrows(RejectedExecutionException.class, () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"));
        assertEquals("Rejected", ex.getMessage());
        verify(mockContext).getExecutorService();
        verify(mockExecutorService).submit(any(Runnable.class));
    }

    // -------------------------------------------------------------------------
    @Test
    void asyncCompress_executorThrowsRuntimeException_propagates() {
        // GIVEN
        when(mockExecutorService.submit(any(Runnable.class))).thenThrow(new IllegalStateException("Executor shut down"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"));
        assertEquals("Executor shut down", ex.getMessage());
        verify(mockContext).getExecutorService();
        verify(mockExecutorService).submit(any(Runnable.class));
    }

    // -------------------------------------------------------------------------
    @Test
    void asyncCompress_futureVerification_returnsExactFuture() throws RolloverFailure {
        // GIVEN
        CompletableFuture<Void> completed = CompletableFuture.completedFuture(null);
        // Explicit generic to satisfy Mockito
        Mockito.<Future<?>>when(mockExecutorService.submit(any(Runnable.class))).thenReturn(completed);
        // WHEN
        Future<?> result = compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt");
        // THEN
        assertSame(completed, result, "The exact Future instance from the executor must be returned");
        verify(mockContext).getExecutorService();
        verify(mockExecutorService).submit(any(Runnable.class));
    }

    // -------------------------------------------------------------------------
    @Test
    void asyncCompress_contextNull_throwsNPE() {
        // GIVEN
        compressor.setContext(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"));
        // No interaction with mockContext because it is not set.
    }

    // -------------------------------------------------------------------------
    @Test
    void asyncCompress_compressionRunnableConstructorThrows_propagates() {
        // GIVEN
        // No special stubbing – we rely on the real CompressionRunnable to throw.
        // The executor will not be called because the exception occurs during
        // object construction.
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> compressor.asyncCompress(null, "log.txt.gz", "log.txt"));
        // No executor interaction should have happened.
        verify(mockContext, never()).getExecutorService();
        verify(mockExecutorService, never()).submit(any(Runnable.class));
    }
}
