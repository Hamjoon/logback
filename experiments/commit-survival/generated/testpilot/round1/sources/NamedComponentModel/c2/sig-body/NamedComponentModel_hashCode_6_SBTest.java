package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // A new instance with the same name as the original (before change) will have a different hash
        // because super.hashCode() (from the parent class) is also part of the calculation.
        NamedComponentModel anotherModel = new NamedComponentModel();
        anotherModel.setName("initial");
        int anotherHash = anotherModel.hashCode();
        assertNotEquals("Different instances should not have identical hashCodes even if the name matches",
                firstHash, anotherHash);
    }
}
