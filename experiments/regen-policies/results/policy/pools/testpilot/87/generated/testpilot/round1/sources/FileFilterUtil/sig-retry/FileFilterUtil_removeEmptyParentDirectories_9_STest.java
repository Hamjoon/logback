package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.FileVisitResult;

public class FileFilterUtil_removeEmptyParentDirectories_9_STest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // ----- Setup a temporary directory hierarchy -----
        Path root = Files.createTempDirectory("ffu_test_root");
        try {
            // root/a/b/c
            Path a = root.resolve("a");
            Path b = a.resolve("b");
            Path c = b.resolve("c");
            Files.createDirectories(c);

            // create a file inside c, then delete it so that c,b,a become empty
            Path testFile = c.resolve("test.txt");
            Files.createFile(testFile);
            Files.delete(testFile); // now c is empty

            // ---- First scenario: limited recursion (2) ----
            // Expect c and b to be removed, a should stay
            FileFilterUtil.removeEmptyParentDirectories(testFile.toFile(), 2);

            assertFalse("Directory c should have been removed", c.toFile().exists());
            assertFalse("Directory b should have been removed", b.toFile().exists());
            assertTrue("Directory a should still exist (recursivity limit)", a.toFile().exists());

            // ---- Second scenario: full recursion (10) ----
            // Re‑create the hierarchy and leave a non‑empty file in a to ensure it is not deleted
            Files.createDirectories(c);
            Files.createFile(testFile);
            Files.delete(testFile); // c empty again
            Path keepFile = a.resolve("keep.txt");
            Files.createFile(keepFile); // makes a non‑empty

            // Now call with a high recursion count; c and b should be removed, a must stay because it is not empty
            FileFilterUtil.removeEmptyParentDirectories(testFile.toFile(), 10);

            assertFalse("Directory c should have been removed (full recursion)", c.toFile().exists());
            assertFalse("Directory b should have been removed (full recursion)", b.toFile().exists());
            assertTrue("Directory a must stay because it contains a file", a.toFile().exists());
            assertTrue("The keep file must still exist", keepFile.toFile().exists());

        } finally {
            // ----- Cleanup the temporary root directory -----
            // Walk the file tree and delete everything (ignore failures)
            Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.deleteIfExists(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    Files.deleteIfExists(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        }
    }
}
