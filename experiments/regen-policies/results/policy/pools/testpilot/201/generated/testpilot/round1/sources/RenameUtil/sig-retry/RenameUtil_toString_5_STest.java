package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link RenameUtil#toString()}.
 */
public class RenameUtil_toString_5_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a RenameUtil and configure its patterns via reflection
        RenameUtil renameUtil = new RenameUtil();

        String sourcePattern = "log-%d{yyyy-MM-dd}.%i.log";
        String targetPattern = "log-%d{yyyy-MM-dd}.%i.log.gz";

        // The public API of RenameUtil in the version under test does not expose
        // setters for the patterns, so we set the private fields directly.
        Field sourceField = RenameUtil.class.getDeclaredField("sourceFileNamePattern");
        sourceField.setAccessible(true);
        sourceField.set(renameUtil, sourcePattern);

        Field targetField = RenameUtil.class.getDeclaredField("targetFileNamePattern");
        targetField.setAccessible(true);
        targetField.set(renameUtil, targetPattern);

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
