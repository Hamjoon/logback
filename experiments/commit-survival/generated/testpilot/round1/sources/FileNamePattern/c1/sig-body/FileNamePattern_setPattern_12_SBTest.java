package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_setPattern_12_SBTest {

    @Test
    public void testSetPattern() {
        // Arrange: create a context and a FileNamePattern with an initial pattern
        Context context = new ContextBase();
        FileNamePattern fnp = new FileNamePattern("initialPattern", context);

        // Act & Assert 1: set a pattern with leading/trailing spaces and verify trimming
        fnp.setPattern("  newPattern  ");
        assertEquals("newPattern", fnp.getPattern());

        // Act & Assert 2: set a null pattern and verify that the existing pattern is unchanged
        fnp.setPattern(null);
        assertEquals("newPattern", fnp.getPattern());
    }
}
