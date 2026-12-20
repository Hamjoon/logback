package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_buildStr_10_STest {

    @Test
    public void testBuildStr() {
        // Arrange: create a concrete Status (ErrorStatus) with a known level, message and a throwable
        int errorLevel = Status.ERROR;                     // logback defines ERROR = 2
        String message = "Test status message";
        RuntimeException cause = new RuntimeException("boom");
        // ErrorStatus sets its level to Status.ERROR internally
        Status status = new ErrorStatus(message, this, cause);

        StringBuilder sb = new StringBuilder();
        String indentation = "  ";

        // Act: invoke the method under test
        StatusPrinter.buildStr(sb, indentation, status);

        // Assert: the resulting string must contain the indentation, level, message and a line‑separator
        String result = sb.toString();

        // 1. indentation + level + space + message + line separator
        String expectedHeader = indentation + errorLevel + " " + message + System.lineSeparator();
        assertThat(result, startsWith(expectedHeader));

        // 2. the stack trace of the throwable must be present
        assertThat(result, containsString("java.lang.RuntimeException: boom"));
        // 3. at least one stack‑frame line should be present (the test method itself)
        assertThat(result,
                matchesPattern("(?s).*at .*StatusPrinter_buildStr_10_STest\\.testBuildStr\\(.*\\).*"));
    }
}
