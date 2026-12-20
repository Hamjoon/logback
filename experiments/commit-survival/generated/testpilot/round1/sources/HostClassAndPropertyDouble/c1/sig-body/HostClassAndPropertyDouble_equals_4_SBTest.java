package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link HostClassAndPropertyDouble#equals(Object)}.
 */
public class HostClassAndPropertyDouble_equals_4_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexivity)
        HostClassAndPropertyDouble self = new HostClassAndPropertyDouble(String.class, "myProp");
        assertTrue(self.equals(self));

        // null – should be false
        assertFalse(self.equals(null));

        // different type – should be false
        assertFalse(self.equals("some string"));

        // equal objects – same host class and property name
        HostClassAndPropertyDouble same = new HostClassAndPropertyDouble(String.class, "myProp");
        assertTrue(self.equals(same));
        assertTrue(same.equals(self));

        // different host class – should be false
        HostClassAndPropertyDouble diffHost = new HostClassAndPropertyDouble(Integer.class, "myProp");
        assertFalse(self.equals(diffHost));
        assertFalse(diffHost.equals(self));

        // different property name – should be false
        HostClassAndPropertyDouble diffProp = new HostClassAndPropertyDouble(String.class, "otherProp");
        assertFalse(self.equals(diffProp));
        assertFalse(diffProp.equals(self));

        // both fields null – should be true
        HostClassAndPropertyDouble bothNull1 = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble bothNull2 = new HostClassAndPropertyDouble(null, null);
        assertTrue(bothNull1.equals(bothNull2));
        assertTrue(bothNull2.equals(bothNull1));

        // one null hostClass, other non‑null – should be false
        HostClassAndPropertyDouble nullHost = new HostClassAndPropertyDouble(null, "myProp");
        HostClassAndPropertyDouble nonNullHost = new HostClassAndPropertyDouble(String.class, "myProp");
        assertFalse(nullHost.equals(nonNullHost));
        assertFalse(nonNullHost.equals(nullHost));

        // one null propertyName, other non‑null – should be false
        HostClassAndPropertyDouble nullProp = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble nonNullProp = new HostClassAndPropertyDouble(String.class, "myProp");
        assertFalse(nullProp.equals(nonNullProp));
        assertFalse(nonNullProp.equals(nullProp));
    }
}
