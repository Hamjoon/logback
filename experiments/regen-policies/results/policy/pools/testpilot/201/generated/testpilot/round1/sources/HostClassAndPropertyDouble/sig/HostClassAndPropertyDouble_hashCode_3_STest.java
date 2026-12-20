package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDouble_hashCode_3_STest {

    @Test
    public void testHashCode() {
        // two objects with identical state must have identical hash codes
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "length");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "length");
        assertThat(a.hashCode(), is(b.hashCode()));

        // objects that differ in at least one field should (very likely) have different hash codes
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "value");
        assertThat(a.hashCode(), not(is(c.hashCode())));

        // hashCode must be consistent across multiple invocations
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(null, null);
        int first = d.hashCode();
        int second = d.hashCode();
        assertThat(first, is(second));
    }
}
