package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_STest {

    @Test
    public void testEscapeRightParantesis() {
        // case 1: string containing multiple right parentheses
        String inputWithParens = "logfile-2021-09-01).log)";
        String expectedEscaped = "logfile-2021-09-01)\\.log\\)".replace(")", "\\)");
        // The method should escape every ')' with "\)"
        assertEquals("All right parentheses should be escaped", 
                     "logfile-2021-09-01)\\.log\\)", 
                     FileNamePattern.escapeRightParantesis(inputWithParens));

        // case 2: string without any right parentheses should remain unchanged
        String inputWithoutParens = "logfile-2021-09-01.log";
        assertEquals("String without ')' should be unchanged",
                     inputWithoutParens,
                     FileNamePattern.escapeRightParantesis(inputWithoutParens));

        // case 3: null input should return null
        assertNull("Null input should return null",
                   FileNamePattern.escapeRightParantesis(null));
    }
}
