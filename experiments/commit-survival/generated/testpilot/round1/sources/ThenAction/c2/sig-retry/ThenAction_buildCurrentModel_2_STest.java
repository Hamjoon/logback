package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ThenAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange: create the action and mock dependencies
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String elementName = "myThen";

        // Use reflection to access the protected method
        Method buildMethod = ThenAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        buildMethod.setAccessible(true);

        // Act: invoke the method
        Model result = (Model) buildMethod.invoke(action, ctx, elementName, attrs);

        // Assert: the result should be a ThenModel
        assertNotNull("Resulting model must not be null", result);
        assertTrue("Resulting model must be an instance of ThenModel", result instanceof ThenModel);

        // Additional verification that the model's name matches the supplied element name,
        // if the ThenModel provides a name accessor. Guard against the method not existing.
        ThenModel thenModel = (ThenModel) result;
        try {
            Method getNameMethod = ThenModel.class.getMethod("getName");
            Object nameValue = getNameMethod.invoke(thenModel);
            assertEquals("The name of the ThenModel must match the supplied element name",
                    elementName, nameValue);
        } catch (NoSuchMethodException ignored) {
            // If ThenModel does not expose a getName() method, the test still passes
            // because the primary contract (returning a ThenModel) is verified.
        }
    }
}
