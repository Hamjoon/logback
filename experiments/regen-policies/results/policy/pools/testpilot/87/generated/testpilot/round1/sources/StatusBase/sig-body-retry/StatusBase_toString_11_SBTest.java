package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_toString_11_SBTest {

    @Test
    public void testToString() {
        // 1. INFO level, no origin, no throwable
        InfoStatus sInfo = new InfoStatus("infoMessage");
        assertEquals("INFO infoMessage", sInfo.toString());

        // 2. WARN level, with origin, no throwable
        WarnStatus sWarn = new WarnStatus("warnMessage", "myOrigin");
        assertEquals("WARN in myOrigin - warnMessage", sWarn.toString());

        // 3. ERROR level, with origin and throwable
        Exception ex = new Exception("boom");
        ErrorStatus sError = new ErrorStatus("errorMessage", ex, "errorOrigin");
        assertEquals("ERROR in errorOrigin - errorMessage " + ex.toString(), sError.toString());
    }
}
