package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StatusPrinter_buildStr_10_STest {

    @Test
    public void testBuildStr() {
        // ----- Scenario 1: Status with a throwable -----
        RuntimeException ex = new RuntimeException("boom");
        Status statusWithThrowable = new ErrorStatus("test message", this, ex);
        StringBuilder sb1 = new StringBuilder();

        // invoke the method under test
        StatusPrinter.buildStr(sb1, ">>", statusWithThrowable);

        // build the expected string manually
        StringBuilder expected1 = new StringBuilder();
        expected1.append(">>");
        expected1.append(statusWithThrowable.getLevelString()); // corrected method name
        expected1.append(" ");
        expected1.append(statusWithThrowable.getMessage());
        expected1.append(CoreConstants.LINE_SEPARATOR);
        String[] lines = ThrowableToStringArray.convert(ex);
        for (String line : lines) {
            expected1.append(">>\t");
            expected1.append(line);
            expected1.append(CoreConstants.LINE_SEPARATOR);
        }

        assertEquals("Output with throwable does not match expected format",
                expected1.toString(), sb1.toString());

        // ----- Scenario 2: Status without a throwable -----
        Status statusWithoutThrowable = new ErrorStatus("simple message", this);
        StringBuilder sb2 = new StringBuilder();

        StatusPrinter.buildStr(sb2, "--", statusWithoutThrowable);

        StringBuilder expected2 = new StringBuilder();
        expected2.append("--");
        expected2.append(statusWithoutThrowable.getLevelString()); // corrected method name
        expected2.append(" ");
        expected2.append(statusWithoutThrowable.getMessage());
        expected2.append(CoreConstants.LINE_SEPARATOR);
        // no stack‑trace lines should be appended

        assertEquals("Output without throwable does not match expected format",
                expected2.toString(), sb2.toString());
    }
}
