package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertyModel#hashCode()}.
 */
public class PropertyModel_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Create first instance and populate fields
        PropertyModel p1 = new PropertyModel();
        p1.setFile("config.xml");
        p1.setResource("classpath:logback.xml");
        p1.setScopeStr("local");
        p1.setValue("myValue");

        // Create second instance with identical field values
        PropertyModel p2 = new PropertyModel();
        p2.setFile("config.xml");
        p2.setResource("classpath:logback.xml");
        p2.setScopeStr("local");
        p2.setValue("myValue");

        // Hash codes must be equal for objects with the same state
        assertEquals("Hash codes should be equal for identical objects", p1.hashCode(), p2.hashCode());

        // Repeated calls must return the same value (consistency)
        int firstCall = p1.hashCode();
        int secondCall = p1.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstCall, secondCall);

        // Change a field in the second object – hash code should change
        p2.setValue("differentValue");
        assertNotEquals("Hash codes should differ after a state change", p1.hashCode(), p2.hashCode());

        // Verify that hashCode incorporates the 'file' field as well
        p2.setValue("myValue"); // restore previous value
        p2.setFile("other-config.xml");
        assertNotEquals("Hash codes should differ when 'file' differs", p1.hashCode(), p2.hashCode());

        // Verify that hashCode incorporates the 'resource' field as well
        p2.setFile("config.xml"); // restore
        p2.setResource("classpath:other-logback.xml");
        assertNotEquals("Hash codes should differ when 'resource' differs", p1.hashCode(), p2.hashCode());

        // Verify that hashCode incorporates the 'scopeStr' field as well
        p2.setResource("classpath:logback.xml"); // restore
        p2.setScopeStr("global");
        assertNotEquals("Hash codes should differ when 'scopeStr' differs", p1.hashCode(), p2.hashCode());
    }
}
