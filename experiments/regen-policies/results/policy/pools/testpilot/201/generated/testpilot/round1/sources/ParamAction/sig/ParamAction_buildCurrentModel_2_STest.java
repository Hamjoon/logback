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
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange ------------------------------------------------------------
        // Mock the Attributes object to return expected values for "name" and "value"
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(CoreConstants.NAME_ATTR)).thenReturn("myParam");
        Mockito.when(attrs.getValue(CoreConstants.VALUE_ATTR)).thenReturn("myValue");
        // Any other attribute request should return null (default Mockito behaviour)

        // Mock the interpretation context – it is not used by the method under test
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        TestableParamAction action = new TestableParamAction();

        // Act ----------------------------------------------------------------
        Model model = action.buildCurrentModel(ic, "ignoredElementName", attrs);

        // Assert -------------------------------------------------------------
        assertNotNull("The returned model must not be null", model);
        assertThat("Model should be an instance of ParamModel", model, instanceOf(ParamModel.class));

        ParamModel paramModel = (ParamModel) model;
        assertEquals("Param name should be taken from the 'name' attribute", "myParam", paramModel.getName());
        assertEquals("Param value should be taken from the 'value' attribute", "myValue", paramModel.getValue());
    }
}
