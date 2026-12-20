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
        // Arrange: mock the Attributes to return a class name for the "class" attribute.
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        Mockito.when(attrs.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn(expectedClassName);

        // The interpretation context is not used by the method, but we provide a mock for completeness.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        TestableStatusListenerAction action = new TestableStatusListenerAction();

        // Act: invoke the protected method via the testable subclass.
        Model model = action.invokeBuildCurrentModel(ctx, "statusListener", attrs);

        // Assert: the returned model must be a StatusListenerModel with the expected class name.
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        StatusListenerModel slModel = (StatusListenerModel) model;
        assertEquals("Class name should be set from the attribute",
                expectedClassName, slModel.getClassName());
    }
}
