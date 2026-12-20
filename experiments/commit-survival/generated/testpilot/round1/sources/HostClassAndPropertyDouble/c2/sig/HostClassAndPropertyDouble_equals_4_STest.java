package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_equals_4_STest {

    @Test
    public void testEquals() {
        // objects with identical state
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble("com.example.Foo", "bar");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble("com.example.Foo", "bar");

        // objects that differ in one field
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble("com.example.Baz", "bar"); // different hostClass
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble("com.example.Foo", "baz"); // different propertyName

        // objects that differ in both fields
        HostClassAndPropertyDouble e = new HostClassAndPropertyDouble("X", "Y");
        HostClassAndPropertyDouble f = new HostClassAndPropertyDouble("Y", "X");

        // reflexivity
        assertTrue("Object should be equal to itself", a.equals(a));

        // symmetry and consistency for equal objects
        assertTrue("Objects with same hostClass and propertyName should be equal", a.equals(b));
        assertTrue("Symmetric equality should hold", b.equals(a));

        // null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // different type comparison
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));

        // inequality when hostClass differs
        assertFalse("Objects with different hostClass should not be equal", a.equals(c));

        // inequality when propertyName differs
        assertFalse("Objects with different propertyName should not be equal", a.equals(d));

        // inequality when both fields differ
        assertFalse("Objects with both fields different should not be equal", e.equals(f));
    }
}
