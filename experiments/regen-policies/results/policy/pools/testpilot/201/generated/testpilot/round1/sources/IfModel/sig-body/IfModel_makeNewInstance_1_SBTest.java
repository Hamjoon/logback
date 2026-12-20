package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original IfModel instance
        IfModel original = new IfModel();

        // Act: invoke the protected makeNewInstance() method (accessible because we are in the same package)
        IfModel newInstance = original.makeNewInstance();

        // Assert: a new, distinct instance is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertTrue("Returned object should be an instance of IfModel", newInstance instanceof IfModel);

        // Additional sanity checks: the newly created instance should have its fields in the default state.
        // Since the concrete fields are not part of the public API, we rely on the fact that a fresh
        // instance should not share any mutable state with the original. For example, modifying the
        // original after creation must not affect the new instance.
        // (No further assertions are needed for this simple factory method test.)
    }
}
