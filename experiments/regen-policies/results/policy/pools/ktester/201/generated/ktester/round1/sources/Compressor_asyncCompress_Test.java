package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.RejectedExecutionException;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Compressor_asyncCompress_Test {

    // ---------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ExecutorService mockExecutorService;

    @Mock
    Future<?> mockFuture;

    // the object under test
    Compressor compressor;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the compressor with a non‑null compression mode.
        // The concrete value does not matter for asyncCompress.
        compressor = new Compressor(CompressionMode.GZ);
        // Inject the mocked Context (ContextAwareBase provides setContext()).
        compressor.setContext(mockContext);
        // Stub the context to return the mocked executor service.
        when(mockContext.getExecutorService()).thenReturn(mockExecutorService);
        // Stub the executor service to return the mocked future when any Runnable is submitted.
        // The generic type of submit() is Future<?>, so we need an unchecked cast here.
        when(mockExecutorService.submit(any(Runnable.class))).thenReturn((Future) mockFuture);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        // MockitoExtension already resets @Mock fields, but explicit reset makes the intent clear.
        reset(mockContext, mockExecutorService, mockFuture);
    }

    /**
     * Supplies the three permutations where exactly one argument is {@code null}.
     */
    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(
                // null original file name
                Arguments.of("nameOfFile2Compress", null, "log.txt.gz", "log.txt"),
                // null compressed file name
                Arguments.of("nameOfCompressedFile", "log.txt", null, "log.txt"),
                // null inner entry name
                Arguments.of("innerEntryName", "log.txt", "log.txt.gz", null)
        );
    }

    @Test
    void asyncCompress_submitsRunnableAndReturnsFuture() throws RolloverFailure, Exception {
        // GIVEN
        String sourceFile = "log.txt";
        String targetFile = "log.txt.gz";
        String entryName = "log.txt";
        // WHEN
        Future<?> result = compressor.asyncCompress(sourceFile, targetFile, entryName);
        // THEN
        assertSame(mockFuture, result, "asyncCompress should return the Future from ExecutorService.submit");
        // Capture the Runnable submitted to the executor.
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutorService, times(1)).submit(runnableCaptor.capture());
        Runnable submittedRunnable = runnableCaptor.getValue();
        assertNotNull(submittedRunnable, "A Runnable must be submitted to the executor");
        // The runnable must be an instance of the package‑private inner class
        // Compressor$CompressionRunnable.  Use reflection to inspect its fields.
        Class<?> runnableClass = Class.forName("ch.qos.logback.core.rolling.helper.Compressor$CompressionRunnable");
        assertEquals(runnableClass, submittedRunnable.getClass(), "Submitted Runnable should be a CompressionRunnable");
        // Access the three constructor‑assigned fields.
        java.lang.reflect.Field fOriginal = runnableClass.getDeclaredField("nameOfFile2Compress");
        java.lang.reflect.Field fCompressed = runnableClass.getDeclaredField("nameOfCompressedFile");
        java.lang.reflect.Field fEntry = runnableClass.getDeclaredField("innerEntryName");
        fOriginal.setAccessible(true);
        fCompressed.setAccessible(true);
        fEntry.setAccessible(true);
        assertEquals(sourceFile, fOriginal.get(submittedRunnable));
        assertEquals(targetFile, fCompressed.get(submittedRunnable));
        assertEquals(entryName, fEntry.get(submittedRunnable));
    }

    /**
     * Ensures that a {@link RejectedExecutionException} thrown by the executor
     * during {@code submit} is propagated unchanged.
     */
    @Test
    void asyncCompress_executorSubmitRejectedExecutionException_isPropagated() {
        // GIVEN
        when(mockExecutorService.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("rejected"));
        // WHEN / THEN
        assertThrows(RejectedExecutionException.class,
                () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"),
                "RejectedExecutionException should be propagated");
    }

    /**
     * Verifies that a {@code null} {@link Context} leads to a {@link NullPointerException}
     * when {@code asyncCompress} tries to obtain the executor service.
     */
    @Test
    void asyncCompress_nullContext_throwsNullPointerException() {
        // GIVEN
        // explicitly remove the context
        compressor.setContext(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"),
                "Calling asyncCompress with a null Context should throw NPE");
    }

    /**
     * Simulates a {@link Context} whose {@code getExecutorService()} method throws
     * a runtime exception.  The exception must be propagated unchanged.
     */
    @Test
    void asyncCompress_contextGetExecutorServiceThrowsRuntimeException_isPropagated() {
        // GIVEN
        when(mockContext.getExecutorService()).thenThrow(new IllegalStateException("executor not available"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"));
        assertEquals("executor not available", ex.getMessage());
    }

    /**
     * Verifies that an unexpected runtime exception from {@code ExecutorService.submit}
     * (e.g., {@link NullPointerException}) is propagated unchanged.
     */
    @Test
    void asyncCompress_executorSubmitThrowsUnexpectedRuntimeException_isPropagated() {
        // GIVEN
        when(mockExecutorService.submit(any(Runnable.class))).thenThrow(new NullPointerException("unexpected NPE"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> compressor.asyncCompress("log.txt", "log.txt.gz", "log.txt"));
        assertEquals("unexpected NPE", ex.getMessage());
    }

    /**
     * Parameterized test that verifies that {@code asyncCompress} does not validate its
     * String arguments.  For each {@code null} argument the method should still submit
     * a runnable and return the mocked {@link Future}.
     */
    @ParameterizedTest(name = "{index} => nullParam={0}")
    @MethodSource("nullArgumentProvider")
    void asyncCompress_nullArguments_areAccepted(String nullParamName,
                                                 String nameOfFile2Compress,
                                                 String nameOfCompressedFile,
                                                 String innerEntryName) throws Exception {
        // WHEN
        Future<?> result = compressor.asyncCompress(nameOfFile2Compress, nameOfCompressedFile, innerEntryName);
        // THEN
        assertSame(mockFuture, result, "Future returned must be the mocked one");
        // Capture and inspect the runnable to ensure the null argument is present.
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutorService, times(1)).submit(runnableCaptor.capture());
        Runnable submittedRunnable = runnableCaptor.getValue();
        Class<?> runnableClass = Class.forName("ch.qos.logback.core.rolling.helper.Compressor$CompressionRunnable");
        java.lang.reflect.Field fOriginal = runnableClass.getDeclaredField("nameOfFile2Compress");
        java.lang.reflect.Field fCompressed = runnableClass.getDeclaredField("nameOfCompressedFile");
        java.lang.reflect.Field fEntry = runnableClass.getDeclaredField("innerEntryName");
        fOriginal.setAccessible(true);
        fCompressed.setAccessible(true);
        fEntry.setAccessible(true);
        assertEquals(nameOfFile2Compress, fOriginal.get(submittedRunnable), "Original file name should match (may be null)");
        assertEquals(nameOfCompressedFile, fCompressed.get(submittedRunnable), "Compressed file name should match (may be null)");
        assertEquals(innerEntryName, fEntry.get(submittedRunnable), "Inner entry name should match (may be null)");
    }
}