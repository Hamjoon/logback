package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an ElseModel instance
        ElseModel original = new ElseModel();

        // Act: invoke the protected makeNewInstance method (accessible because the test is in the same package)
        ElseModel copy = original.makeNewInstance();

        // Assert: a new, non‑null ElseModel instance is returned
        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("makeNewInstance should return a different instance", original, copy);
        assertTrue("Returned object should be an ElseModel", copy instanceof ElseModel);
    }
}
