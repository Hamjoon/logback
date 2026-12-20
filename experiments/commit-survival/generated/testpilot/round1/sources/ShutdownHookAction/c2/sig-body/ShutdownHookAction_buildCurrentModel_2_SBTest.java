package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ShutdownHookAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyShutdownHook";

        // The action reads the attribute value using the constant CLASS_ATTRIBUTE.
        // Stubbing getValue for any attribute name is sufficient for this test.
        Mockito.when(attrs.getValue(Mockito.anyString())).thenReturn(expectedClassName);

        // Act
        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ShutdownHookModel", model instanceof ShutdownHookModel);
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals("Class name should be set from the attribute", expectedClassName, shutdownHookModel.getClassName());
    }
}
