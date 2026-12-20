package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusPrinter_print_6_SBTest {

    @Test
    public void testPrint_nullContext_throwsIllegalArgumentException() {
        try {
            StatusPrinter.print(null, 0L);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("Context argument cannot be null", e.getMessage());
        }
    }
}
