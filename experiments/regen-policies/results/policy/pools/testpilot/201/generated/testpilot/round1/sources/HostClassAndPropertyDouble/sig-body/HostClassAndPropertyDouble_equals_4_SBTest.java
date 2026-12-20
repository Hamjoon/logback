package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_equals_4_SBTest {

    @Test
    public void testEquals() {
        // equal objects with same non‑null fields
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "length");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "length");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(a.equals(a)); // reflexive

        // comparison with null
        assertFalse(a.equals(null));

        // comparison with object of different type
        assertFalse(a.equals("some string"));

        // different hostClass
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "length");
        assertFalse(a.equals(c));

        // different propertyName
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(String.class, "size");
        assertFalse(a.equals(d));

        // both fields null – should be equal
        HostClassAndPropertyDouble e = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble f = new HostClassAndPropertyDouble(null, null);
        assertTrue(e.equals(f));
        assertTrue(f.equals(e));

        // one field null, the other not – should not be equal
        HostClassAndPropertyDouble g = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(null, "prop");
        assertFalse(e.equals(g));
        assertFalse(e.equals(h));
        assertFalse(g.equals(e));
        assertFalse(h.equals(e));
    }
}
