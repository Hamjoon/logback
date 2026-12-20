package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SBDTest {

    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // --------------------------------------------------------------------
        // 1. Prepare a source file (temporary) and a target file that lives in
        //    the same directory – therefore on the same volume.
        // --------------------------------------------------------------------
        File srcFile = File.createTempFile("src", ".log");
        srcFile.deleteOnExit();

        File targetSameVol = new File(srcFile.getParentFile(), "targetSameVol.log");
        targetSameVol.deleteOnExit();

        // --------------------------------------------------------------------
        // 2. Mock EnvUtil.isJDK7OrHigher() to force the JDK‑7+ code path.
        // --------------------------------------------------------------------
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);

            // ----------------------------------------------------------------
            // 3. Invoke the method under test.  In the current Logback version
            //    areOnDifferentVolumes is an *instance* method, so we need an
            //    object of RenameUtil.
            // ----------------------------------------------------------------
            RenameUtil renameUtil = new RenameUtil();

            Boolean resultSameVol = renameUtil.areOnDifferentVolumes(srcFile, targetSameVol);
            assertNotNull("Result must not be null when the target's parent exists", resultSameVol);
            assertFalse("Files that share the same volume should yield false", resultSameVol);
        }

        // --------------------------------------------------------------------
        // 4. Now test the situation where the target's parent directory does
        //    not exist.  According to the implementation the method should
        //    return null in this case.
        // --------------------------------------------------------------------
        File nonExistingParent = new File(srcFile.getParentFile(), "nonExistingDir");
        File targetNoParent = new File(nonExistingParent, "targetNoParent.log");

        // Ensure the parent really does not exist
        assertFalse("Parent directory must not exist for this part of the test",
                nonExistingParent.exists());

        RenameUtil renameUtil = new RenameUtil();
        Boolean resultNoParent = renameUtil.areOnDifferentVolumes(srcFile, targetNoParent);
        assertNull("Result must be null when the target's parent directory does not exist", resultNoParent);
    }
}
