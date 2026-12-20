package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getParentDir_7_SBTest {

    @Test
    public void testGetParentDir() throws Exception {
        // ----- Scenario 1: absolute file inside a temporary directory -----
        Path tempDirPath = Files.createTempDirectory("parentDirTest");
        File tempDir = tempDirPath.toFile();

        // a file that does not need to exist on disk for this test
        File childFile = new File(tempDir, "child.txt");

        // The constructor of TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test we can safely pass nulls because getParentDir does not use them.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);

        File parent = remover.getParentDir(childFile);
        assertNotNull("Parent directory should not be null for a file inside a temp dir", parent);
        assertEquals("Parent directory should be the temporary directory itself",
                tempDir.getAbsoluteFile(), parent);

        // ----- Scenario 2: relative path -----
        File relativeFile = new File("relDir/relFile.log");
        File expectedParent = new File("relDir").getAbsoluteFile();

        File actualParent = remover.getParentDir(relativeFile);
        assertEquals("Parent directory for a relative path should resolve to the absolute parent",
                expectedParent, actualParent);
    }
}
