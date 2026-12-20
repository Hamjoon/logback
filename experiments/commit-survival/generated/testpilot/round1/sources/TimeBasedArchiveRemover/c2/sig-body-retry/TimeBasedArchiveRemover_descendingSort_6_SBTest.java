package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_descendingSort_6_SBTest {

    @Test
    public void testDescendingSort() throws Exception {
        // Arrange: create a concrete TimeBasedArchiveRemover instance.
        // The constructor requires a FileNamePattern and a RollingCalendar.
        FileNamePattern fileNamePattern = new FileNamePattern("dummy.log", null);
        RollingCalendar rollingCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Prepare an unsorted array of File objects.
        File[] files = new File[] {
                new File("z.log"),
                new File("a.log"),
                new File("m.log")
        };

        // Keep a copy of the original file names for later verification.
        String[] originalOrder = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            originalOrder[i] = files[i].getName();
        }

        // Act: invoke the protected descendingSort method via reflection.
        Method descendingSort = TimeBasedArchiveRemover.class
                .getDeclaredMethod("descendingSort", File[].class, Instant.class);
        descendingSort.setAccessible(true);
        descendingSort.invoke(remover, files, Instant.now());

        // Expected order: files sorted in descending order by name (as the default
        // implementation of descendingSort uses the file name when it cannot extract
        // a timestamp from the pattern).
        String[] expectedOrder = originalOrder.clone();
        Arrays.sort(expectedOrder, Comparator.reverseOrder());

        // Assert: the array should now be sorted in descending order.
        for (int i = 0; i < files.length; i++) {
            assertEquals("File order after descendingSort is incorrect",
                    expectedOrder[i], files[i].getName());
        }
    }
}
