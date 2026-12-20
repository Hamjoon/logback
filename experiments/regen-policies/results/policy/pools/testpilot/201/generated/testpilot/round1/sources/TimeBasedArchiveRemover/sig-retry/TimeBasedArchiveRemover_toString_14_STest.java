package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class TimeBasedArchiveRemover_toString_14_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create required constructor arguments
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", new ContextBase());
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, false);

        // Create the remover instance using the proper constructor
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Inject known field values via reflection
        setField(remover, "datePattern", "yyyy-MM-dd");
        setField(remover, "maxHistory", 30);
        setField(remover, "cleanHistoryOnStart", true);
        setField(remover, "isFileNamePattern", true);
        setField(remover, "isFileNamePatternInUse", false);

        // Act: obtain the string representation
        String result = remover.toString();

        // Assert: the string must contain the values we set
        assertThat(result, Matchers.allOf(
                Matchers.containsString("datePattern=yyyy-MM-dd"),
                Matchers.containsString("maxHistory=30"),
                Matchers.containsString("cleanHistoryOnStart=true"),
                Matchers.containsString("isFileNamePattern=true"),
                Matchers.containsString("isFileNamePatternInUse=false")
        ));
    }

    // Helper to set private fields reflectively
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
