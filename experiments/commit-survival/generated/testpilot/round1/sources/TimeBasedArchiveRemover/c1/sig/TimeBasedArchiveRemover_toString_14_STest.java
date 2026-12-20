package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TimeBasedArchiveRemover_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange – create a remover and configure a few of its properties
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setDatePattern("yyyy-MM-dd");
        remover.setMaxHistory(30);
        remover.setCleanHistoryOnStart(true);

        // Act – obtain the string representation
        String description = remover.toString();

        // Assert – the description must contain the values we set
        assertNotNull("toString() should not return null", description);
        assertThat(description, Matchers.allOf(
                Matchers.containsString("datePattern=yyyy-MM-dd"),
                Matchers.containsString("maxHistory=30"),
                Matchers.containsString("cleanHistoryOnStart=true")
        ));
    }
}
