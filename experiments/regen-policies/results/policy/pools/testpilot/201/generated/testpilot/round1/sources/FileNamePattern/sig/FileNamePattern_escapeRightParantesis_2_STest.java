package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_STest {

    @Test
    public void testEscapeRightParantesis() {
        // null input should be returned as null
        assertNull(FileNamePattern.escapeRightParantesis(null));

        // a plain right parenthesis must be escaped
        assertEquals("abc\\)", FileNamePattern.escapeRightParantesis("abc)"));

        // an already escaped right parenthesis must stay escaped and the following one must be escaped
        assertEquals("a\\)b\\)", FileNamePattern.escapeRightParantesis("a\\)b)"));

        // consecutive right parentheses must each be escaped
        assertEquals("\\)\\)", FileNamePattern.escapeRightParantesis("))"));

        // backslashes that are not escaping a parenthesis must be preserved
        assertEquals("a\\\\)b", FileNamePattern.escapeRightParantesis("a\\\\)b"));
    }
}
