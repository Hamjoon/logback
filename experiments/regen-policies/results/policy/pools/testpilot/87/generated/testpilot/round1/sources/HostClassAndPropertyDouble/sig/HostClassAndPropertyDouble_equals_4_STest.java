package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDouble_equals_4_STest {

    @Test
    public void testEquals() {
        // Create two instances with identical state
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble("com.example.Foo", "bar");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble("com.example.Foo", "bar");

        // Reflexivity
        assertTrue(a.equals(a));

        // Symmetry and consistency
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(a.equals(b)); // call again to check consistency

        // Equality must be based on both fields
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble("com.example.Foo", "baz");
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble("com.example.Other", "bar");
        assertFalse(a.equals(c)); // different property name
        assertFalse(a.equals(d)); // different host class

        // Comparison with null must return false
        assertFalse(a.equals(null));

        // Comparison with an object of a different type must return false
        assertFalse(a.equals("some string"));

        // HashCode contract: equal objects must have same hashCode (optional but good to verify)
        assertEquals(a.hashCode(), b.hashCode());

        // Use Hamcrest for a more expressive assertion
        assertThat(a, is(equalTo(b)));
        assertThat(a, not(equalTo(c)));
        assertThat(a, not(equalTo(d)));
        assertThat(a, not(equalTo(null)));
        assertThat(a, not(equalTo((Object) "different type")));
    }
}
