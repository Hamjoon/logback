package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_descendingSort_6_SBTest {

    @Test
    public void testDescendingSort() throws Exception {
        // Arrange: create a TimeBasedArchiveRemover instance (concrete)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Prepare an unsorted array of File objects
        File[] files = new File[] {
                new File("z.log"),
                new File("a.log"),
                new File("m.log")
        };
        // Keep a copy of the original order for later comparison
        String[] originalOrder = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            originalOrder[i] = files[i].getName();
        }

        // Act: invoke the protected descendingSort method via reflection
        Method descendingSort = TimeBasedArchiveRemover.class
                .getDeclaredMethod("descendingSort", File[].class, Instant.class);
        descendingSort.setAccessible(true);
        descendingSort.invoke(remover, files, Instant.now());

        // Assert: the array order must remain unchanged because the base implementation does nothing
        for (int i = 0; i < files.length; i++) {
            assertEquals("File order should be unchanged after descendingSort",
                    originalOrder[i], files[i].getName());
        }
    }
}
