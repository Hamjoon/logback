package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method for testing.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyStatusListener";

        // The attribute name used by StatusListenerAction is defined as CLASS_ATTRIBUTE = "class"
        Mockito.when(attrs.getValue("class")).thenReturn(expectedClassName);

        // Act
        Model model = action.invokeBuildCurrentModel(ctx, "statusListener", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);
        StatusListenerModel slModel = (StatusListenerModel) model;
        assertEquals("Class name should be set from the attribute",
                expectedClassName, slModel.getClassName());
    }
}
