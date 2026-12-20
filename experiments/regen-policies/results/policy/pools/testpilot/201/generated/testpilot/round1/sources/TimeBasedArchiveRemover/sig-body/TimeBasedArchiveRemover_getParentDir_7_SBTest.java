package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.File;

public class TimeBasedArchiveRemover_getParentDir_7_SBTest {

    @Test
    public void testGetParentDir() {
        // Use a real‑method mock so that the concrete getParentDir implementation is exercised
        TimeBasedArchiveRemover remover = Mockito.mock(TimeBasedArchiveRemover.class, Mockito.CALLS_REAL_METHODS);

        // 1. Relative file – the method should return the absolute parent directory
        File relativeFile = new File("someDir" + File.separator + "file.txt");
        File expectedParent = relativeFile.getAbsoluteFile().getParentFile();
        assertEquals("Parent directory for a relative file should be its absolute parent",
                expectedParent, remover.getParentDir(relativeFile));

        // 2. Root directory – the parent of the root is null
        File root = new File(File.separator);
        assertNull("Parent of the filesystem root should be null", remover.getParentDir(root));

        // 3. Null argument – should throw NullPointerException
        try {
            remover.getParentDir(null);
            fail("Calling getParentDir(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected outcome
        }
    }
}
