package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class RenameUtil_createMissingTargetDirsIfNecessary_4_SBTest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() {
        RenameUtil renameUtil = new RenameUtil();

        // ---------- SUCCESS CASE ----------
        // Simulate that the parent directories can be created (FileUtil returns true)
        File successFile = new File("tmp/success/dir/file.log");
        try (MockedStatic<FileUtil> mocked = Mockito.mockStatic(FileUtil.class)) {
            mocked.when(() -> FileUtil.createMissingParentDirectories(successFile)).thenReturn(true);
            // No exception should be thrown
            renameUtil.createMissingTargetDirsIfNecessary(successFile);
        }

        // ---------- FAILURE CASE ----------
        // Simulate that the parent directories cannot be created (FileUtil returns false)
        File failureFile = new File("tmp/failure/dir/file.log");
        try (MockedStatic<FileUtil> mocked = Mockito.mockStatic(FileUtil.class)) {
            mocked.when(() -> FileUtil.createMissingParentDirectories(failureFile)).thenReturn(false);
            try {
                renameUtil.createMissingTargetDirsIfNecessary(failureFile);
                fail("Expected RolloverFailure to be thrown when parent directories cannot be created");
            } catch (RolloverFailure e) {
                // Verify that the exception message contains the expected text
                assertThat(e.getMessage(),
                        Matchers.containsString("Failed to create parent directories for"));
                // Also verify that the absolute path of the file appears in the message
                assertThat(e.getMessage(),
                        Matchers.containsString(failureFile.getAbsolutePath()));
            }
        }
    }
}
