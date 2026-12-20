package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;

public class RenameUtil_rename_1_SBTest {

    @Test
    public void testRename() throws Exception {
        // --------------------------------------------------------------------
        // 1) src and target are the same -> should log a warning and return
        // --------------------------------------------------------------------
        RenameUtil utilSame = Mockito.spy(new RenameUtil());
        Context mockContext = Mockito.mock(Context.class);
        utilSame.setContext(mockContext);

        Path sameFile = Files.createTempFile("logback-same", ".txt");
        String samePath = sameFile.toAbsolutePath().toString();

        // invoke rename where src == target
        utilSame.rename(samePath, samePath);

        // verify that a warning about identical source/target was issued
        Mockito.verify(utilSame).addWarn(contains("Source and target files are the same"));

        // --------------------------------------------------------------------
        // 2) Normal rename: source exists, target does not -> should succeed
        // --------------------------------------------------------------------
        RenameUtil utilRename = Mockito.spy(new RenameUtil());
        utilRename.setContext(mockContext); // reuse the same mock context

        // create a temporary directory to hold the files
        Path tempDir = Files.createTempDirectory("logback-rename-test");
        try {
            Path src = Files.createFile(tempDir.resolve("src.log"));
            Path target = tempDir.resolve("target.log");

            // sanity check
            assertTrue("Source file must exist before rename", Files.exists(src));
            assertFalse("Target file must not exist before rename", Files.exists(target));

            // perform the rename
            utilRename.rename(src.toString(), target.toString());

            // after rename, source should be gone and target should exist
            assertFalse("Source file should have been renamed away", Files.exists(src));
            assertTrue("Target file should exist after rename", Files.exists(target));

            // verify that an informational message about renaming was logged
            Mockito.verify(utilRename).addInfo(contains("Renaming file"));
        } finally {
            // clean up any leftover files/directories
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }

        // --------------------------------------------------------------------
        // 3) Non‑existent source -> should throw RolloverFailure
        // --------------------------------------------------------------------
        RenameUtil utilMissing = new RenameUtil();
        utilMissing.setContext(mockContext);
        String missingPath = tempDir.resolve("does-not-exist.log").toString();

        try {
            utilMissing.rename(missingPath, missingPath + ".bak");
            fail("Expected RolloverFailure for missing source file");
        } catch (RolloverFailure e) {
            assertTrue(e.getMessage().contains("does not exist"));
        }
    }
}
