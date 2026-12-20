package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getParentDir_7_STest {

    @Test
    public void testGetParentDir() throws Exception {
        // Instance of the class under test
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // -------------------------------------------------
        // 1. Normal case – a file that resides inside a directory
        // -------------------------------------------------
        File tempDir = Files.createTempDirectory("tbar_test_dir").toFile();
        tempDir.deleteOnExit();

        File childFile = new File(tempDir, "child.txt");
        // create an empty file so that the File object really points to an existing file
        childFile.createNewFile();
        childFile.deleteOnExit();

        File parent = remover.getParentDir(childFile);
        // getCanonicalFile normalises the path (removes redundant elements)
        assertNotNull("Parent should not be null for a file inside a directory", parent);
        assertEquals("Parent directory should be the temporary directory created",
                tempDir.getCanonicalFile(),
                parent.getCanonicalFile());

        // -------------------------------------------------
        // 2. Edge case – a file with no parent component (simple name)
        // -------------------------------------------------
        File noParentFile = new File("orphan.txt"); // no path separator, thus no parent
        File resultNoParent = remover.getParentDir(noParentFile);
        assertNull("Parent should be null when the file has no path component", resultNoParent);

        // -------------------------------------------------
        // 3. Edge case – null argument
        // -------------------------------------------------
        assertNull("Parent should be null when the argument is null", remover.getParentDir(null));
    }
}
