package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamActionTest {

    /**
     * A thin wrapper that makes the protected methods of {@link ParamAction}
     * visible to the test suite.
     */
    private static class TestableParamAction extends ParamAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext intercon,
                                          String name,
                                          Attributes attributes) {
            return super.validPreconditions(intercon, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, name, attributes);
        }
    }

    /** Helper to create an {@link Attributes} instance with the given name/value pair. */
    private Attributes createAttributes(String nameValue, String valueValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (nameValue != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        }
        if (valueValue != null) {
            attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", valueValue);
        }
        return attrs;
    }

    /** --------------------------------------------------------------
     *  Tests for {@link ParamAction#buildCurrentModel(...)}
     *  -------------------------------------------------------------- */

    @Test
    public void buildCurrentModelPopulatesNameAndValue() {
        // given
        TestableParamAction action = new TestableParamAction();
        Attributes attrs = createAttributes("myName", "myValue");

        // when
        Model model = action.buildCurrentModel(null, "param", attrs);

        // then
        assertTrue("Returned model must be a ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        assertEquals("myName", paramModel.getName());
        assertEquals("myValue", paramModel.getValue());
    }

    @Test
    public void buildCurrentModelHandlesMissingAttributesGracefully() {
        // given
        TestableParamAction action = new TestableParamAction();
        // both attributes are omitted
        Attributes attrs = createAttributes(null, null);

        // when
        Model model = action.buildCurrentModel(null, "param", attrs);

        // then
        assertTrue(model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;
        // The model should contain null for missing attributes
        assertNull(paramModel.getName());
        assertNull(paramModel.getValue());
    }

    /** --------------------------------------------------------------
     *  Tests for {@link ParamAction#validPreconditions(...)}
     *  -------------------------------------------------------------- */

    @Test
    public void validPreconditionsReturnsTrueWhenBothAttributesPresent() {
        // given
        TestableParamAction action = Mockito.spy(new TestableParamAction());

        // mock the interpretation context – only getLineNumber() is used by Action.atLine()
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(42);

        Attributes attrs = createAttributes("someName", "someValue");

        // when
        boolean result = action.validPreconditions(mockContext, "param", attrs);

        // then
        assertTrue("Preconditions should be satisfied when both attributes are present", result);

        // The method must have emitted exactly two deprecation warnings
        Mockito.verify(action, Mockito.times(2)).addWarn(Mockito.matches(".*<param> element is deprecated.*|.*For details see.*"));
    }

    @Test
    public void validPreconditionsReturnsFalseWhenNameMissing() {
        // given
        TestableParamAction action = Mockito.spy(new TestableParamAction());

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(10);

        // name attribute is missing, value is present
        Attributes attrs = createAttributes(null, "valueOnly");

        // when
        boolean result = action.validPreconditions(mockContext, "param", attrs);

        // then
        assertFalse("Preconditions should fail when the name attribute is missing", result);
        Mockito.verify(action, Mockito.times(2)).addWarn(Mockito.anyString());
    }

    @Test
    public void validPreconditionsReturnsFalseWhenValueMissing() {
        // given
        TestableParamAction action = Mockito.spy(new TestableParamAction());

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(5);

        // name attribute is present, value attribute is missing
        Attributes attrs = createAttributes("nameOnly", null);

        // when
        boolean result = action.validPreconditions(mockContext, "param", attrs);

        // then
        assertFalse("Preconditions should fail when the value attribute is missing", result);
        Mockito.verify(action, Mockito.times(2)).addWarn(Mockito.anyString());
    }

    @Test
    public void validPreconditionsAddsTwoSpecificWarningMessages() {
        // given
        TestableParamAction action = Mockito.spy(new TestableParamAction());

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(1);

        Attributes attrs = createAttributes("n", "v");

        // when
        action.validPreconditions(mockContext, "param", attrs);

        // then – capture the exact warning strings
        Mockito.verify(action, Mockito.times(1)).addWarn(Mockito.eq(
                "<param> element is deprecated in favor of a more direct syntax." + action.atLine(mockContext)));
        Mockito.verify(action, Mockito.times(1)).addWarn(Mockito.eq(
                "For details see " + CoreConstants.CODES_URL + "#param"));
    }
}
