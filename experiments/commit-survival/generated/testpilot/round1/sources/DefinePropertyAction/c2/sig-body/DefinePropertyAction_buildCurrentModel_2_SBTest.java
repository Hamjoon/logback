package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link DefinePropertyAction}.
 */
public class DefinePropertyAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected method public for testing.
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
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);

        // Define the attribute values expected by DefinePropertyAction
        String expectedClass = "com.example.MyClass";
        String expectedName  = "myProperty";
        String expectedScope = "context";

        Mockito.when(mockAttrs.getValue(DefinePropertyAction.CLASS_ATTRIBUTE)).thenReturn(expectedClass);
        Mockito.when(mockAttrs.getValue(DefinePropertyAction.NAME_ATTRIBUTE)).thenReturn(expectedName);
        Mockito.when(mockAttrs.getValue(DefinePropertyAction.SCOPE_ATTRIBUTE)).thenReturn(expectedScope);

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        // Act
        Model model = action.callBuildCurrentModel(mockCtx, "ignoredElementName", mockAttrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertThat(defineModel.getClassName(), is(expectedClass));
        assertThat(defineModel.getName(), is(expectedName));
        assertThat(defineModel.getScopeStr(), is(expectedScope));
    }
}
