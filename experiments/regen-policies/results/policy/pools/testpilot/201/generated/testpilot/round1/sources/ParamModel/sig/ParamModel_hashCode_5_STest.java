package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create two identical ParamModel instances
        ParamModel p1 = new ParamModel();
        p1.setName("foo");
        p1.setValue("bar");

        ParamModel p2 = new ParamModel();
        p2.setName("foo");
        p2.setValue("bar");

        // Hash codes must be equal for equal objects
        assertEquals(p1.hashCode(), p2.hashCode());

        // Changing a field should affect the hash code
        p2.setValue("baz");
        assertNotEquals(p1.hashCode(), p2.hashCode());

        // Hash code must be consistent across multiple invocations
        int first = p1.hashCode();
        assertEquals(first, p1.hashCode());
        assertEquals(first, p1.hashCode());
    }
}
