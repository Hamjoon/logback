package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link RenameUtil#toString()}.
 */
public class RenameUtil_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a RenameUtil and configure its patterns
        RenameUtil renameUtil = new RenameUtil();
        String sourcePattern = "log-%d{yyyy-MM-dd}.%i.log";
        String targetPattern = "log-%d{yyyy-MM-dd}.%i.log.gz";

        renameUtil.setSourceFileNamePattern(sourcePattern);
        renameUtil.setTargetFileNamePattern(targetPattern);

        // Act: obtain the string representation
        String description = renameUtil.toString();

        // Assert: the description must contain the class name and both patterns
        assertThat(description, Matchers.allOf(
                Matchers.startsWith(RenameUtil.class.getSimpleName()),
                Matchers.containsString(sourcePattern),
                Matchers.containsString(targetPattern)
        ));

        // Additionally, ensure that the string is not null and has a reasonable length
        assertNotNull(description);
        assertTrue("String representation seems unexpectedly short", description.length() > 10);
    }
}
