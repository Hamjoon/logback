package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ScanException_getCause_1_SBTest {

    @Test
    public void testGetCause() {
        // case 1: a non‑null cause is supplied
        IllegalArgumentException cause = new IllegalArgumentException("invalid argument");
        ScanException withCause = new ScanException("error with cause", cause);
        assertSame("getCause() should return the supplied cause", cause, withCause.getCause());

        // case 2: no cause is supplied (null)
        ScanException withoutCause = new ScanException("error without cause");
        assertNull("getCause() should return null when no cause is supplied", withoutCause.getCause());
    }
}
