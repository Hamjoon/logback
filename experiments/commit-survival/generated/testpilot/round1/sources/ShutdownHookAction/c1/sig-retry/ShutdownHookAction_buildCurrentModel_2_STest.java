package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

/**
 * Tests for {@link ShutdownHookAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 */
public class ShutdownHookAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action and the required context
        ShutdownHookAction action = new ShutdownHookAction();

        // Mock the dependencies required by SaxEventInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Use a simple name and a mocked Attributes instance (attributes are not used by the method
        // but we provide a non‑null value to ensure the method tolerates it).
        String expectedName = "myShutdownHook";
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: invoke the protected method (accessible because the test resides in the same package)
        Model model = action.buildCurrentModel(interpretationContext, expectedName, mockAttributes);

        // Assert: the returned model must be a ShutdownHookModel with the correct name
        assertNotNull("The model should not be null", model);
        assertTrue("The model should be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals("The model name should match the supplied name",
                expectedName, shutdownHookModel.getName());
    }
}
