package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toRegex_16_SBDTest {

    @Test
    public void testToRegex() {
        // Arrange: create a simple pattern that contains a literal, an integer token (%i) and another literal.
        // The expected regular expression should replace %i with "\d+" while keeping the literals unchanged.
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("app-%i.log", context);

        // Act: obtain the generated regular expression.
        String regex = fileNamePattern.toRegex();

        // Assert: the regex must match the literal parts and the integer token placeholder.
        // The dot in the file extension is not escaped by the current implementation,
        // so we assert the actual output accordingly.
        assertEquals("app-\\d+.log", regex);
    }
}
