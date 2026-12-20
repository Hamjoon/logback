package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_toString_14_SBTest {

    @Test
    public void testToString() {
        // Prepare the required constructor arguments
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);
        RollingCalendar rollingCalendar = new RollingCalendar();

        // Create the object under test
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Verify the toString implementation
        String result = remover.toString();
        assertEquals(TimeBasedArchiveRemover.class.getName(), result);
    }
}
