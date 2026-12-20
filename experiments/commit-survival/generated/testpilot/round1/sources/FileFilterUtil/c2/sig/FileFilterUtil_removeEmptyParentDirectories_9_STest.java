package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.Assert.*;

public class FileFilterUtil_removeEmptyParentDirectories_9_STest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // Create a temporary directory hierarchy:
        // root/parent/child/grandchild
        Path root = Files.createTempDirectory("ffu_test_root");
        Path parent = root.resolve("parent");
        Path child = parent.resolve("child");
        Path grandchild = child.resolve("grandchild");
        Files.createDirectories(grandchild);

        // Put a file into the deepest directory, then delete it so the directory becomes empty.
        Path testFile = grandchild.resolve("test.txt");
        Files.write(testFile, "dummy".getBytes(), StandardOpenOption.CREATE);
        assertTrue(Files.isRegularFile(testFile));

        // Delete the file – now grandchild is empty.
        Files.delete(testFile);
        assertFalse(Files.exists(testFile));

        // --------------------------------------------------------------------
        // First invocation: recursivityCount = 2
        // Expected: grandchild (level 1) and child (level 2) are removed,
        // parent stays because only two levels are allowed to be removed.
        // --------------------------------------------------------------------
        FileFilterUtil.removeEmptyParentDirectories(grandchild.toFile(), 2);

        assertFalse("grandchild should have been removed", Files.exists(grandchild));
        assertFalse("child should have been removed", Files.exists(child));
        assertTrue("parent must still exist (recursivity limit)", Files.isDirectory(parent));
        assertTrue("root must still exist", Files.isDirectory(root));

        // --------------------------------------------------------------------
        // Second invocation: recursivityCount = 5 (more than enough)
        // Expected: parent is now empty and should be removed as well.
        // --------------------------------------------------------------------
        FileFilterUtil.removeEmptyParentDirectories(parent.toFile(), 5);

        assertFalse("parent should have been removed", Files.exists(parent));
        assertTrue("root must still exist after second call", Files.isDirectory(root));

        // Clean up the temporary root directory.
        Files.deleteIfExists(root);
    }
}
