package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileNamePattern#setPattern(String)}.
 * The method should trim the supplied pattern and ignore {@code null}
 * values, leaving the previously set pattern unchanged.
 */
public class FileNamePattern_setPattern_12_SBTest {

    @Test
    public void testSetPattern() throws Exception {
        // Create an instance with an initial pattern.
        FileNamePattern fnp = new FileNamePattern("initialPattern", new ContextBase());

        // Verify the initial state via reflection (in case getPattern() is not public).
        Field patternField = FileNamePattern.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals("initialPattern", patternField.get(fnp));

        // Set a new pattern that contains leading and trailing spaces.
        fnp.setPattern("   newPattern   ");

        // The stored pattern must be trimmed.
        assertEquals("newPattern", patternField.get(fnp));

        // Now invoke setPattern with null – the stored pattern must stay unchanged.
        fnp.setPattern(null);
        assertEquals("newPattern", patternField.get(fnp));
    }
}
