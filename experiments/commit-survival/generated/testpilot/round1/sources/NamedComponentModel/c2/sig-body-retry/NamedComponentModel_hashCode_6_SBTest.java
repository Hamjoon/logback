package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link NamedComponentModel#hashCode()}.
 */
public class NamedComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Create a model and set an initial name
        NamedComponentModel model = new NamedComponentModel();
        model.setName("initial");

        // Hash code must be stable when the object's state does not change
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, secondHash);

        // Changing the name should affect the hash code (because name participates in the calculation)
        model.setName("changed");
        int changedHash = model.hashCode();
        assertNotEquals("hashCode should change when the name changes", firstHash, changedHash);

        // Two different instances with the same name produce the same hash code
        // because NamedComponentModel's hashCode implementation is based solely on the name.
        NamedComponentModel anotherModel = new NamedComponentModel();
        anotherModel.setName("initial");
        int anotherHash = anotherModel.hashCode();
        assertEquals("Instances with identical state should have identical hashCodes",
                firstHash, anotherHash);
    }
}
