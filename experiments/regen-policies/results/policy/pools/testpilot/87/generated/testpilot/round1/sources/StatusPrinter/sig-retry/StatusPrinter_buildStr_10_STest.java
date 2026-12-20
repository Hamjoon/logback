package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusPrinter#buildStr(StringBuilder, String, Status)}.
 */
public class StatusPrinter_buildStr_10_STest {

    @Test
    public void testBuildStr() {
        // -----------------------------------------------------------------
        // 1) Simple status without a throwable
        // -----------------------------------------------------------------
        StringBuilder sb = new StringBuilder();
        String indentation = ">>";

        // create a simple INFO status (concrete implementation)
        Status simpleStatus = new InfoStatus("hello world", null);
        StatusPrinter.buildStr(sb, indentation, simpleStatus);

        String expectedSimple = indentation + "INFO hello world" + System.lineSeparator();
        assertEquals("The built string for a simple status is not as expected",
                expectedSimple, sb.toString());

        // -----------------------------------------------------------------
        // 2) Status that carries a throwable – we expect the stack‑trace lines
        //    to be prefixed with the indentation plus a tab character.
        // -----------------------------------------------------------------
        sb.setLength(0); // reuse the same StringBuilder
        Exception cause = new IllegalArgumentException("boom");
        // create an ERROR status (concrete implementation) with a throwable
        Status errorStatus = new ErrorStatus("something went wrong", null, cause);
        StatusPrinter.buildStr(sb, indentation, errorStatus);

        String result = sb.toString();

        // first line must contain level, message and a line separator
        String firstLine = indentation + "ERROR something went wrong" + System.lineSeparator();
        assertTrue("First line of the output is incorrect",
                result.startsWith(firstLine));

        // the rest of the lines are the printed stack trace; each must start
        // with the indentation followed by a tab character.
        String[] lines = result.split(System.lineSeparator());
        for (int i = 1; i < lines.length; i++) {
            assertTrue("Stack‑trace line " + i + " does not start with expected indentation",
                    lines[i].startsWith(indentation + "\t"));
        }

        // the exception type and message must appear somewhere in the output
        assertThat("The throwable's description should be present",
                result, Matchers.containsString("IllegalArgumentException: boom"));
    }
}
