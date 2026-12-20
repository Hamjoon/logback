package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_STest {

    @Test
    public void testEscapeRightParantesis() {
        // ordinary right parenthesis should be escaped
        String input1 = "logfile)2021.log";
        String expected1 = "logfile\\)2021.log";
        assertEquals(expected1, FileNamePattern.escapeRightParantesis(input1));

        // already escaped right parenthesis must stay unchanged
        String input2 = "logfile\\)2021.log";
        String expected2 = "logfile\\)2021.log";
        assertEquals(expected2, FileNamePattern.escapeRightParantesis(input2));

        // mixture of escaped and unescaped parentheses
        String input3 = "a) b\\) c) d";
        String expected3 = "a\\) b\\) c\\) d";
        assertEquals(expected3, FileNamePattern.escapeRightParantesis(input3));

        // null input should return null (defensive check)
        assertNull(FileNamePattern.escapeRightParantesis(null));
    }
}
