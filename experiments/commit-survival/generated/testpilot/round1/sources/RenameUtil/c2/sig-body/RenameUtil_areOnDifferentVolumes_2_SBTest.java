package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.rolling.helper.FileStoreUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

/**
 * Tests {@link RenameUtil#areOnDifferentVolumes(File, File)}.
 *
 * The test verifies the happy‑path where:
 * <ul>
 *   <li>the runtime is JDK 7 or higher,</li>
 *   <li>the target file's parent directory exists, and</li>
 *   <li>{@link FileStoreUtil#areOnSameFileStore(File, File)} reports that the source and target are on different file stores.</li>
 * </ul>
 * In this situation the method must return {@code true}.
 */
public class RenameUtil_areOnDifferentVolumes_2_SBTest {

    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // -----------------------------------------------------------------
        // 1. Prepare temporary source and target files.
        // -----------------------------------------------------------------
        File srcFile = File.createTempFile("src", ".log");
        srcFile.deleteOnExit();

        // Create a temporary directory that will act as the target's parent.
        File targetParent = new File(srcFile.getParentFile(), "targetParent");
        assertTrue("Failed to create target parent directory", targetParent.mkdir());
        targetParent.deleteOnExit();

        // The target file itself does not need to exist; only its parent must.
        File targetFile = new File(targetParent, "target.log");
        targetFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Mock static collaborators:
        //    - EnvUtil.isJDK7OrHigher() → true
        //    - FileStoreUtil.areOnSameFileStore(...) → false (different volumes)
        // -----------------------------------------------------------------
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fsMock = Mockito.mockStatic(FileStoreUtil.class)) {

            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(srcFile, targetParent))
                  .thenReturn(false); // different file stores

            // -----------------------------------------------------------------
            // 3. Invoke the method under test.
            // -----------------------------------------------------------------
            Boolean result = RenameUtil.areOnDifferentVolumes(srcFile, targetFile);

            // -----------------------------------------------------------------
            // 4. Verify the outcome.
            // -----------------------------------------------------------------
            assertNotNull("Result should not be null", result);
            assertTrue("Expected different volumes (true) but got false", result);
        }
    }
}
