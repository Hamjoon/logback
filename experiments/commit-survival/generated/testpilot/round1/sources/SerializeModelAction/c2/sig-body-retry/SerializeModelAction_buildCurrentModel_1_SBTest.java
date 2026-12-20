package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link SerializeModelAction}.
 * The method is exercised via a small public wrapper defined in a concrete subclass.
 */
public class SerializeModelAction_buildCurrentModel_1_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code buildCurrentModel} method as a public one.
     */
    private static class TestAction extends SerializeModelAction {
        public Model invokeBuild(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Create an instance of the subclass that exposes the protected method.
        TestAction action = new TestAction();

        // Mock the required collaborators.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // The SerializeModelAction expects an attribute named "file".
        Mockito.when(attrs.getValue("file")).thenReturn("test-output.xml");

        // Invoke the method under test.
        Model result = action.invokeBuild(ctx, "anyName", attrs);

        // Verify the result type.
        assertTrue("Result should be a SerializeModelModel", result instanceof SerializeModelModel);

        // Verify that the file attribute was correctly transferred to the model.
        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertEquals("test-output.xml", serializeModel.getFile());
    }
}
