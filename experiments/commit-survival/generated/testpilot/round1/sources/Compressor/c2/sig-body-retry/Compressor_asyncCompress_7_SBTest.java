package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.CompressionMode;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class Compressor_asyncCompress_7_SBTest {

    @Test
    public void testAsyncCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Context that supplies an ExecutorService
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        Future<?> mockFuture = Mockito.mock(Future.class);

        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        // use a generic-aware any() matcher to avoid type‑capture problems
        Mockito.when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(mockFuture);

        // create the Compressor with a valid CompressionMode and inject the mocked context
        Compressor compressor = new Compressor(CompressionMode.GZIP);
        compressor.setContext(mockContext);

        String srcFile = "srcFile.log";
        String compressedFile = "destFile.zip";
        String innerEntry = "innerEntry";

        // ----- act -----------------------------------------------------------
        Future<?> returnedFuture = compressor.asyncCompress(srcFile, compressedFile, innerEntry);

        // ----- assert --------------------------------------------------------
        // verify that the executor's submit method was called exactly once
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        Mockito.verify(mockExecutor, Mockito.times(1)).submit(runnableCaptor.capture());

        Runnable submittedRunnable = runnableCaptor.getValue();

        // the runnable should be an instance of the inner class Compressor.CompressionRunnable
        assertTrue("Submitted runnable should be a CompressionRunnable",
                submittedRunnable.getClass().getName().endsWith("Compressor$CompressionRunnable"));

        // inspect the private fields of the CompressionRunnable to ensure they were set correctly
        java.lang.reflect.Field fSrc = submittedRunnable.getClass().getDeclaredField("nameOfFile2Compress");
        java.lang.reflect.Field fDest = submittedRunnable.getClass().getDeclaredField("nameOfCompressedFile");
        java.lang.reflect.Field fEntry = submittedRunnable.getClass().getDeclaredField("innerEntryName");
        fSrc.setAccessible(true);
        fDest.setAccessible(true);
        fEntry.setAccessible(true);

        assertEquals("Source file name not stored correctly", srcFile, fSrc.get(submittedRunnable));
        assertEquals("Compressed file name not stored correctly", compressedFile, fDest.get(submittedRunnable));
        assertEquals("Inner entry name not stored correctly", innerEntry, fEntry.get(submittedRunnable));

        // the Future returned by asyncCompress should be the same one supplied by the mock executor
        assertSame("Returned Future should be the one from the executor", mockFuture, returnedFuture);
    }
}
