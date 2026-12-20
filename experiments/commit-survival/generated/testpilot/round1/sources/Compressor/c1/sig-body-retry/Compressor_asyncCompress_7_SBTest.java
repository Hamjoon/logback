package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileUtil;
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
        String srcFile = "srcFile.log";
        String compressedFile = "srcFile.log.gz";
        String innerEntry = "entryName";

        // mock ExecutorService and the Future it returns
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<?> mockFuture = (Future<?>) Mockito.mock(Future.class);
        // the generic submit(Runnable) method returns Future<?>, so we need a generic‑aware stubbing
        Mockito.<Future<?>>when(mockExecutor.submit(Mockito.any(Runnable.class))).thenReturn(mockFuture);

        // mock Context to return the mocked ExecutorService
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);

        // create Compressor and inject the mocked Context
        // Compressor requires a CompressionMode – use GZIP (the typical default)
        Compressor compressor = new Compressor(Compressor.CompressionMode.GZIP);
        compressor.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        Future<?> resultFuture = compressor.asyncCompress(srcFile, compressedFile, innerEntry);

        // ----- assert --------------------------------------------------------
        // the returned Future must be the one supplied by the mock executor
        assertSame("asyncCompress should return the Future from the executor", mockFuture, resultFuture);

        // capture the Runnable submitted to the executor
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        Mockito.verify(mockExecutor).submit(runnableCaptor.capture());
        Runnable submittedRunnable = runnableCaptor.getValue();

        // the Runnable should be an instance of Compressor.CompressionRunnable
        assertTrue("Submitted Runnable should be a CompressionRunnable",
                submittedRunnable.getClass().getSimpleName().contains("CompressionRunnable"));

        // verify that the CompressionRunnable was constructed with the correct arguments
        java.lang.reflect.Field fSrc = submittedRunnable.getClass().getDeclaredField("nameOfFile2Compress");
        java.lang.reflect.Field fDest = submittedRunnable.getClass().getDeclaredField("nameOfCompressedFile");
        java.lang.reflect.Field fEntry = submittedRunnable.getClass().getDeclaredField("innerEntryName");
        fSrc.setAccessible(true);
        fDest.setAccessible(true);
        fEntry.setAccessible(true);

        assertEquals("Source file name should be stored correctly", srcFile, fSrc.get(submittedRunnable));
        assertEquals("Compressed file name should be stored correctly", compressedFile, fDest.get(submittedRunnable));
        assertEquals("Inner entry name should be stored correctly", innerEntry, fEntry.get(submittedRunnable));
    }
}
