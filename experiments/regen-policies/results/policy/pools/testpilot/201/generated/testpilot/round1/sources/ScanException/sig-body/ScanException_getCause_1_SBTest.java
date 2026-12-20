package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ScanException_getCause_1_SBTest {

    @Test
    public void testGetCause() {
        // case 1: non‑null cause
        Throwable rootCause = new RuntimeException("root");
        ScanException exWithCause = new ScanException("error with cause", rootCause);
        assertSame("getCause() should return the exact cause supplied to the constructor", 
                   rootCause, exWithCause.getCause());

        // case 2: null cause
        ScanException exWithoutCause = new ScanException("error without cause", null);
        assertNull("getCause() should return null when no cause is supplied", 
                   exWithoutCause.getCause());
    }
}
