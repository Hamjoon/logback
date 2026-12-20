package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class HostClassAndPropertyDouble_equals_4_SBTest {

    @Test
    public void testEquals() throws Exception {
        // basic non‑null values
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "length");
        // reflexive
        assertTrue(a.equals(a));
        // null comparison
        assertFalse(a.equals(null));
        // different type
        assertFalse(a.equals("some string"));
        // equal another instance with same state
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "length");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        // different hostClass
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "length");
        assertFalse(a.equals(c));
        // different propertyName
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(String.class, "size");
        assertFalse(a.equals(d));

        // ---- null‑field scenarios (using reflection to inject nulls) ----
        HostClassAndPropertyDouble e = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble f = new HostClassAndPropertyDouble(String.class, "prop");
        setField(e, "hostClass", null);
        setField(f, "hostClass", null);
        setField(e, "propertyName", null);
        setField(f, "propertyName", null);
        // both fields null → should be equal
        assertTrue(e.equals(f));

        // one object with null hostClass, the other with non‑null hostClass
        HostClassAndPropertyDouble g = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(String.class, "prop");
        setField(g, "hostClass", null);
        setField(g, "propertyName", null);
        setField(h, "hostClass", String.class);
        setField(h, "propertyName", null);
        assertFalse(g.equals(h));
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
