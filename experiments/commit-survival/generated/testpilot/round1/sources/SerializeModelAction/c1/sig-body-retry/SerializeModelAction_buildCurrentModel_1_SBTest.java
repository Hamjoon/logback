package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SerializeModelAction_buildCurrentModel_1_SBTest {

    /**
     * Concrete subclass that makes the protected {@code buildCurrentModel}
     * method visible for the test.
     */
    private static class TestSerializeModelAction extends SerializeModelAction {
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ic,
                                             String name,
                                             Attributes a) {
            return super.buildCurrentModel(ic, name, a);
        }
    }

    /**
     * Verify that {@link SerializeModelAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates a {@link SerializeModelModel} and correctly copies the {@code file} attribute.
     */
    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the required collaborators
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedFile = "my-config.xml";

        // The action expects the attribute name defined by SerializeModelAction.FILE_ATTRIBUTE
        Mockito.when(attrs.getValue(SerializeModelAction.FILE_ATTRIBUTE)).thenReturn(expectedFile);

        // Use the concrete subclass that exposes the protected method
        TestSerializeModelAction action = new TestSerializeModelAction();

        // Act
        Model model = action.exposeBuildCurrentModel(ctx, "anyName", attrs);

        // Assert – the returned model must be a SerializeModelModel with the correct file value
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SerializeModelModel",
                model instanceof SerializeModelModel);

        SerializeModelModel serializeModelModel = (SerializeModelModel) model;
        assertEquals("File attribute should be transferred to the model",
                expectedFile, serializeModelModel.getFile());
    }
}
