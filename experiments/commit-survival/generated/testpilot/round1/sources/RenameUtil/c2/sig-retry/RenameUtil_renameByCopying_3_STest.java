package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;

import static org.junit.Assert.*;

public class RenameUtil_renameByCopying_3_STest {

    @Test
    public void testRenameByCopying() throws Exception {
        // create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("renameTest");
        try {
            // source file with known content
            Path src = tempDir.resolve("src.txt");
            byte[] content = "Logback renameByCopying test".getBytes(StandardCharsets.UTF_8);
            Files.write(src, content, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

            // target file does not exist yet
            Path target = tempDir.resolve("target.txt");
            assertFalse("Target must not exist before rename", Files.exists(target));

            // create an instance of RenameUtil (the method is non‑static)
            RenameUtil renameUtil = new RenameUtil();

            // invoke the method under test
            renameUtil.renameByCopying(src.toString(), target.toString());

            // verify that the target now exists and contains the same data
            assertTrue("Target should exist after rename", Files.exists(target));
            assertArrayEquals("Target content must match source content", content, Files.readAllBytes(target));

            // source file should have been removed
            assertFalse("Source should be deleted after rename", Files.exists(src));

            // invoking the method again with a non‑existent source must raise RolloverFailure
            try {
                renameUtil.renameByCopying(src.toString(), target.toString());
                fail("Expected RolloverFailure when source file does not exist");
            } catch (RolloverFailure expected) {
                // expected exception – test passes
            }
        } finally {
            // clean up the temporary directory and any files it contains
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
