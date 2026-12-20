package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.RejectedExecutionException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Compressor_asyncCompress_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ExecutorService mockExecutorService;

    @Mock
    Future<?> mockFuture;

    // system under test
    Compressor compressor;

    @BeforeEach
    void setupBeforeEach() {
        // Create the compressor with a concrete compression mode (any non‑null value works)
        compressor = new Compressor(CompressionMode.GZ);
        // Wire the mocked Context into the compressor (ContextAwareBase provides setContext)
        compressor.setContext(mockContext);
        // Stub the context to return the mocked executor service
        when(mockContext.getExecutorService()).thenReturn(mockExecutorService);
        // Stub the executor service to return a mocked Future when a Runnable is submitted
        // Use explicit generic type to avoid capture issues
        Mockito.<Future<?>>when(mockExecutorService.submit(any(Runnable.class))).thenReturn(mockFuture);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions with the mocks
        verifyNoMoreInteractions(mockContext, mockExecutorService, mockFuture);
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, "log.txt.gz", "log.txt"), Arguments.of("log.txt", null, "log.txt"), Arguments.of("log.txt", "log.txt.gz", null), Arguments.of(null, null, null));
    }

    // -----------------------------------------------------------------------
//     @Test
//     void asyncCompress_submitsCompressionRunnableAndReturnsFuture() throws RolloverFailure {
//         // GIVEN
//         String nameOfFile2Compress = "raw.log";
//         String nameOfCompressedFile = "raw.log.gz";
//         String innerEntryName = "raw.log";
//         // WHEN
//         Future<?> returnedFuture = compressor.asyncCompress(nameOfFile2Compress, nameOfCompressedFile, innerEntryName);
//         // THEN
//         assertSame(mockFuture, returnedFuture, "asyncCompress should return the Future from the executor");
//         ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
//         verify(mockExecutorService).submit(runnableCaptor.capture());
//         Runnable submittedRunnable = runnableCaptor.getValue();
//         assertNotNull(submittedRunnable, "A Runnable must be submitted to the executor");
//         // The submitted Runnable should be an instance of the private inner class CompressionRunnable.
//         assertTrue(submittedRunnable.getClass().getSimpleName().contains("CompressionRunnable"), "Submitted Runnable should be a CompressionRunnable");
//         // Verify that the runnable holds the three arguments unchanged.
//         Class<?> innerClass = submittedRunnable.getClass();
//         Field f1 = innerClass.getDeclaredField("nameOfFile2Compress");
//         Field f2 = innerClass.getDeclaredField("nameOfCompressedFile");
//         Field f3 = innerClass.getDeclaredField("innerEntryName");
//         f1.setAccessible(true);
//         f2.setAccessible(true);
//         f3.setAccessible(true);
//         assertEquals(nameOfFile2Compress, f1.get(submittedRunnable));
//         assertEquals(nameOfCompressedFile, f2.get(submittedRunnable));
//         assertEquals(innerEntryName, f3.get(submittedRunnable));
//     }

    @ParameterizedTest(name = "null argument case {index}")
    @MethodSource("nullArgumentProvider")
    void asyncCompress_nullArguments_throwsNPE(String src, String dst, String entry) {
        // GIVEN – arguments supplied by the provider
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressor.asyncCompress(src, dst, entry), "Passing null arguments should result in NullPointerException");
        // No interaction with executor service should have happened
        verify(mockContext).getExecutorService();
        verifyNoInteractions(mockExecutorService);
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_executorReturnsNullFuture_propagatesNull() throws Exception {
        // GIVEN
        Mockito.<Future<?>>when(mockExecutorService.submit(any(Runnable.class))).thenReturn(null);
        String src = "log.txt";
        String dst = "log.txt.gz";
        String entry = "log.txt";
        // WHEN
        Future<?> result = compressor.asyncCompress(src, dst, entry);
        // THEN
        assertNull(result, "When executor returns null, asyncCompress should return null");
        verify(mockExecutorService).submit(any(Runnable.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_executorThrowsRuntimeException_propagates() {
        // GIVEN
        RuntimeException ex = new RuntimeException("boom");
        when(mockExecutorService.submit(any(Runnable.class))).thenThrow(ex);
        String src = "log.txt";
        String dst = "log.txt.gz";
        String entry = "log.txt";
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> compressor.asyncCompress(src, dst, entry));
        assertSame(ex, thrown, "The RuntimeException thrown by the executor must propagate");
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_emptyAndWhitespaceStrings_areAccepted() throws Exception {
        // GIVEN
        String src = "";
        String dst = "   ";
        String entry = "\t";
        // WHEN
        Future<?> result = compressor.asyncCompress(src, dst, entry);
        // THEN
        assertSame(mockFuture, result);
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutorService).submit(captor.capture());
        Runnable runnable = captor.getValue();
        // Verify internal fields via reflection
        Class<?> innerClass = runnable.getClass();
        Field f1 = innerClass.getDeclaredField("nameOfFile2Compress");
        Field f2 = innerClass.getDeclaredField("nameOfCompressedFile");
        Field f3 = innerClass.getDeclaredField("innerEntryName");
        f1.setAccessible(true);
        f2.setAccessible(true);
        f3.setAccessible(true);
        assertEquals(src, f1.get(runnable));
        assertEquals(dst, f2.get(runnable));
        assertEquals(entry, f3.get(runnable));
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_specialCharactersInFileNames_arePreserved() throws Exception {
        // GIVEN
        String src = "log_ß_文件.txt";
        String dst = "log_ß_文件.txt.gz";
        String entry = "log_ß_文件.txt";
        // WHEN
        Future<?> result = compressor.asyncCompress(src, dst, entry);
        // THEN
        assertSame(mockFuture, result);
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutorService).submit(captor.capture());
        Runnable runnable = captor.getValue();
        // Verify internal fields via reflection
        Class<?> innerClass = runnable.getClass();
        Field f1 = innerClass.getDeclaredField("nameOfFile2Compress");
        Field f2 = innerClass.getDeclaredField("nameOfCompressedFile");
        Field f3 = innerClass.getDeclaredField("innerEntryName");
        f1.setAccessible(true);
        f2.setAccessible(true);
        f3.setAccessible(true);
        assertEquals(src, f1.get(runnable));
        assertEquals(dst, f2.get(runnable));
        assertEquals(entry, f3.get(runnable));
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_nullExecutorService_throwsNPE() {
        // GIVEN
        when(mockContext.getExecutorService()).thenReturn(null);
        String src = "log.txt";
        String dst = "log.txt.gz";
        String entry = "log.txt";
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> compressor.asyncCompress(src, dst, entry));
        assertNotNull(npe, "Calling submit on a null ExecutorService should cause NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_nullContext_throwsNPE() {
        // GIVEN
        Compressor compressorNoContext = new Compressor(CompressionMode.GZ);
        // Do NOT set any context – the inherited context field stays null
        String src = "log.txt";
        String dst = "log.txt.gz";
        String entry = "log.txt";
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> compressorNoContext.asyncCompress(src, dst, entry));
        assertNotNull(npe, "Accessing context when it is null should cause NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_executorThrowsRejectedExecutionException_propagates() {
        // GIVEN
        RejectedExecutionException rex = new RejectedExecutionException("shutdown");
        when(mockExecutorService.submit(any(Runnable.class))).thenThrow(rex);
        String src = "log.txt";
        String dst = "log.txt.gz";
        String entry = "log.txt";
        // WHEN / THEN
        RejectedExecutionException thrown = assertThrows(RejectedExecutionException.class, () -> compressor.asyncCompress(src, dst, entry));
        assertSame(rex, thrown, "RejectedExecutionException must propagate unchanged");
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_compressionRunnableThrowsRolloverFailure_propagates() {
        // GIVEN
        // Use a filename that (according to the real implementation) is likely to cause
        // a RolloverFailure – a non‑existent source file.
        String src = "nonexistent_file_12345.txt";
        String dst = "nonexistent_file_12345.txt.gz";
        String entry = "nonexistent_file_12345.txt";
        // WHEN / THEN
        assertThrows(RolloverFailure.class, () -> compressor.asyncCompress(src, dst, entry), "A RolloverFailure from the CompressionRunnable constructor must propagate");
        // Verify that submit was never invoked
        verify(mockContext).getExecutorService();
        verifyNoInteractions(mockExecutorService);
    }

    // -----------------------------------------------------------------------
    @Test
    void asyncCompress_compressionRunnableThrowsRuntimeException_propagates() {
        // GIVEN
        // Provide an illegal inner entry name that triggers a RuntimeException in the
        // CompressionRunnable constructor (the exact trigger depends on the implementation;
        // here we use a string containing a null character which many file APIs reject).
        String src = "log.txt";
        String dst = "log.txt.gz";
        String entry = "log\u0000.txt";
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> compressor.asyncCompress(src, dst, entry), "A RuntimeException from the CompressionRunnable constructor must propagate");
        // Verify that submit was never called because construction failed
        verify(mockContext).getExecutorService();
        verifyNoInteractions(mockExecutorService);
    }
}