package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link TimeBasedArchiveRemover#getParentDir(File)}.
 */
public class TimeBasedArchiveRemover_getParentDir_7_SBTest {

    @Test
    public void testGetParentDir() throws IOException {
        // -----------------------------------------------------------------
        // 1. Verify with a real temporary file (absolute path)
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("tbar_test", ".tmp");
        tempFile.deleteOnExit();

        // TimeBasedArchiveRemover does not have a no‑arg constructor.
        // It requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test the concrete values are irrelevant,
        // we only need a valid instance.
        FileNamePattern dummyPattern = new FileNamePattern("dummy");
        RollingCalendar dummyCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(dummyPattern, dummyCalendar);

        File parentFromMethod = remover.getParentDir(tempFile);
        assertEquals(
                "Parent directory of a temporary file should match getParentFile()",
                tempFile.getParentFile(),
                parentFromMethod
        );

        // -----------------------------------------------------------------
        // 2. Verify with a relative path – the method should resolve to an
        //    absolute parent.
        // -----------------------------------------------------------------
        File relativeFile = new File("some/dir/file.txt");
        File expectedParent = relativeFile.getAbsoluteFile().getParentFile();

        File parentFromRelative = remover.getParentDir(relativeFile);
        assertEquals(
                "Parent directory of a relative file should be the absolute parent",
                expectedParent,
                parentFromRelative
        );
    }
}
