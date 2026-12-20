package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Test that {@link SerializeModelAction#buildCurrentModel} correctly creates a
 * {@link SerializeModelModel} and populates its {@code file} property.
 */
public class SerializeModelAction_buildCurrentModel_1_SBTest {

    /**
     * Helper subclass that exposes the protected {@code buildCurrentModel}
     * method as a public one for testing purposes.
     */
    private static class TestSerializeModelAction extends SerializeModelAction {
        public Model invokeBuild(SaxEventInterpretationContext ic, String name, Attributes a) {
            return super.buildCurrentModel(ic, name, a);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedFile = "myModel.xml";
        Mockito.when(attrs.getValue("file")).thenReturn(expectedFile);

        TestSerializeModelAction action = new TestSerializeModelAction();

        // Act
        Model model = action.invokeBuild(ctx, "serializeModel", attrs);

        // Assert
        assertTrue("Returned model should be a SerializeModelModel", model instanceof SerializeModelModel);
        SerializeModelModel serializeModelModel = (SerializeModelModel) model;
        assertEquals("File attribute should be set correctly", expectedFile, serializeModelModel.getFile());
    }
}
