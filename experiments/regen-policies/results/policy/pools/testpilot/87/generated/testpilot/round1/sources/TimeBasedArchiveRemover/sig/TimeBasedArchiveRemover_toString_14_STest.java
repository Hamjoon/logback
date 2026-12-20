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

/**
 * Test for {@link TimeBasedArchiveRemover#toString()}.
 */
public class TimeBasedArchiveRemover_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange: create the remover and configure a few properties
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setDatePattern("yyyy-MM-dd");
        remover.setMaxHistory(30);
        remover.setCleanHistoryOnStart(true);
        remover.setMaxIndex(5);
        remover.setTotalSizeCap(FileSize.valueOf("10MB"));

        // Act: obtain the string representation
        String result = remover.toString();

        // Assert: basic sanity checks
        assertNotNull("toString() must not return null", result);
        // The string should contain the class name
        assertThat(result, Matchers.containsString("TimeBasedArchiveRemover"));
        // It should contain the values we set
        assertThat(result, Matchers.containsString("datePattern=yyyy-MM-dd"));
        assertThat(result, Matchers.containsString("maxHistory=30"));
        assertThat(result, Matchers.containsString("cleanHistoryOnStart=true"));
        assertThat(result, Matchers.containsString("maxIndex=5"));
        assertThat(result, Matchers.containsString("totalSizeCap=10MB"));
    }
}
