package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_STest {

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory and a raw log file inside it
        Path tempDir = Files.createTempDirectory("tbrpTest");
        Path rawPath = Files.createFile(tempDir.resolve("raw.log"));
        Files.write(rawPath, "log‑line".getBytes());

        File rawFile = rawPath.toFile();
        assertTrue("raw file must exist before the test", rawFile.exists());

        // instantiate the policy and configure it for *no* compression
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);
        // a file name pattern is required for the policy to start correctly
        policy.setFileNamePattern(tempDir.resolve("archived-%d{yyyy-MM-dd}.log").toString());
        // disable async compression
        policy.setCompressionMode(CompressionMode.NONE);
        policy.start();                      // initialise internal state

        // ----- act -----------------------------------------------------------
        // invoke the method under test
        Future<?> future = policy.renameRawAndAsyncCompress(rawFile.getAbsolutePath(), null);

        // ----- assert --------------------------------------------------------
        // with compression mode NONE the method should return null and must not
        // delete or move the original file.
        assertNull("When compression mode is NONE the returned Future must be null", future);
        assertTrue("Raw file must still exist after renameRawAndAsyncCompress with NONE mode", rawFile.exists());

        // ----- cleanup -------------------------------------------------------
        rawFile.delete();
        tempDir.toFile().delete();
    }
}
