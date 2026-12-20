package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_SBTest {

    @Test
    public void testEscapeRightParantesis() {
        // The actual pattern string is irrelevant for this test; we just need an instance.
        FileNamePattern fnp = new FileNamePattern("dummy", null);

        // 1. No right parenthesis – should be unchanged
        String input1 = "noParenthesisHere";
        String result1 = fnp.escapeRightParantesis(input1);
        assertEquals("noParenthesisHere", result1);

        // 2. Single right parenthesis – should be escaped
        String input2 = "file)name";
        String result2 = fnp.escapeRightParantesis(input2);
        assertEquals("file\\)name", result2);

        // 3. Multiple right parentheses – each should be escaped
        String input3 = ")start middle)end)";
        String result3 = fnp.escapeRightParantesis(input3);
        assertEquals("\\)start middle\\)end\\)", result3);

        // 4. Already escaped right parenthesis – the method will escape the backslash as well,
        //    resulting in a double backslash before the parenthesis (which is the expected behaviour
        //    of a simple replace).
        String input4 = "already\\)escaped)";
        String result4 = fnp.escapeRightParantesis(input4);
        assertEquals("already\\\\)escaped\\)", result4);
    }
}
