package ch.qos.logback.core.util;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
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
        // ----- Test a simple INFO status -------------------------------------------------
        StringBuilder sbInfo = new StringBuilder();
        String indentation = "  ";
        Status infoStatus = new InfoStatus("info message", this);
        StatusPrinter.buildStr(sbInfo, indentation, infoStatus);
        String infoResult = sbInfo.toString();

        // The result should contain the supplied indentation (it may be preceded by a timestamp)
        assertThat(infoResult, Matchers.containsString(indentation));
        // It should contain the level string (INFO) and the original message
        assertThat(infoResult, Matchers.containsString("INFO"));
        assertThat(infoResult, Matchers.containsString("info message"));

        // ----- Test an ERROR status that carries a throwable -----------------------------
        StringBuilder sbError = new StringBuilder();
        RuntimeException cause = new RuntimeException("boom");
        Status errorStatus = new ErrorStatus("error message", this, cause);
        StatusPrinter.buildStr(sbError, "", errorStatus);
        String errorResult = sbError.toString();

        // The result should contain the error level, the message and the throwable details
        assertThat(errorResult, Matchers.containsString("ERROR"));
        assertThat(errorResult, Matchers.containsString("error message"));
        assertThat(errorResult, Matchers.containsString("RuntimeException"));
        assertThat(errorResult, Matchers.containsString("boom"));
    }
}
