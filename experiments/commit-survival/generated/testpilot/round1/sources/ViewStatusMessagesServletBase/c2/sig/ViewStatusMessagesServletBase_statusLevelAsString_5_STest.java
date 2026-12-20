package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ViewStatusMessagesServletBase_statusLevelAsString_5_STest {

    @Test
    public void testStatusLevelAsString() {
        // Create a minimal concrete instance of the abstract class.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // Not needed for this test.
                return null;
            }
        };

        // INFO level
        Status infoStatus = new Status(Status.INFO, "info message", null);
        assertEquals(CoreConstants.INFO_STR, servlet.statusLevelAsString(infoStatus));

        // WARN level
        Status warnStatus = new Status(Status.WARN, "warn message", null);
        assertEquals(CoreConstants.WARN_STR, servlet.statusLevelAsString(warnStatus));

        // ERROR level
        Status errorStatus = new Status(Status.ERROR, "error message", null);
        assertEquals(CoreConstants.ERROR_STR, servlet.statusLevelAsString(errorStatus));

        // Unknown/unsupported level – the implementation falls back to the numeric value.
        // We construct a Status with a custom level that is not INFO/WARN/ERROR.
        int unknownLevel = 99;
        Status unknownStatus = new Status(unknownLevel, "unknown level", null);
        // The method returns the integer as a string when it does not match known constants.
        assertEquals(String.valueOf(unknownLevel), servlet.statusLevelAsString(unknownStatus));
    }
}
