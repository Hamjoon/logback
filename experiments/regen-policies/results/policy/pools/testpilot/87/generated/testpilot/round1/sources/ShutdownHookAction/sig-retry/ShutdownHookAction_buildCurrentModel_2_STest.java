package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ShutdownHookAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ShutdownHookAction action = new ShutdownHookAction();

        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String elementName = "shutdownHook";

        // Act
        Model model = action.buildCurrentModel(ic, elementName, attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ShutdownHookModel", model instanceof ShutdownHookModel);

        // The model should carry the element name as its name (the typical contract for buildCurrentModel)
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals("Model name should match the element name", elementName, shutdownHookModel.getName());
    }
}
