package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_SBTest {

    @Test
    public void testEscapeRightParantesis() throws Exception {
        // Create a dummy FileNamePattern instance (the pattern itself is irrelevant for this test)
        FileNamePattern fnp = new FileNamePattern("dummy", null);

        // Obtain the method via reflection (it is package‑private in the source)
        Method escapeMethod = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
        escapeMethod.setAccessible(true);

        // 1. No right parenthesis – should be unchanged
        String input1 = "noParenthesisHere";
        String result1 = (String) escapeMethod.invoke(fnp, input1);
        assertEquals("noParenthesisHere", result1);

        // 2. Single right parenthesis – should be escaped
        String input2 = "file)name";
        String result2 = (String) escapeMethod.invoke(fnp, input2);
        assertEquals("file\\)name", result2);

        // 3. Multiple right parentheses – each should be escaped
        String input3 = ")start middle)end)";
        String result3 = (String) escapeMethod.invoke(fnp, input3);
        assertEquals("\\)start middle\\)end\\)", result3);

        // 4. Already escaped right parenthesis – the method will escape the backslash as well,
        //    resulting in a double backslash before the parenthesis (which is the expected behaviour
        //    of a simple replace).
        String input4 = "already\\)escaped)";
        String result4 = (String) escapeMethod.invoke(fnp, input4);
        assertEquals("already\\\\)escaped\\)", result4);
    }
}
