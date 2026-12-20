package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_STest {

    // FileNamePattern does not provide a static escape method, so we create an instance.
    // The constructor requires a pattern string; an empty string is sufficient for this test.
    private final FileNamePattern fileNamePattern = new FileNamePattern("");

    @Test
    public void testEscapeRightParantesis() {
        // ordinary right parenthesis should be escaped
        String input1 = "logfile)2021.log";
        String expected1 = "logfile\\)2021.log";
        assertEquals(expected1, fileNamePattern.escapeRightParantesis(input1));

        // already escaped right parenthesis must stay unchanged
        String input2 = "logfile\\)2021.log";
        String expected2 = "logfile\\)2021.log";
        assertEquals(expected2, fileNamePattern.escapeRightParantesis(input2));

        // mixture of escaped and unescaped parentheses
        String input3 = "a) b\\) c) d";
        String expected3 = "a\\) b\\) c\\) d";
        assertEquals(expected3, fileNamePattern.escapeRightParantesis(input3));

        // null input should return null (defensive check)
        assertNull(fileNamePattern.escapeRightParantesis(null));
    }
}
