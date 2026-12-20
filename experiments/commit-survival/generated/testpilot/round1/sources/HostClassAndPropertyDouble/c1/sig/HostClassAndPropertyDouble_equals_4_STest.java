package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_equals_4_STest {

    @Test
    public void testEquals() {
        // same instance – reflexive
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "myProp");
        assertTrue("Object should be equal to itself", a.equals(a));

        // different instances with same state – symmetric
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "myProp");
        assertTrue("Objects with same host class and property must be equal", a.equals(b));
        assertTrue("Symmetry: b should be equal to a", b.equals(a));

        // different host class
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "myProp");
        assertFalse("Objects with different host class must not be equal", a.equals(c));

        // different property
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(String.class, "otherProp");
        assertFalse("Objects with different property must not be equal", a.equals(d));

        // null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // comparison with unrelated type
        assertFalse("Object must not be equal to an instance of a different class", a.equals("someString"));
    }
}
