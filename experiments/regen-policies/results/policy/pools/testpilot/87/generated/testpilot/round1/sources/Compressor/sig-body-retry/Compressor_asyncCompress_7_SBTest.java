package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Compressor_asyncCompress_7_SBTest {

    @Test
    public void testAsyncCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Logback Context to supply a controllable ExecutorService
        Context mockContext = mock(Context.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);

        // make the executor return a completed future when submit is called
        Future<?> completedFuture = CompletableFuture.completedFuture(null);
        // explicit cast avoids generic‑type inference problems with Mockito
        when(mockExecutor.submit(any(Runnable.class))).thenReturn((Future<?>) completedFuture);
        when(mockContext.getExecutorService()).thenReturn(mockExecutor);

        // create the Compressor under test and inject the mocked context
        // Compressor requires a CompressionMode; use a sensible default
        Compressor compressor = new Compressor(Compressor.CompressionMode.GZIP);
        compressor.setContext(mockContext);

        // dummy arguments – the test does not touch the file system because the
        // runnable is never executed (the mock executor returns the future directly)
        String fileToCompress = "dummy.txt";
        String compressedFile = "dummy.zip";
        String innerEntryName = "inner";

        // ----- act -----------------------------------------------------------
        Future<?> resultFuture = compressor.asyncCompress(fileToCompress, compressedFile, innerEntryName);

        // ----- assert ---------------------------------------------------------
        // the future returned by asyncCompress must be the one supplied by the mock executor
        assertSame("asyncCompress should return the Future from the executor",
                completedFuture, resultFuture);

        // verify that the executor's submit method was called exactly once
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor, times(1)).submit(runnableCaptor.capture());

        // the submitted runnable must be an instance of Compressor.CompressionRunnable
        Runnable submittedRunnable = runnableCaptor.getValue();
        assertNotNull("Submitted runnable must not be null", submittedRunnable);
        // The inner class may be private; we check its name instead of its type
        String runnableClassName = submittedRunnable.getClass().getSimpleName();
        assertTrue("Submitted runnable should be a CompressionRunnable",
                runnableClassName.contains("CompressionRunnable"));
    }
}
