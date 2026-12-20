package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class IncludeAction_makeNewResourceModel_1_SBTest {

    @Test
    public void testMakeNewResourceModel() throws Exception {
        // Create a concrete instance of IncludeAction (it is not abstract)
        IncludeAction action = new IncludeAction();

        // Access the protected method via reflection
        Method makeNewResourceModelMethod = IncludeAction.class
                .getDeclaredMethod("makeNewResourceModel");
        makeNewResourceModelMethod.setAccessible(true);

        // Invoke the method twice to ensure a fresh instance each time
        ResourceModel model1 = (ResourceModel) makeNewResourceModelMethod.invoke(action);
        ResourceModel model2 = (ResourceModel) makeNewResourceModelMethod.invoke(action);

        // Basic sanity checks
        assertNotNull("The returned model should not be null", model1);
        assertNotNull("The second returned model should not be null", model2);

        // Verify the concrete type is IncludeModel
        assertTrue("Returned model should be an instance of IncludeModel",
                model1 instanceof IncludeModel);
        assertTrue("Returned model should be an instance of IncludeModel",
                model2 instanceof IncludeModel);

        // Ensure that each call returns a new object (not the same reference)
        assertNotSame("Each invocation should produce a distinct object",
                model1, model2);
    }
}
