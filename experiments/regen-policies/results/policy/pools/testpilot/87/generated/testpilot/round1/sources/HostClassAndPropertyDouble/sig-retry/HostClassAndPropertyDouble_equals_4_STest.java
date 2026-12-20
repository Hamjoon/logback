package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDouble_equals_4_STest {

    // Dummy classes used as host classes for the test
    private static class Foo {}
    private static class Other {}

    @Test
    public void testEquals() {
        // two instances with identical state
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Foo.class, "bar");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Foo.class, "bar");

        // reflexivity
        assertTrue(a.equals(a));

        // symmetry & consistency
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(a.equals(b)); // repeat to check consistency

        // equality must depend on both fields
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Foo.class, "baz");
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(Other.class, "bar");
        assertFalse(a.equals(c)); // different property name
        assertFalse(a.equals(d)); // different host class

        // comparison with null must be false
        assertFalse(a.equals(null));

        // comparison with a different type must be false
        assertFalse(a.equals("some string"));

        // hashCode contract: equal objects have same hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // Hamcrest assertions for readability
        assertThat(a, is(equalTo(b)));
        assertThat(a, not(equalTo(c)));
        assertThat(a, not(equalTo(d)));
        assertThat(a, not(equalTo(null)));
        assertThat(a, not(equalTo((Object) "different type")));
    }
}
