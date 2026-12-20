package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

public class RegularEscapeUtil_basicEscape_3_SBTest {

    @Test
    public void testBasicEscape() {
        // Prepare a set of inputs and their expected escaped outputs
        Map<String, String> cases = new LinkedHashMap<>();
        cases.put("", "");                                 // empty string
        cases.put("Hello\\nWorld", "Hello\nWorld");        // newline
        cases.put("Tab\\tSeparated", "Tab\tSeparated");   // tab
        cases.put("Backslash\\\\Test", "Backslash\\Test"); // backslash
        cases.put("Quote\\\"Test\\'", "Quote\"Test'");    // double and single quotes
        cases.put("Carriage\\rReturn", "Carriage\rReturn"); // carriage return
        cases.put("Form\\fFeed", "Form\fFeed");           // form feed
        // The utility does not treat \\b as a backspace; it drops the backslash and keeps 'b'
        cases.put("Backspace\\bTest", "BackspacebTest"); // backspace (treated as unknown escape)
        cases.put("Mixed\\n\\t\\r", "\n\t\r");            // mixed escapes
        cases.put("NoEscape\\xY", "NoEscapexY");          // unknown escape (x stays as is)
        cases.put("EndsWithBackslash\\", "EndsWithBackslash\\"); // trailing backslash

        for (Map.Entry<String, String> e : cases.entrySet()) {
            String input = e.getKey();
            String expected = e.getValue();
            String actual = RegularEscapeUtil.basicEscape(input);
            assertEquals("Failed for input: \"" + input + "\"", expected, actual);
        }

        // Verify that passing null results in a NullPointerException
        try {
            RegularEscapeUtil.basicEscape(null);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
