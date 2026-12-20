package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class FileFilterUtil_findHighestCounter_6_STest {

    @Test
    public void testFindHighestCounter() {
        // Prepare a set of file names that simulate a rolling file scheme.
        // The stemRegex is the literal part of the file name that precedes the numeric counter,
        // followed by a capturing group for the counter itself.
        String stemRegex = "test\\.log\\.(\\d+)";
        File[] files = new File[] {
                new File("test.log.1"),
                new File("test.log.2"),
                new File("test.log.10"),
                new File("test.log.5"),
                // A file that does not match the stemRegex should be ignored.
                new File("unrelated.txt")
        };

        int highest = FileFilterUtil.findHighestCounter(files, stemRegex);

        // The highest counter among the matching files is 10.
        assertEquals("The highest counter should be 10", 10, highest);
    }
}
