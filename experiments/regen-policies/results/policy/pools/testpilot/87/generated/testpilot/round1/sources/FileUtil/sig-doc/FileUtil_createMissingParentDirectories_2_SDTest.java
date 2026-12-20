package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(File)}.
 */
public class FileUtil_createMissingParentDirectories_2_SDTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // ----- Scenario 1: normal creation of missing parent directories -----
        File tempRoot = Files.createTempDirectory("FileUtilTest").toFile();
        tempRoot.deleteOnExit();

        File nestedFile = new File(tempRoot, "level1/level2/file.txt");
        // At this point the parent directories do not exist.
        boolean created = FileUtil.createMissingParentDirectories(nestedFile);
        assertTrue("Method should return true when it creates missing parents", created);
        assertTrue("Parent directory level1 should have been created",
                new File(tempRoot, "level1").isDirectory());
        assertTrue("Parent directory level1/level2 should have been created",
                new File(tempRoot, "level1/level2").isDirectory());

        // ----- Scenario 2: parent path exists but is a regular file (cannot create dir) -----
        File blockingFile = new File(tempRoot, "blocking");
        assertTrue("Setup: create a regular file that will block directory creation",
                blockingFile.createNewFile());

        File impossibleFile = new File(blockingFile, "subdir/file.txt");
        boolean failed = FileUtil.createMissingParentDirectories(impossibleFile);
        assertFalse("Method should return false when a parent component is a file", failed);
        assertFalse("No directory should have been created under the blocking file",
                new File(blockingFile, "subdir").exists());

        // ----- Scenario 3: file without any parent (null) -----
        File noParent = new File("lonelyFile.txt"); // parent is null
        boolean noParentResult = FileUtil.createMissingParentDirectories(noParent);
        assertTrue("Method should return true when the file has no parent", noParentResult);
    }
}
