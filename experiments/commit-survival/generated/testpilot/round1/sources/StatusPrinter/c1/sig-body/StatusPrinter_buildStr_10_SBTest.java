package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusPrinter_buildStr_10_SBTest {

    @Test
    public void testBuildStr() throws Exception {
        // Ensure deterministic output by disabling the date prefix
        Field dateFmtField = StatusPrinter.class.getDeclaredField("cachingDateFormat");
        dateFmtField.setAccessible(true);
        dateFmtField.set(null, null);

        // Mock context (not used by the test logic)
        Context context = Mockito.mock(Context.class);

        // Create a root status with a child; the child carries a throwable
        ErrorStatus root = new ErrorStatus("root message", context, null);
        Exception childException = new Exception("boom");
        ErrorStatus child = new ErrorStatus("child message", context, childException);
        root.add(child); // makes root.hasChildren() true

        // Build the string representation
        StringBuilder sb = new StringBuilder();
        StatusPrinter.buildStr(sb, "", root);

        // Build the expected string using the same algorithm as the method under test
        StringBuilder expected = new StringBuilder();

        // root line (has children → "+ ")
        expected.append("+ ").append(root.toString()).append(CoreConstants.LINE_SEPARATOR);

        // child line (no children → "  |-")
        expected.append("  |-").append(child.toString()).append(CoreConstants.LINE_SEPARATOR);

        // throwable lines for the child
        String[] throwableLines = ThrowableToStringArray.convert(child.getThrowable());
        for (String line : throwableLines) {
            expected.append("\t").append(line).append(CoreConstants.LINE_SEPARATOR);
        }

        // Verify the produced output matches the expectation
        assertEquals(expected.toString(), sb.toString());
    }
}
