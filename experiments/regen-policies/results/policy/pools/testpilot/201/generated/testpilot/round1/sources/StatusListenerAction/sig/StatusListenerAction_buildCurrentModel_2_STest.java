package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class StatusListenerAction_buildCurrentModel_2_STest {

    /**
     * Verifies that {@code StatusListenerAction#buildCurrentModel} creates a {@link StatusListenerModel}
     * and correctly copies the {@code class} attribute from the supplied {@link Attributes}
     * into the model.
     */
    @Test
    public void testBuildCurrentModel() {
        // Arrange ------------------------------------------------------------
        // Mock the SaxEventInterpretationContext – the method does not use it for this test.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to return a concrete status‑listener class name.
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        Mockito.when(attrs.getValue("class")).thenReturn(expectedClassName);

        // Create a concrete subclass that exposes the protected method.
        StatusListenerAction action = new StatusListenerAction() {
            Model exposeBuildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes a) {
                return super.buildCurrentModel(ic, name, a);
            }
        };

        // Act ----------------------------------------------------------------
        Model model = ((StatusListenerAction) action).exposeBuildCurrentModel(ctx, "statusListener", attrs);

        // Assert -------------------------------------------------------------
        assertNotNull("The returned model should not be null", model);
        assertTrue("The model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        StatusListenerModel slModel = (StatusListenerModel) model;
        assertEquals("The class name stored in the model must match the attribute value",
                expectedClassName, slModel.getClassName());
    }
}
