package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ShutdownHookAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the SAX Attributes to return a specific class name
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getValue("class")).thenReturn("com.example.MyShutdownHook");

        // The interpretation context is not used by the current implementation,
        // but we provide a mock to satisfy the method signature.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Action under test
        ShutdownHookAction action = new ShutdownHookAction();

        // Act: invoke the protected method (package‑private access is allowed here)
        Model model = action.buildCurrentModel(ctx, "shutdownHook", attributes);

        // Assert: the returned model must be a ShutdownHookModel with the expected class name
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of ShutdownHookModel", model, instanceOf(ShutdownHookModel.class));

        ShutdownHookModel shModel = (ShutdownHookModel) model;
        assertEquals("Class name should be taken from the 'class' attribute",
                "com.example.MyShutdownHook", shModel.getClassName());
    }
}
