package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_setPattern_12_SBTest {

    @Test
    public void testSetPattern() {
        // Arrange: create a FileNamePattern with a known initial pattern
        Context ctx = new ContextBase();
        FileNamePattern fnp = new FileNamePattern("initialPattern", ctx);
        assertEquals("initialPattern", fnp.getPattern());

        // Act: set a new pattern that contains leading and trailing spaces
        fnp.setPattern("   newPattern   ");

        // Assert: the stored pattern should be trimmed
        assertEquals("newPattern", fnp.getPattern());

        // Act: call setPattern with null – the pattern must stay unchanged
        fnp.setPattern(null);

        // Assert: pattern is still the previously trimmed value
        assertEquals("newPattern", fnp.getPattern());

        // Act: set a pattern that is only whitespace
        fnp.setPattern("   \t  ");

        // Assert: after trimming it becomes an empty string
        assertEquals("", fnp.getPattern());
    }
}
