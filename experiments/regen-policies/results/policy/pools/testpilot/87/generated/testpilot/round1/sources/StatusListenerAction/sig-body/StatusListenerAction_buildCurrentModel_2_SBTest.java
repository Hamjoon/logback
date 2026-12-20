package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class StatusListenerAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method as public
     * so it can be invoked from the test.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, name, attributes);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        Attributes attributes = Mockito.mock(Attributes.class);
        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        // The constant used by StatusListenerAction for the attribute name is "class"
        Mockito.when(attributes.getValue("class")).thenReturn(expectedClassName);

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        // Act
        Model model = action.buildCurrentModel(ctx, "statusListener", attributes);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertTrue("The model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        StatusListenerModel statusListenerModel = (StatusListenerModel) model;
        assertEquals("The class name should be set from the 'class' attribute",
                expectedClassName, statusListenerModel.getClassName());
    }
}
