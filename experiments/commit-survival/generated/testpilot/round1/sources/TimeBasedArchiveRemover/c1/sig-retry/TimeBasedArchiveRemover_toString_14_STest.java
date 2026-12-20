package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedArchiveRemover_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange – create the required collaborators
        FileNamePattern fileNamePattern = new FileNamePattern("yyyy-MM-dd", new ContextBase());

        // RollingCalendar is abstract; provide a minimal concrete implementation
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, null) {
            @Override
            public Date getNextTriggeringDate(Date now) {
                // For the purpose of this test the actual date is irrelevant
                return null;
            }
        };

        // Create the remover with the collaborators
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setMaxHistory(30);
        remover.setCleanHistoryOnStart(true);

        // Act – obtain the string representation
        String description = remover.toString();

        // Assert – the description must contain the values we set
        assertNotNull("toString() should not return null", description);
        assertThat(description, allOf(
                containsString("datePattern=yyyy-MM-dd"),
                containsString("maxHistory=30"),
                containsString("cleanHistoryOnStart=true")
        ));
    }
}
