package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.assertTrue;

public class RenameUtil_areOnDifferentVolumes_2_SBDTest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a source file (it may or may not exist – the method does not require it)
        File srcFile = File.createTempFile("src", ".log");
        srcFile.deleteOnExit();

        // create a target directory and a target file inside it
        File targetParent = Files.createTempDirectory("targetParent").toFile();
        targetParent.deleteOnExit();
        File targetFile = new File(targetParent, "target.log");
        // parent directory already exists, no need to create the target file itself

        // mock static helpers
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fsMock = Mockito.mockStatic(FileStoreUtil.class)) {

            // EnvUtil.isJDK7OrHigher() must return true for the logic to be exercised
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);

            // the method under test will call FileStoreUtil.areOnSameFileStore(src, parentOfTarget)
            File parentOfTarget = targetFile.getAbsoluteFile().getParentFile();
            // simulate that the source and target are on *different* file stores
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(srcFile, parentOfTarget)).thenReturn(false);

            // ----- act ---------------------------------------------------------
            // areOnDifferentVolumes is an instance method, so we need an instance of RenameUtil
            RenameUtil renameUtil = new RenameUtil();
            boolean result = renameUtil.areOnDifferentVolumes(srcFile, targetFile);

            // ----- assert ------------------------------------------------------
            assertTrue("Expected different volumes detection to return true", result);

            // verify that the static methods were indeed invoked
            envMock.verify(EnvUtil::isJDK7OrHigher);
            fsMock.verify(() -> FileStoreUtil.areOnSameFileStore(srcFile, parentOfTarget));
        }
    }
}
