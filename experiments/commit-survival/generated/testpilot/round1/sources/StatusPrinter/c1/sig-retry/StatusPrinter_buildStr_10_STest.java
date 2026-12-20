package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusPrinter#buildStr(StringBuilder, String, Status)}.
 */
public class StatusPrinter_buildStr_10_STest {

    @Test
    public void testBuildStr() {
        // -----------------------------------------------------------------
        // 1) Status without a throwable
        // -----------------------------------------------------------------
        Context ctx = Mockito.mock(Context.class);
        String message = "Test error without throwable";
        Status statusNoThrowable = new ErrorStatus(message, ctx);

        StringBuilder sbNoThrowable = new StringBuilder();
        String indentation1 = "  ";
        StatusPrinter.buildStr(sbNoThrowable, indentation1, statusNoThrowable);
        String resultNoThrowable = sbNoThrowable.toString();

        String expectedNoThrowable = indentation1
                + StatusUtil.levelStr(statusNoThrowable)   // <-- fixed
                + " " + message
                + CoreConstants.LINE_SEPARATOR;

        assertEquals("StringBuilder content for a status without throwable is incorrect",
                expectedNoThrowable, resultNoThrowable);

        // -----------------------------------------------------------------
        // 2) Status with a throwable
        // -----------------------------------------------------------------
        Throwable cause = new IllegalArgumentException("bad argument");
        Status statusWithThrowable = new ErrorStatus(message, ctx, cause);

        StringBuilder sbWithThrowable = new StringBuilder();
        String indentation2 = ">>";
        StatusPrinter.buildStr(sbWithThrowable, indentation2, statusWithThrowable);
        String resultWithThrowable = sbWithThrowable.toString();

        // Verify the first line (level + message) is correctly formatted
        String firstLineExpected = indentation2
                + StatusUtil.levelStr(statusWithThrowable)   // <-- fixed
                + " " + message;
        assertTrue("First line should contain level and message",
                resultWithThrowable.startsWith(firstLineExpected));

        // Verify that the throwable's class name appears somewhere in the output
        assertThat("Throwable class name must be present",
                resultWithThrowable, Matchers.containsString(IllegalArgumentException.class.getName()));

        // Verify each subsequent line (stack‑trace lines) is prefixed with indentation + a tab
        String[] lines = resultWithThrowable.split(CoreConstants.LINE_SEPARATOR);
        // The first line is the status line; all following lines belong to the stack trace
        for (int i = 1; i < lines.length; i++) {
            assertTrue("Stack‑trace line should be indented with a tab",
                    lines[i].startsWith(indentation2 + "\t"));
        }
    }
}
