package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_equals_4_SBTest {

    @Test
    public void testEquals() {
        // basic equal objects
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue("Reflexive: object should equal itself", a.equals(a));
        assertTrue("Symmetric: objects with same state should be equal", a.equals(b));
        assertTrue("Symmetric: objects with same state should be equal (reverse)", b.equals(a));

        // different hostClass
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Different hostClass should make objects unequal", a.equals(c));

        // different propertyName
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(String.class, "other");
        assertFalse("Different propertyName should make objects unequal", a.equals(d));

        // both fields null
        HostClassAndPropertyDouble e = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble f = new HostClassAndPropertyDouble(null, null);
        assertTrue("Both null fields should be considered equal", e.equals(f));

        // one null hostClass
        HostClassAndPropertyDouble g = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("One null hostClass should make objects unequal", g.equals(h));

        // one null propertyName
        HostClassAndPropertyDouble i = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble j = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("One null propertyName should make objects unequal", i.equals(j));

        // null argument
        assertFalse("Comparing with null should return false", a.equals(null));

        // different class argument
        assertFalse("Comparing with an object of another class should return false", a.equals("some string"));
    }
}
