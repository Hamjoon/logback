package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Instant;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link TimeBasedArchiveRemover}. In the base implementation the method is a
 * no‑op, therefore the order of the supplied array must remain unchanged after
 * invocation.
 */
public class TimeBasedArchiveRemover_descendingSort_6_SBTest {

    @Test
    public void testDescendingSort() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a set of temporary files in a known order.
        // --------------------------------------------------------------------
        File f1 = File.createTempFile("logback-test-", ".txt");
        File f2 = File.createTempFile("logback-test-", ".txt");
        File f3 = File.createTempFile("logback-test-", ".txt");

        // Ensure deterministic ordering for the test
        File[] originalArray = new File[]{f1, f2, f3};

        // Capture the original ordering (by absolute path) for later comparison
        String[] originalPaths = new String[originalArray.length];
        for (int i = 0; i < originalArray.length; i++) {
            originalPaths[i] = originalArray[i].getAbsolutePath();
        }

        // --------------------------------------------------------------------
        // 2. Obtain a concrete instance of TimeBasedArchiveRemover.
        // --------------------------------------------------------------------
        // The constructor requires a FileNamePattern and a RollingCalendar.
        // We can safely provide Mockito mocks because the test does not rely on
        // any behaviour of these collaborators.
        FileNamePattern fileNamePattern = Mockito.mock(FileNamePattern.class);
        RollingCalendar rollingCalendar = Mockito.mock(RollingCalendar.class);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // --------------------------------------------------------------------
        // 3. Use reflection to invoke the protected method.
        // --------------------------------------------------------------------
        Method descendingSortMethod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("descendingSort", File[].class, Instant.class);
        descendingSortMethod.setAccessible(true);
        descendingSortMethod.invoke(remover, originalArray, Instant.now());

        // --------------------------------------------------------------------
        // 4. Verify that the array order has NOT been altered.
        // --------------------------------------------------------------------
        String[] afterPaths = new String[originalArray.length];
        for (int i = 0; i < originalArray.length; i++) {
            afterPaths[i] = originalArray[i].getAbsolutePath();
        }
        assertArrayEquals("descendingSort should be a no‑op in the base class",
                originalPaths, afterPaths);

        // --------------------------------------------------------------------
        // 5. Clean up temporary files.
        // --------------------------------------------------------------------
        f1.delete();
        f2.delete();
        f3.delete();
    }
}
