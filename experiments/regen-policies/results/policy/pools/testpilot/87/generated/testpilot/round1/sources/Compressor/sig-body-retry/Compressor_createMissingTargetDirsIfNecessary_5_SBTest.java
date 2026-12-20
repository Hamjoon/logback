package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class Compressor_createMissingTargetDirsIfNecessary_5_SBTest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // a concrete Compressor implementation for testing
        Compressor realCompressor = new Compressor(CompressionMode.GZIP) {
            @Override
            public void compress(File src, File dest) {
                // no‑op
            }
        };
        // spy so we can verify calls to protected addError()
        Compressor compressorSpy = Mockito.spy(realCompressor);

        File fileSuccess = new File("tmp/success/target.txt");
        File fileFailure = new File("tmp/failure/target.txt");

        // ----- act & assert (success case) ------------------------------------
        try (MockedStatic<FileUtil> mocked = mockStatic(FileUtil.class)) {
            mocked.when(() -> FileUtil.createMissingParentDirectories(fileSuccess))
                  .thenReturn(true);

            compressorSpy.createMissingTargetDirsIfNecessary(fileSuccess);

            // no error should be reported
            verify(compressorSpy, never()).addError(anyString());
        }

        // reset interactions before the next scenario
        reset(compressorSpy);

        // ----- act & assert (failure case) ------------------------------------
        try (MockedStatic<FileUtil> mocked = mockStatic(FileUtil.class)) {
            mocked.when(() -> FileUtil.createMissingParentDirectories(fileFailure))
                  .thenReturn(false);

            compressorSpy.createMissingTargetDirsIfNecessary(fileFailure);

            // an error must be added with the expected message
            String expectedMsg = "Failed to create parent directories for [" + fileFailure.getAbsolutePath() + "]";
            verify(compressorSpy, times(1)).addError(eq(expectedMsg));
        }
    }
}
