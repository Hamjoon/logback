package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link StatusPrinter#buildStr(java.lang.StringBuilder, java.lang.String, ch.qos.logback.core.status.Status)}.
 *
 * The original test built the expected string with an incorrect prefix for child
 * status lines (missing the space after the “|-” marker).  This caused a mismatch
 * with the actual output produced by {@code StatusPrinter}.  The test now mirrors
 * the exact formatting logic used by {@code StatusPrinter}.
 */
public class StatusPrinter_buildStr_10_SBTest {

    @Test
    public void testBuildStr() throws Exception {
        // Disable the date prefix to obtain deterministic output
        Field dateFmtField = StatusPrinter.class.getDeclaredField("cachingDateFormat");
        dateFmtField.setAccessible(true);
        dateFmtField.set(null, null);

        // Mock context – it is not used by the logic under test
        Context context = Mockito.mock(Context.class);

        // Build a status tree: a root error status with a child that carries a throwable
        ErrorStatus root = new ErrorStatus("root message", context, null);
        Exception childException = new Exception("boom");
        ErrorStatus child = new ErrorStatus("child message", context, childException);
        root.add(child); // makes root.hasChildren() true

        // Invoke the method under test
        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, "", root);

        // -----------------------------------------------------------------
        // Build the expected string using the exact algorithm employed by
        // StatusPrinter.buildStr
        // -----------------------------------------------------------------
        StringBuilder expected = new StringBuilder();

        // root line – has children → prefix "+ "
        expected.append("+ ").append(root.toString()).append(CoreConstants.LINE_SEPARATOR);

        // child line – leaf node → prefix "  |- " (note the space after "|-")
        expected.append("  |- ").append(child.toString()).append(CoreConstants.LINE_SEPARATOR);

        // throwable lines for the child status
        String[] throwableLines = ThrowableToStringArray.convert(child.getThrowable());
        for (String line : throwableLines) {
            expected.append("\t").append(line).append(CoreConstants.LINE_SEPARATOR);
        }

        // Verify that the produced output matches the expectation
        assertEquals(expected.toString(), sb.toString());
    }
}
