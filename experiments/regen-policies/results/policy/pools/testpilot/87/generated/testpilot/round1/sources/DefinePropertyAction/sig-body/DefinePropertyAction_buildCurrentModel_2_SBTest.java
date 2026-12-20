package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefinePropertyAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method public
     * so that it can be invoked from the test.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);

        // The attribute names used by DefinePropertyAction (they are the same as the constants)
        final String CLASS_ATTR = "class";
        final String NAME_ATTR = "name";
        final String SCOPE_ATTR = "scope";

        Mockito.when(mockAttrs.getValue(CLASS_ATTR)).thenReturn("com.example.MyClass");
        Mockito.when(mockAttrs.getValue(NAME_ATTR)).thenReturn("myProperty");
        Mockito.when(mockAttrs.getValue(SCOPE_ATTR)).thenReturn("context");

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        // Act
        Model result = action.callBuildCurrentModel(mockContext, "ignoredElementName", mockAttrs);

        // Assert
        assertNotNull("Resulting model should not be null", result);
        assertTrue("Resulting model should be an instance of DefineModel", result instanceof DefineModel);

        DefineModel defineModel = (DefineModel) result;
        assertThat(defineModel.getClassName(), is("com.example.MyClass"));
        assertThat(defineModel.getName(), is("myProperty"));
        assertThat(defineModel.getScopeStr(), is("context"));
    }
}
