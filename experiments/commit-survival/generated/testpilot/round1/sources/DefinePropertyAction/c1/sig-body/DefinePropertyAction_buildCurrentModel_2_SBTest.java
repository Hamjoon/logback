package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefinePropertyAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method visible for testing.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);

        // Define the expected attribute values
        String expectedClass = "com.example.MyClass";
        String expectedName  = "myProperty";
        String expectedScope = "context";

        // The DefinePropertyAction uses the following constant names for attributes.
        // They are defined in the super‑class; we repeat the literal strings here.
        Mockito.when(mockAttrs.getValue("class")).thenReturn(expectedClass);
        Mockito.when(mockAttrs.getValue("name")).thenReturn(expectedName);
        Mockito.when(mockAttrs.getValue("scope")).thenReturn(expectedScope);

        // Act
        Model result = action.invokeBuildCurrentModel(mockContext, "ignoredElementName", mockAttrs);

        // Assert
        assertNotNull("Resulting model must not be null", result);
        assertThat("Result should be a DefineModel", result, instanceOf(DefineModel.class));

        DefineModel defineModel = (DefineModel) result;
        assertEquals("Class name should be set from attribute", expectedClass, defineModel.getClassName());
        assertEquals("Property name should be set from attribute", expectedName, defineModel.getName());
        assertEquals("Scope should be set from attribute", expectedScope, defineModel.getScopeStr());
    }
}
