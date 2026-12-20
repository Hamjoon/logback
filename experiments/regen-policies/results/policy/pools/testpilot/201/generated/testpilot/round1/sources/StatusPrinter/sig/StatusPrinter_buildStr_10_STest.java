package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_buildStr_10_STest {

    @Test
    public void testBuildStr() {
        // Arrange: create a Status with a known level, message and a throwable
        int errorLevel = Status.ERROR;                     // logback defines ERROR = 2
        String message = "Test status message";
        RuntimeException cause = new RuntimeException("boom");
        Status status = new Status(errorLevel, message, cause);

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
        assertThat(result, matchesPattern("(?s).*at .*StatusPrinter_buildStr_10_STest\\.testBuildStr\\(.*\\).*"));
    }
}
