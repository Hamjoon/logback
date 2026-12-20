package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link DefinePropertyAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 */
public class DefinePropertyAction_buildCurrentModel_2_STest {

    /**
     * Exposes the protected {@code buildCurrentModel} method via a public wrapper.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String elementName,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, elementName, attrs);
        }
    }

    /**
     * Helper that reads a (possibly private) field value via reflection.
     */
    private static String getFieldValue(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (String) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read field '" + fieldName + "' from " + target, e);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getValue("name")).thenReturn("myProp");
        Mockito.when(mockAttrs.getValue("value")).thenReturn("myVal");
        // The element name passed to the method is not used for the model content,
        // but we provide a realistic value.
        String elementName = "define";

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        // Act
        Model model = action.invokeBuildCurrentModel(mockContext, elementName, mockAttrs);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertThat("Model should be an instance of DefineModel", model, instanceOf(DefineModel.class));

        DefineModel defineModel = (DefineModel) model;
        assertEquals("Property name should be taken from the 'name' attribute",
                "myProp", defineModel.getName());

        // Use reflection to obtain the 'value' and 'scope' fields because the
        // corresponding getters are not part of the public API in this version.
        String valueField = getFieldValue(defineModel, "value");
        assertEquals("Property value should be taken from the 'value' attribute",
                "myVal", valueField);

        String scopeField = getFieldValue(defineModel, "scope");
        assertNull("Scope should be null when not provided", scopeField);
    }
}
