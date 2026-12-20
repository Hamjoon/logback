package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ShutdownHookAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange: create the required arguments
        SaxEventInterpretationContext interpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attributes = Mockito.mock(Attributes.class);
        String expectedName = "myHook";

        // Act: invoke the protected method (accessible because the test is in the same package)
        ShutdownHookAction action = new ShutdownHookAction();
        Model model = action.buildCurrentModel(interpretationContext, expectedName, attributes);

        // Assert: verify that a ShutdownHookModel is returned
        assertNotNull("The returned model should not be null", model);
        assertTrue("The returned model should be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // The ShutdownHookModel class in this version does not expose a public getter for the name.
        // Use reflection to read the private 'name' field.
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        Field nameField = ShutdownHookModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(shutdownHookModel);

        assertEquals("The model's name should match the supplied name",
                expectedName, actualName);
    }
}
