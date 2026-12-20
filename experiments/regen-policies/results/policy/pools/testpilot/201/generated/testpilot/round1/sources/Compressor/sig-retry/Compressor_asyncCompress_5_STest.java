package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class Compressor_asyncCompress_5_STest {

    @Test
    public void testAsyncCompress() throws Exception {
        // test data
        final String src = "srcFile.txt";
        final String dest = "destFile.zip";
        final String entry = "innerEntry";

        // Create a concrete Compressor that overrides compress so we can verify the call.
        // The Compressor constructor requires a CompressionMode; we use GZIP (any valid mode works).
        Compressor compressor = Mockito.spy(new Compressor(CompressionMode.GZIP) {
            @Override
            public void compress(String nameOfFile2Compress,
                                 String nameOfCompressedFile,
                                 String innerEntryName) throws RolloverFailure {
                // Verify that the parameters are passed correctly.
                assertEquals(src, nameOfFile2Compress);
                assertEquals(dest, nameOfCompressedFile);
                assertEquals(entry, innerEntryName);
                // No real compression – just a no‑op.
            }
        });

        // Invoke the method under test.
        Future<?> future = compressor.asyncCompress(src, dest, entry);

        // Wait for the asynchronous task to finish (with a reasonable timeout).
        future.get(5, TimeUnit.SECONDS);

        // Verify that compress was called exactly once with the expected arguments.
        Mockito.verify(compressor, Mockito.times(1)).compress(src, dest, entry);

        // The future should be completed.
        assertTrue("Future should be done after get()", future.isDone());
    }
}
