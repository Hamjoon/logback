package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Compressor_createMissingTargetDirsIfNecessary_5_SBTest {

    /**
     * Tests that {@link Compressor#createMissingTargetDirsIfNecessary(File)} does not add an error
     * when {@link FileUtil#createMissingParentDirectories(File)} returns {@code true},
     * and that it adds an appropriate error message when the call returns {@code false}.
     */
    @Test
    public void testCreateMissingTargetDirsIfNecessary() {
        // --------------------------------------------------------------------
        // Arrange – a Compressor that records error messages instead of using the
        // real ContextAwareBase implementation.
        // --------------------------------------------------------------------
        class TestCompressor extends Compressor {
            final List<String> errorMessages = new ArrayList<>();

            // Compressor requires a CompressionMode argument in its constructor.
            TestCompressor() {
                super(CompressionMode.GZIP); // any valid mode works for the test
            }

            @Override
            public void addError(String msg) {
                errorMessages.add(msg);
            }
        }

        TestCompressor compressor = new TestCompressor();
        // a dummy context is required by ContextAwareBase; it does not affect the test
        compressor.setContext(new ContextBase());

        // Use a dummy file – its existence is irrelevant because FileUtil is mocked.
        File dummyFile = new File("some/nonexistent/path/file.txt");

        // --------------------------------------------------------------------
        // Act & Assert – success path (FileUtil returns true)
        // --------------------------------------------------------------------
        try (MockedStatic<FileUtil> mocked = Mockito.mockStatic(FileUtil.class)) {
            mocked.when(() -> FileUtil.createMissingParentDirectories(dummyFile)).thenReturn(true);

            compressor.createMissingTargetDirsIfNecessary(dummyFile);

            // No error should have been recorded.
            assertTrue("No errors should be added when directory creation succeeds",
                    compressor.errorMessages.isEmpty());
        }

        // --------------------------------------------------------------------
        // Act & Assert – failure path (FileUtil returns false)
        // --------------------------------------------------------------------
        try (MockedStatic<FileUtil> mocked = Mockito.mockStatic(FileUtil.class)) {
            mocked.when(() -> FileUtil.createMissingParentDirectories(dummyFile)).thenReturn(false);

            compressor.createMissingTargetDirsIfNecessary(dummyFile);

            // Exactly one error should have been recorded.
            assertEquals("One error should be added when directory creation fails",
                    1, compressor.errorMessages.size());

            String expectedMessagePart = "Failed to create parent directories for [" + dummyFile.getAbsolutePath() + "]";
            assertTrue("Error message should contain the expected text",
                    compressor.errorMessages.get(0).contains(expectedMessagePart));
        }
    }
}
