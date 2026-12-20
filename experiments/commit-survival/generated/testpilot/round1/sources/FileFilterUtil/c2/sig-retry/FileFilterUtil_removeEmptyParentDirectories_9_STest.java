package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.Assert.*;

public class FileFilterUtil_removeEmptyParentDirectories_9_STest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // --------------------------------------------------------------
        // Build a temporary directory hierarchy:
        // root/parent/child/grandchild
        // --------------------------------------------------------------
        Path root = Files.createTempDirectory("ffu_test_root");
        Path parent = root.resolve("parent");
        Path child = parent.resolve("child");
        Path grandchild = child.resolve("grandchild");
        Files.createDirectories(grandchild);

        // Create a file in the deepest directory and then delete it so that
        // the directory becomes empty.
        Path testFile = grandchild.resolve("test.txt");
        Files.write(testFile, "dummy".getBytes(), StandardOpenOption.CREATE);
        assertTrue(Files.isRegularFile(testFile));

        Files.delete(testFile);
        assertFalse(Files.exists(testFile));

        // --------------------------------------------------------------
        // First invocation: recursivityCount = 2
        // Expected: the two *parent* levels (child and parent) are removed.
        // The directory we passed (grandchild) is NOT removed because the
        // method starts its work from the *parent* of the supplied file.
        // --------------------------------------------------------------
        FileFilterUtil.removeEmptyParentDirectories(grandchild.toFile(), 2);

        assertTrue("grandchild should still exist (method does not delete the supplied dir)",
                Files.isDirectory(grandchild));
        assertFalse("child should have been removed", Files.exists(child));
        assertFalse("parent should have been removed", Files.exists(parent));
        assertTrue("root must still exist", Files.isDirectory(root));

        // --------------------------------------------------------------
        // Second invocation: recursivityCount = 5 (more than enough)
        // Now we ask the utility to clean up the remaining empty directory
        // (grandchild). After this call only the root directory should be left.
        // --------------------------------------------------------------
        FileFilterUtil.removeEmptyParentDirectories(grandchild.toFile(), 5);

        assertFalse("grandchild should have been removed", Files.exists(grandchild));
        assertTrue("root must still exist after second call", Files.isDirectory(root));

        // Clean up the temporary root directory.
        Files.deleteIfExists(root);
    }
}
