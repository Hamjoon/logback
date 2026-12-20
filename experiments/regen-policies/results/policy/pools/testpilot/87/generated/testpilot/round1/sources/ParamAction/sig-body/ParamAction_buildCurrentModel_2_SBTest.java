package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method accessible for testing.
     */
    private static class TestableParamAction extends ParamAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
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
        Mockito.when(mockAttrs.getValue(ParamAction.NAME_ATTRIBUTE)).thenReturn("myParam");
        Mockito.when(mockAttrs.getValue(ParamAction.VALUE_ATTRIBUTE)).thenReturn("myValue");

        TestableParamAction action = new TestableParamAction();

        // Act
        Model result = action.invokeBuildCurrentModel(mockContext, "ignoredElementName", mockAttrs);

        // Assert
        assertNotNull("Resulting model should not be null", result);
        assertTrue("Resulting model should be a ParamModel", result instanceof ParamModel);

        ParamModel paramModel = (ParamModel) result;
        assertThat(paramModel.getName(), is("myParam"));
        assertThat(paramModel.getValue(), is("myValue"));
    }
}
