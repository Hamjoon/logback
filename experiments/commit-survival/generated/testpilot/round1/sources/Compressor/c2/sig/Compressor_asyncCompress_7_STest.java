package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class Compressor_asyncCompress_7_STest {

    @Test
    public void testAsyncCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary source file with some content
        File source = File.createTempFile("compressor-test-src", ".txt");
        source.deleteOnExit();
        try (FileWriter fw = new FileWriter(source)) {
            fw.write("The quick brown fox jumps over the lazy dog");
        }

        // destination file (compressed). Use .gz to trigger GZIP compression.
        File dest = File.createTempFile("compressor-test-dst", ".gz");
        dest.deleteOnExit();

        // ensure destination does not exist before compression
        assertTrue("Destination file should be deleted before test", dest.delete());

        // create and configure the Compressor
        Compressor compressor = new Compressor();
        compressor.setContext(new ContextBase()); // needed for status handling

        // ----- act -----------------------------------------------------------
        Future<?> future = compressor.asyncCompress(
                source.getAbsolutePath(),
                dest.getAbsolutePath(),
                null); // innerEntryName not used for GZIP

        // wait for the asynchronous task to finish (max 5 seconds)
        future.get(5, TimeUnit.SECONDS);

        // ----- assert --------------------------------------------------------
        // the future must be completed and not cancelled
        assertTrue("Future should be done", future.isDone());
        assertFalse("Future should not be cancelled", future.isCancelled());

        // the compressed file must now exist
        assertTrue("Compressed file should exist after asyncCompress", dest.exists());

        // the compressed file should be smaller than the original (gzip reduces size for plain text)
        assertTrue("Compressed file should be smaller than source",
                dest.length() < source.length());

        // clean‑up (in finally would be better, but JUnit will delete temp files on exit)
        FileUtil.deleteFile(source);
        FileUtil.deleteFile(dest);
    }
}
