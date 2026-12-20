package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.fail;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

public class RenameUtil_createMissingTargetDirsIfNecessary_4_SBTest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() {
        // a dummy file – the actual file does not need to exist because we mock FileUtil
        File targetFile = new File("some/parent/dir/target.log");

        // Mock the static method FileUtil.createMissingParentDirectories
        try (MockedStatic<FileUtil> mocked = Mockito.mockStatic(FileUtil.class)) {
            // first call returns true (directories created), second call returns false (failure)
            mocked.when(() -> FileUtil.createMissingParentDirectories(Mockito.any(File.class)))
                  .thenReturn(true, false);

            RenameUtil renameUtil = new RenameUtil();

            // ---- successful case -------------------------------------------------
            // should complete without throwing
            renameUtil.createMissingTargetDirsIfNecessary(targetFile);

            // ---- failure case ----------------------------------------------------
            try {
                renameUtil.createMissingTargetDirsIfNecessary(targetFile);
                fail("Expected RolloverFailure to be thrown when parent directories cannot be created");
            } catch (RolloverFailure e) {
                // verify that the exception message contains the absolute path of the target file
                assertThat(e.getMessage(), containsString(targetFile.getAbsolutePath()));
            }

            // Verify that the static method was invoked exactly twice (once per call above)
            mocked.verify(() -> FileUtil.createMissingParentDirectories(Mockito.any(File.class)),
                         Mockito.times(2));
        }
    }
}
