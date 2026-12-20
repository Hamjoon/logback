package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link StatusBase#equals(Object)}.
 */
public class StatusBase_equals_12_SBTest {

    @Test
    public void testEquals() throws Exception {
        // Use concrete subclasses of StatusBase (InfoStatus) because StatusBase is abstract.
        StatusBase sb1 = new InfoStatus("msg", null);
        StatusBase sb2 = new InfoStatus("msg", null);

        // force the same timestamp (the default constructor uses System.currentTimeMillis())
        setField(sb1, "timestamp", 1_000L);
        setField(sb2, "timestamp", 1_000L);

        // reflexive
        assertTrue("object must be equal to itself", sb1.equals(sb1));

        // symmetric and logical equality
        assertTrue("objects with same fields must be equal", sb1.equals(sb2));
        assertTrue("symmetry of equals", sb2.equals(sb1));

        // comparison with null and unrelated type
        assertFalse("must return false when compared with null", sb1.equals(null));
        assertFalse("must return false when compared with different class", sb1.equals(new Object()));

        // change level – should break equality
        setField(sb2, "level", Status.ERROR);
        assertFalse("different level must make objects unequal", sb1.equals(sb2));

        // restore level, change message – should also break equality
        setField(sb2, "level", Status.INFO);
        setField(sb2, "message", "different");
        assertFalse("different message must make objects unequal", sb1.equals(sb2));
    }

    /**
     * Utility to set a (protected or private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
