package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_escapeRightParantesis_2_SBTest {

    @Test
    public void testEscapeRightParantesis() {
        // Provide a minimal Context required by the FileNamePattern constructor
        Context context = new ContextBase();
        FileNamePattern fnp = new FileNamePattern("dummy-pattern", context);

        // Case 1: String without any right parenthesis should remain unchanged
        String inputNoParen = "noParenthesisHere";
        assertEquals("String without ')' should be unchanged",
                inputNoParen,
                fnp.escapeRightParantesis(inputNoParen));

        // Case 2: Single right parenthesis should be escaped
        String inputSingle = "abc)def";
        String expectedSingle = "abc\\)def";
        assertEquals("Single ')' should be escaped with a backslash",
                expectedSingle,
                fnp.escapeRightParantesis(inputSingle));

        // Case 3: Multiple right parentheses should all be escaped
        String inputMultiple = ")start middle)end)";
        String expectedMultiple = "\\)start middle\\)end\\)";
        assertEquals("All ')' characters should be escaped",
                expectedMultiple,
                fnp.escapeRightParantesis(inputMultiple));

        // Case 4: Already escaped right parenthesis should become double‑escaped
        String inputAlreadyEscaped = "already\\)escaped)";
        String expectedAlreadyEscaped = "already\\)escaped\\)";
        assertEquals("Existing '\\)' should stay as '\\)' and new ')' should be escaped",
                expectedAlreadyEscaped,
                fnp.escapeRightParantesis(inputAlreadyEscaped));
    }
}
