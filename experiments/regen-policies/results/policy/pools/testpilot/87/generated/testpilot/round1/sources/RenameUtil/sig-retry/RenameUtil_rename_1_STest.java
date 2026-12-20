package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtil_rename_1_STest {

    @Test
    public void testRename() throws IOException, RolloverFailure {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory for the test files
        File tempDir = Files.createTempDirectory("renameUtilTest").toFile();
        tempDir.deleteOnExit();

        // source file with known content
        File src = new File(tempDir, "source.txt");
        try (FileWriter writer = new FileWriter(src)) {
            writer.write("logback-test-content");
        }
        src.deleteOnExit();

        // target file (does not exist yet)
        File target = new File(tempDir, "target.txt");
        target.deleteOnExit();

        assertTrue("source file must exist before rename", src.exists());
        assertFalse("target file must not exist before rename", target.exists());

        // ----- act -----------------------------------------------------------
        // RenameUtil.rename is an instance method, so we need an instance.
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // ----- assert --------------------------------------------------------
        // source should have been removed
        assertFalse("source file must be removed after rename", src.exists());

        // target should now exist
        assertTrue("target file must exist after rename", target.exists());

        // content must be identical
        String targetContent = new String(Files.readAllBytes(target.toPath()));
        assertEquals("logback-test-content", targetContent);
    }
}
