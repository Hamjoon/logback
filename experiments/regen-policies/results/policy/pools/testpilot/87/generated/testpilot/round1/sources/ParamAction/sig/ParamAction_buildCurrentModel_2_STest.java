package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamAction_buildCurrentModel_2_STest {

    /**
     * Helper subclass that makes the protected {@code buildCurrentModel} method
     * publicly accessible for testing.
     */
    private static class TestableParamAction extends ParamAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the Attributes object to return expected values
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(CoreConstants.NAME_ATTR)).thenReturn("myParam");
        Mockito.when(attrs.getValue(CoreConstants.VALUE_ATTR)).thenReturn("myValue");
        Mockito.when(attrs.getValue(CoreConstants.SCOPE_ATTR)).thenReturn("context");

        // The interpretation context is not used by the current implementation,
        // but we provide a mock to satisfy the method signature.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        TestableParamAction action = new TestableParamAction();

        // Act – invoke the protected method via the testable subclass
        Model model = action.invokeBuildCurrentModel(ctx, "ignoredName", attrs);

        // Assert – the returned model must be a ParamModel with the correct fields
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        assertThat(paramModel.getName(), is("myParam"));
        assertThat(paramModel.getValue(), is("myValue"));
        assertThat(paramModel.getScope(), is("context"));
    }
}
