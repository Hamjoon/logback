package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class SerializeModelAction_buildCurrentModel_1_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedFile = "myModel.xml";
        Mockito.when(attrs.getValue("file")).thenReturn(expectedFile);

        // Create a subclass that exposes the protected method
        SerializeModelAction action = new SerializeModelAction() {
            public Model invokeBuild(SaxEventInterpretationContext ic, String name, Attributes a) {
                return super.buildCurrentModel(ic, name, a);
            }
        };

        // Act
        Model model = action.invokeBuild(ctx, "serializeModel", attrs);

        // Assert
        assertTrue("Returned model should be a SerializeModelModel", model instanceof SerializeModelModel);
        SerializeModelModel serializeModelModel = (SerializeModelModel) model;
        assertEquals("File attribute should be set correctly", expectedFile, serializeModelModel.getFile());
    }
}
