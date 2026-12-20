package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link TimeBasedArchiveRemover#toString()}.
 */
public class TimeBasedArchiveRemover_toString_14_STest {

    @Test
    public void testToString() {
        // ------------------------------------------------------------
        // Arrange: create the required collaborators for the remover
        // ------------------------------------------------------------
        // a minimal ContextAwareBase implementation (required by the
        // Logback helpers)
        ContextAwareBase context = new ContextAwareBase() {};

        // FileNamePattern that contains the date pattern we want to see
        // in the remover's string representation.
        FileNamePattern fileNamePattern = new FileNamePattern(
                "log-%d{yyyy-MM-dd}.txt",   // pattern – the date part is yyyy-MM-dd
                context);

        // RollingCalendar that uses the same date pattern.
        RollingCalendar rollingCalendar = new RollingCalendar(context, "yyyy-MM-dd");

        // Construct the remover with the collaborators above.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Configure the remover – these setters exist in the real class.
        remover.setMaxHistory(30);
        remover.setCleanHistoryOnStart(true);
        remover.setMaxIndex(5);
        // totalSizeCap expects a long (bytes); convert from FileSize.
        remover.setTotalSizeCap(FileSize.valueOf("10MB").getSize());

        // ------------------------------------------------------------
        // Act: obtain the string representation
        // ------------------------------------------------------------
        String result = remover.toString();

        // ------------------------------------------------------------
        // Assert: basic sanity checks
        // ------------------------------------------------------------
        assertNotNull("toString() must not return null", result);

        // The string should contain the class name.
        assertThat(result, Matchers.containsString("TimeBasedArchiveRemover"));

        // It should contain the date pattern we embedded in the FileNamePattern.
        assertThat(result, Matchers.containsString("yyyy-MM-dd"));

        // It should contain the values we set via the setters.
        assertThat(result, Matchers.containsString("maxHistory=30"));
        assertThat(result, Matchers.containsString("cleanHistoryOnStart=true"));
        assertThat(result, Matchers.containsString("maxIndex=5"));
        // totalSizeCap is rendered as a human‑readable size (e.g. 10MB)
        assertThat(result, Matchers.containsString("10MB"));
    }
}
