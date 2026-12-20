package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_STest {

    @Test
    public void testEquals() {
        // Empty paths should be equal
        ElementPath empty1 = new ElementPath();
        ElementPath empty2 = new ElementPath();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty2.equals(empty1));
        assertTrue(empty1.equals(empty1)); // reflexive

        // Paths with identical elements should be equal
        ElementPath p1 = new ElementPath();
        ElementPath p2 = new ElementPath();
        p1.addElement("configuration");
        p1.addElement("appender");
        p2.addElement("configuration");
        p2.addElement("appender");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // Paths with different elements should not be equal
        ElementPath p3 = new ElementPath();
        p3.addElement("configuration");
        p3.addElement("logger");
        assertFalse(p1.equals(p3));
        assertFalse(p3.equals(p1));

        // Equality must be false when compared with null
        assertFalse(p1.equals(null));

        // Equality must be false when compared with an object of another type
        assertFalse(p1.equals("some string"));
    }
}
