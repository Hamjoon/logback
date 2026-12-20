package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class TimestampAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Instance under test
        TimestampAction action = new TimestampAction();

        // Use a real (minimal) Context instead of a mock – this satisfies the
        // internal checks performed by TimestampAction.validPreconditions().
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new ContextBase());

        // ---------- Case 1: correct element name and a non‑empty key ----------
        Attributes attrsCase1 = Mockito.mock(Attributes.class);
        Mockito.when(attrsCase1.getValue("key")).thenReturn("myTimestampKey");
        boolean okCase1 = action.validPreconditions(ctx, "timestamp", attrsCase1);
        assertTrue("validPreconditions should return true when element name is 'timestamp' and key is present", okCase1);

        // ---------- Case 2: incorrect element name ----------
        Attributes attrsCase2 = Mockito.mock(Attributes.class);
        // key value does not matter for this case; still provide a non‑null value
        Mockito.when(attrsCase2.getValue("key")).thenReturn("anyKey");
        boolean okCase2 = action.validPreconditions(ctx, "notTimestamp", attrsCase2);
        assertFalse("validPreconditions should return false when element name is not 'timestamp'", okCase2);

        // ---------- Case 3: correct element name but missing/empty key ----------
        Attributes attrsCase3 = Mockito.mock(Attributes.class);
        // Simulate missing key attribute
        Mockito.when(attrsCase3.getValue("key")).thenReturn(null);
        boolean okCase3 = action.validPreconditions(ctx, "timestamp", attrsCase3);
        assertFalse("validPreconditions should return false when key attribute is missing or empty", okCase3);
    }
}
