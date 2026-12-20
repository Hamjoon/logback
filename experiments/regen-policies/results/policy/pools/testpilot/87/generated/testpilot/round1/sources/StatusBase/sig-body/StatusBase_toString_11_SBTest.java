package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_toString_11_SBTest {

    @Test
    public void testToString() {
        // 1. INFO level, no origin, no throwable
        StatusBase sInfo = new StatusBase(StatusBase.Level.INFO, "infoMessage", null) {};
        assertEquals("INFO infoMessage", sInfo.toString());

        // 2. WARN level, with origin, no throwable
        StatusBase sWarn = new StatusBase(StatusBase.Level.WARN, "warnMessage", null) {};
        sWarn.setOrigin("myOrigin");
        assertEquals("WARN in myOrigin - warnMessage", sWarn.toString());

        // 3. ERROR level, with origin and throwable
        Exception ex = new Exception("boom");
        StatusBase sError = new StatusBase(StatusBase.Level.ERROR, "errorMessage", ex) {};
        sError.setOrigin("errorOrigin");
        assertEquals("ERROR in errorOrigin - errorMessage " + ex.toString(), sError.toString());
    }
}
