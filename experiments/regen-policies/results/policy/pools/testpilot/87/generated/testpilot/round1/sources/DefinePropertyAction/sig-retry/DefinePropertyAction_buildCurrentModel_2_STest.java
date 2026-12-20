package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefinePropertyAction_buildCurrentModel_2_STest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method visible for testing.
     */
    private static class TestDefinePropertyAction extends DefinePropertyAction {
        public Model exposeBuild(SaxEventInterpretationContext ic, String elementName, Attributes a) {
            return super.buildCurrentModel(ic, elementName, a);
        }
    }

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange – mock the Attributes to return a name/value pair
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myProp");
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");

        // The interpretation context is not used by the method under test,
        // but we provide a mock to satisfy the signature.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Use the test subclass that exposes the protected method
        TestDefinePropertyAction action = new TestDefinePropertyAction();

        // Act – invoke the protected method via the public wrapper
        Model model = action.exposeBuild(ctx, "define", attrs);

        // Assert – the returned model must be a DefineModel with the expected properties
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;
        assertEquals("Property name should match the attribute value", "myProp", defineModel.getName());

        // The DefineModel class in some Logback versions does not expose a public getValue()
        // method. Retrieve the value reflectively to keep the test compatible with all versions.
        String value;
        try {
            // Try the conventional getter first
            Method getter = defineModel.getClass().getMethod("getValue");
            value = (String) getter.invoke(defineModel);
        } catch (NoSuchMethodException nsme) {
            // Fall back to direct field access
            Field field = defineModel.getClass().getDeclaredField("value");
            field.setAccessible(true);
            value = (String) field.get(defineModel);
        }

        assertEquals("Property value should match the attribute value", "myValue", value);
    }
}
