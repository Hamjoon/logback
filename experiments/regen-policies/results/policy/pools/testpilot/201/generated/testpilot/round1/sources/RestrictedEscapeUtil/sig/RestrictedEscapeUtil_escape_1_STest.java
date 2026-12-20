package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RestrictedEscapeUtil_escape_1_STest {

    @Test
    public void testEscape() {
        // ----- valid escape character -----
        StringBuffer buf = new StringBuffer();
        // 'b' is present in the allowed escape characters "abc"
        RestrictedEscapeUtil.escape("abc", buf, 'b', 10);
        assertEquals("The buffer should contain the escaped character", "b", buf.toString());

        // ----- invalid escape character -----
        StringBuffer bufInvalid = new StringBuffer();
        try {
            // 'x' is NOT present in the allowed escape characters "abc"
            RestrictedEscapeUtil.escape("abc", bufInvalid, 'x', 20);
            fail("Expected IllegalArgumentException for an invalid escape character");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the pointer position
            assertTrue("Exception message should contain the pointer value",
                    e.getMessage().contains("20"));
        }
    }
}
