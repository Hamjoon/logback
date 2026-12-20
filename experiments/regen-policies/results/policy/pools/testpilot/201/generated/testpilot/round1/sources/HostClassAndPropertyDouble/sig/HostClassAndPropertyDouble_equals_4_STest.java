package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_equals_4_STest {

    @Test
    public void testEquals() {
        // objects with identical host class and property should be equal
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "length");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "length");
        assertTrue("Objects with same host class and property must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));

        // objects with different host class must not be equal
        HostClassAndPropertyDouble differentHost = new HostClassAndPropertyDouble(Integer.class, "length");
        assertFalse("Objects with different host class must not be equal", a.equals(differentHost));

        // objects with different property must not be equal
        HostClassAndPropertyDouble differentProperty = new HostClassAndPropertyDouble(String.class, "size");
        assertFalse("Objects with different property must not be equal", a.equals(differentProperty));

        // comparison with null must return false
        assertFalse("Comparison with null must return false", a.equals(null));

        // comparison with an unrelated type must return false
        assertFalse("Comparison with unrelated type must return false", a.equals("some string"));
    }
}
