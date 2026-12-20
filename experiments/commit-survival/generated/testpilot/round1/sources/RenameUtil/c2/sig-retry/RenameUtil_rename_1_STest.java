package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.Assert.*;

public class RenameUtil_rename_1_STest {

    @Test
    public void testRename() throws IOException {
        // ---------- 1. Successful rename ----------
        // create a temporary directory to hold the files
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // source file with some content
            Path src = tempDir.resolve("src.txt");
            Files.write(src, "logback".getBytes(), StandardOpenOption.CREATE_NEW);
            // target file does not exist yet
            Path target = tempDir.resolve("target.txt");
            assertFalse(Files.exists(target));

            // invoke the method under test (instance method)
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.rename(src.toString(), target.toString());

            // source must be gone, target must exist with identical content
            assertFalse("source file should have been renamed away", Files.exists(src));
            assertTrue("target file should exist after rename", Files.exists(target));
            assertArrayEquals("content must be preserved after rename",
                    "logback".getBytes(),
                    Files.readAllBytes(target));
        } catch (RolloverFailure rf) {
            fail("Rename should have succeeded, but threw RolloverFailure: " + rf.getMessage());
        } finally {
            // clean up any leftovers from the successful rename
            Files.walk(tempDir)
                 .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parent
                 .map(Path::toFile)
                 .forEach(File::delete);
        }

        // ---------- 2. No‑op when source does not exist ----------
        Path tempDir2 = Files.createTempDirectory("renameUtilTestNoOp");
        try {
            Path nonExistingSrc = tempDir2.resolve("doesNotExist.txt");
            Path target = tempDir2.resolve("shouldNotBeCreated.txt");

            // Ensure pre‑conditions
            assertFalse(Files.exists(nonExistingSrc));
            assertFalse(Files.exists(target));

            // This should be a no‑op and must not throw
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.rename(nonExistingSrc.toString(), target.toString());

            // Verify that nothing was created
            assertFalse("target must not be created when source does not exist", Files.exists(target));
        } catch (RolloverFailure rf) {
            fail("Rename should be a no‑op when source is missing, not throw RolloverFailure");
        } finally {
            // clean up
            Files.walk(tempDir2)
                 .sorted((p1, p2) -> p2.compareTo(p1))
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
