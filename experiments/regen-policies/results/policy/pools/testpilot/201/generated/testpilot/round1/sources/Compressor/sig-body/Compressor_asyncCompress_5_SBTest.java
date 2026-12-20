package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Compressor_asyncCompress_5_SBTest {

    @Test
    public void testAsyncCompress() throws Exception {
        // Arrange – create mocks
        Context mockContext = mock(Context.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture = (Future<Object>) mock(Future.class);

        // The context must return the mocked executor service
        when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        // The executor must return the mocked future when any Runnable is submitted
        when(mockExecutor.submit(any(Runnable.class))).thenReturn(mockFuture);

        // Create the Compressor under test and inject the mocked context
        Compressor compressor = new Compressor();
        compressor.setContext(mockContext);

        // Act – invoke asyncCompress
        String src = "srcFile.log";
        String dst = "dstFile.log.gz";
        String entry = "innerEntry";
        Future<?> resultFuture = compressor.asyncCompress(src, dst, entry);

        // Assert – the returned Future is the one supplied by the executor
        assertSame("The future returned by asyncCompress should be the executor's future", mockFuture, resultFuture);

        // Verify that submit was called exactly once
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor, times(1)).submit(runnableCaptor.capture());

        // The submitted Runnable should be an instance of Compressor.CompressionRunnable
        Runnable submittedRunnable = runnableCaptor.getValue();
        Class<?> compressionRunnableClass = Class.forName("ch.qos.logback.core.rolling.helper.Compressor$CompressionRunnable");
        assertTrue("Submitted runnable must be a CompressionRunnable",
                compressionRunnableClass.isInstance(submittedRunnable));

        // (Optional) Verify that the CompressionRunnable holds the correct constructor arguments.
        // Since the fields are private we use reflection to inspect them.
        java.lang.reflect.Field srcField = compressionRunnableClass.getDeclaredField("nameOfFile2Compress");
        java.lang.reflect.Field dstField = compressionRunnableClass.getDeclaredField("nameOfCompressedFile");
        java.lang.reflect.Field entryField = compressionRunnableClass.getDeclaredField("innerEntryName");
        srcField.setAccessible(true);
        dstField.setAccessible(true);
        entryField.setAccessible(true);
        assertEquals(src, srcField.get(submittedRunnable));
        assertEquals(dst, dstField.get(submittedRunnable));
        assertEquals(entry, entryField.get(submittedRunnable));
    }
}
