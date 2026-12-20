package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.io.File;

import static org.junit.Assert.*;

public class RenameUtil_rename_1_SBTest {

    @Test
    public void testRename() throws Exception {
        // create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("renameTest");
        try {
            // -------------------------------------------------
            // 1. Normal rename – source exists and rename succeeds
            // -------------------------------------------------
            Path src = tempDir.resolve("src.txt");
            Files.write(src, "hello".getBytes());

            Path target = tempDir.resolve("target.txt");

            RenameUtil renameUtil = new RenameUtil();
            renameUtil.setContext(new ContextBase());

            renameUtil.rename(src.toString(), target.toString());

            assertFalse("Source file should be deleted after successful rename", Files.exists(src));
            assertTrue("Target file should exist after successful rename", Files.exists(target));
            assertEquals("File content must be preserved after rename",
                    "hello", new String(Files.readAllBytes(target)));

            // -------------------------------------------------
            // 2. src == target – operation should be a no‑op
            // -------------------------------------------------
            Path same = tempDir.resolve("same.txt");
            Files.write(same, "same".getBytes());

            renameUtil.rename(same.toString(), same.toString());

            assertTrue("File must still exist when src and target are identical", Files.exists(same));
            assertEquals("File content must remain unchanged when src and target are identical",
                    "same", new String(Files.readAllBytes(same)));

            // -------------------------------------------------
            // 3. Source does not exist – expect RolloverFailure
            // -------------------------------------------------
            Path nonExisting = tempDir.resolve("doesNotExist.txt");
            Path dest = tempDir.resolve("dest.txt");

            try {
                renameUtil.rename(nonExisting.toString(), dest.toString());
                fail("Expected RolloverFailure when source file does not exist");
            } catch (RolloverFailure e) {
                assertThat(e.getMessage(), Matchers.containsString("does not exist"));
            }

        } finally {
            // clean up everything we created
            // Recursively delete the temporary directory and its contents
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
