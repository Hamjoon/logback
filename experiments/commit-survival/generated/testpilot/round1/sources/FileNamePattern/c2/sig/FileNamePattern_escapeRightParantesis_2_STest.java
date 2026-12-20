package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_STest {

    @Test
    public void testEscapeRightParantesis() {
        // String containing a right parenthesis should be escaped with a back‑slash
        String inputWithParen = "log-%d{yyyy-MM-dd}.%i).txt";
        String expectedEscaped = "log-%d{yyyy-MM-dd}.%i\\).txt";
        assertEquals("Right parenthesis should be escaped", expectedEscaped,
                FileNamePattern.escapeRightParantesis(inputWithParen));

        // String without a right parenthesis should be returned unchanged (same instance)
        String inputWithoutParen = "logfile.txt";
        String resultWithoutParen = FileNamePattern.escapeRightParantesis(inputWithoutParen);
        assertSame("String without right parenthesis should be returned unchanged",
                inputWithoutParen, resultWithoutParen);

        // Null input should safely return null
        assertNull("Null input should return null",
                FileNamePattern.escapeRightParantesis(null));
    }
}
