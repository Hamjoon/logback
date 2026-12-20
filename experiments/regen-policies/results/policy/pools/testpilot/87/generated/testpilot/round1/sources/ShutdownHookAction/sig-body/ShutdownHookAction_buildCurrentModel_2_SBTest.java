package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ShutdownHookAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method public
     * so that it can be invoked from the test.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyShutdownHook";

        // The attribute name used by ShutdownHookAction is defined as CLASS_ATTRIBUTE = "class"
        Mockito.when(mockAttributes.getValue("class")).thenReturn(expectedClassName);

        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // Act
        Model model = action.callBuildCurrentModel(mockContext, "shutdownHook", mockAttributes);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ShutdownHookModel", model instanceof ShutdownHookModel);

        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals("Class name should be taken from the attribute",
                expectedClassName, shutdownHookModel.getClassName());
    }
}
