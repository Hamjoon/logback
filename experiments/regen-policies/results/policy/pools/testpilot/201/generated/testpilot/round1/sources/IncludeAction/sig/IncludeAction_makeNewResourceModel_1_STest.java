package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeAction_makeNewResourceModel_1_STest {

    @Test
    public void testMakeNewResourceModel() {
        // Arrange: create an instance of the class under test.
        IncludeAction includeAction = new IncludeAction();

        // Act: invoke the protected method (accessible because the test is in the same package).
        ResourceModel resourceModel = includeAction.makeNewResourceModel();

        // Assert: the returned object should be a non‑null IncludeModel.
        assertNotNull("makeNewResourceModel() must not return null", resourceModel);
        assertTrue("Returned model should be an instance of IncludeModel",
                resourceModel instanceof IncludeModel);
        assertEquals("Returned model should be exactly of type IncludeModel",
                IncludeModel.class, resourceModel.getClass());
    }
}
