package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusPrinter#buildStr(StringBuilder, String, Status)}.
 */
public class StatusPrinter_buildStr_10_SBTest {

    @Test
    public void testBuildStr() {
        // Arrange: a simple status with ERROR level and a known message
        Status status = new StatusBase(Status.ERROR, "test message", null);
        StringBuilder sb = new StringBuilder();
        String indentation = ">>";

        // Act: invoke the method under test
        StatusPrinter.buildStr(sb, indentation, status);

        // Assert: the resulting string contains the indentation, level string and message
        String result = sb.toString();

        // The line separator used by StatusPrinter is platform dependent; we just verify its presence
        assertThat(result, Matchers.allOf(
                Matchers.startsWith(indentation),
                Matchers.containsString("ERROR"),
                Matchers.containsString("test message"),
                Matchers.containsString(System.lineSeparator())
        ));
    }
}
