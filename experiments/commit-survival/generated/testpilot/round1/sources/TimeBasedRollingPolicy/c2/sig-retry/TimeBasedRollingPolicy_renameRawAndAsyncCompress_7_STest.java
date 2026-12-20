package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code renameRawAndAsyncCompress} method of {@link TimeBasedRollingPolicy}.
 */
public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_STest {

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // ----- set‑up a temporary raw file ------------------------------------
        File tempDir = new File(System.getProperty("java.io.tmpdir"));
        File rawFile = new File(tempDir, "test.log");
        assertTrue("Unable to create raw file", rawFile.createNewFile());

        // ----- create and configure the policy ---------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // a pattern that resolves to the same directory; the exact pattern is not
        // important for this test – we only need a valid pattern string.
        policy.setFileNamePattern("test.%d{yyyy-MM-dd}.log.gz");
        // request gzip compression so the async path is exercised
        policy.setCompressionMode(CompressionMode.GZIP);
        policy.start();

        // ----- inject a mock Compressor ----------------------------------------
        Compressor mockCompressor = Mockito.mock(Compressor.class);
        @SuppressWarnings("unchecked")
        Future<Object> dummyFuture = (Future<Object>) mock(Future.class);
        when(mockCompressor.compress(anyString(), anyString())).thenReturn(dummyFuture);

        // The compressor field is private; set it via reflection.
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(policy, mockCompressor);

        // ----- invoke the method under test ------------------------------------
        String compressedFileName = rawFile.getName() + ".gz"; // e.g. "test.log.gz"
        Future<?> resultFuture = policy.renameRawAndAsyncCompress(rawFile.getAbsolutePath(),
                                                                compressedFileName);

        // ----- verify behaviour ------------------------------------------------
        // The method should have delegated to the compressor with raw and compressed names.
        verify(mockCompressor, times(1))
                .compress(eq(rawFile.getAbsolutePath()), eq(compressedFileName));

        // The returned Future must be the one supplied by the mock compressor.
        assertSame("The returned Future should be the mock's Future", dummyFuture, resultFuture);
    }
}
