package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileStoreUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SBDTest {

    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // Prepare temporary source file
        File srcFile = File.createTempFile("src", ".log");
        srcFile.deleteOnExit();

        // Target file in the same directory (same volume)
        File targetFileSameVol = new File(srcFile.getParentFile(), "targetSameVol.log");
        targetFileSameVol.deleteOnExit();

        // Target file in a (hypothetical) different volume – we reuse the same directory
        // because we will mock the FileStoreUtil call to simulate a different volume.
        File targetFileDiffVol = new File(srcFile.getParentFile(), "targetDiffVol.log");
        targetFileDiffVol.deleteOnExit();

        // Mock static helpers
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fsMock = Mockito.mockStatic(FileStoreUtil.class)) {

            // Pretend we are running on JDK7 or higher
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);

            // ---- Same volume scenario ----
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(srcFile, targetFileSameVol.getParentFile()))
                  .thenReturn(true); // same file store

            Boolean resultSameVol = RenameUtil.areOnDifferentVolumes(srcFile, targetFileSameVol);
            assertNotNull("Result should not be null when parent exists", resultSameVol);
            assertFalse("Files on the same volume should return false", resultSameVol);

            // ---- Different volume scenario ----
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(srcFile, targetFileDiffVol.getParentFile()))
                  .thenReturn(false); // different file store

            Boolean resultDiffVol = RenameUtil.areOnDifferentVolumes(srcFile, targetFileDiffVol);
            assertNotNull("Result should not be null when parent exists", resultDiffVol);
            assertTrue("Files on different volumes should return true", resultDiffVol);
        }
    }
}
