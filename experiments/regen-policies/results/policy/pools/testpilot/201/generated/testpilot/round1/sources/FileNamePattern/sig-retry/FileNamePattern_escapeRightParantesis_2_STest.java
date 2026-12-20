package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_STest {

    private final FileNamePattern fileNamePattern = new FileNamePattern();

    @Test
    public void testEscapeRightParantesis() {
        // null input should be returned as null
        assertNull(fileNamePattern.escapeRightParantesis(null));

        // a plain right parenthesis must be escaped
        assertEquals("abc\\)", fileNamePattern.escapeRightParantesis("abc)"));

        // an already escaped right parenthesis must stay escaped and the following one must be escaped
        assertEquals("a\\)b\\)", fileNamePattern.escapeRightParantesis("a\\)b)"));

        // consecutive right parentheses must each be escaped
        assertEquals("\\)\\)", fileNamePattern.escapeRightParantesis("))"));

        // backslashes that are not escaping a parenthesis must be preserved
        assertEquals("a\\\\)b", fileNamePattern.escapeRightParantesis("a\\\\)b"));
    }
}
