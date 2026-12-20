package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_equals_10_STest {

    @Test
    public void testEquals() {
        // Reflexive
        FormatInfo a = new FormatInfo(1, 2, true);
        assertTrue("Object should be equal to itself", a.equals(a));

        // Symmetric & consistent with equal fields
        FormatInfo b = new FormatInfo(1, 2, true);
        assertTrue("Objects with same state should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // Different maxLength
        FormatInfo c = new FormatInfo(1, 3, true);
        assertFalse("Different maxLength should make objects unequal", a.equals(c));

        // Different leftPad flag
        FormatInfo d = new FormatInfo(1, 2, false);
        assertFalse("Different leftPad should make objects unequal", a.equals(d));

        // Different minLength
        FormatInfo e = new FormatInfo(5, 2, true);
        assertFalse("Different minLength should make objects unequal", a.equals(e));

        // Null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // Different class comparison
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));
    }
}
