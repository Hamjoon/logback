package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SBDTest {

    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // Mock static helpers
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fsMock = Mockito.mockStatic(FileStoreUtil.class)) {

            // Simulate running on JDK7+ (required for the check)
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);

            // Create two temporary directories to act as different “volumes”
            Path srcDir = Files.createTempDirectory("srcVol");
            Path targetParentDir = Files.createTempDirectory("tgtVol");
            srcDir.toFile().deleteOnExit();
            targetParentDir.toFile().deleteOnExit();

            File srcFile = new File(srcDir.toFile(), "src.log");
            File targetFile = new File(targetParentDir.toFile(), "target.log");

            // Ensure the parent of the target exists (the method checks this)
            assertTrue("Target parent must exist", targetParentDir.toFile().exists());

            // Instance of the class under test (areOnDifferentVolumes is non‑static)
            RenameUtil renameUtil = new RenameUtil();

            // -----------------------------------------------------------------
            // Case 1: src and target are on *different* file stores
            // -----------------------------------------------------------------
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(srcFile, targetParentDir.toFile()))
                  .thenReturn(false); // different volumes -> areOnSameFileStore = false

            Boolean resultDiff = renameUtil.areOnDifferentVolumes(srcFile, targetFile);
            assertNotNull("Result should not be null when check succeeds", resultDiff);
            assertTrue("Files on different volumes should return true", resultDiff);

            // -----------------------------------------------------------------
            // Case 2: src and target are on the *same* file store
            // -----------------------------------------------------------------
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(srcFile, targetParentDir.toFile()))
                  .thenReturn(true); // same volume -> areOnSameFileStore = true

            Boolean resultSame = renameUtil.areOnDifferentVolumes(srcFile, targetFile);
            assertNotNull("Result should not be null when check succeeds", resultSame);
            assertFalse("Files on the same volume should return false", resultSame);

            // -----------------------------------------------------------------
            // Case 3: JDK version too low – method should short‑circuit to false
            // -----------------------------------------------------------------
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(false);
            Boolean resultOldJdk = renameUtil.areOnDifferentVolumes(srcFile, targetFile);
            assertFalse("When not JDK7+, method must return false", resultOldJdk);
        }
    }
}
