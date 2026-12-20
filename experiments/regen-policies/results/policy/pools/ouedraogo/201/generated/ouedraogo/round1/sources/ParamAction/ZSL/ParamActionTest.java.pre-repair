package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ParamActionTest {

    /**
     * A concrete subclass that exposes the protected methods of {@link ParamAction}
     * and captures warning messages emitted via {@code addWarn}.
     */
    private static class TestableParamAction extends ParamAction {
        private final List<String> warnings = new ArrayList<>();

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return validPreconditions(ctx, name, attrs);
        }

        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}.
     * The {@code SaxEventInterpreter} argument is not needed for the tests,
     * therefore we pass {@code null}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new ContextBase(), null);
    }

    /**
     * Helper method to create {@link Attributes} containing the given name/value pairs.
     */
    private Attributes createAttributes(String nameValue, String nameAttr,
                                        String valueValue, String valueAttr) {
        AttributesImpl attrs = new AttributesImpl();
        if (nameAttr != null) {
            attrs.addAttribute("", "", nameAttr, "CDATA", nameValue);
        }
        if (valueAttr != null) {
            attrs.addAttribute("", "", valueAttr, "CDATA", valueValue);
        }
        return attrs;
    }

    @Test
    public void testValidPreconditions_AllAttributesPresent_ReturnsTrueAndAddsWarnings() {
        TestableParamAction action = new TestableParamAction();
        action.setContext(new ContextBase());

        Attributes attrs = createAttributes("myParam", Action.NAME_ATTRIBUTE,
                                            "myValue", Action.VALUE_ATTRIBUTE);
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.invokeValidPreconditions(ctx, "param", attrs);

        assertTrue("Preconditions should be valid when both name and value are present", result);
        List<String> warnings = action.getWarnings();
        assertThat("Two deprecation warnings should be added", warnings, hasSize(2));
        assertThat(warnings.get(0), containsString("<param> element is deprecated"));
        assertThat(warnings.get(1), containsString(CoreConstants.CODES_URL + "#param"));
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute_ReturnsFalseAndAddsWarnings() {
        TestableParamAction action = new TestableParamAction();
        action.setContext(new ContextBase());

        // Only value attribute is supplied
        Attributes attrs = createAttributes(null, null,
                                            "myValue", Action.VALUE_ATTRIBUTE);
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.invokeValidPreconditions(ctx, "param", attrs);

        assertFalse("Preconditions should be invalid when name attribute is missing", result);
        List<String> warnings = action.getWarnings();
        assertThat("Two deprecation warnings should still be added", warnings, hasSize(2));
    }

    @Test
    public void testValidPreconditions_MissingValueAttribute_ReturnsFalseAndAddsWarnings() {
        TestableParamAction action = new TestableParamAction();
        action.setContext(new ContextBase());

        // Only name attribute is supplied
        Attributes attrs = createAttributes("myParam", Action.NAME_ATTRIBUTE,
                                            null, null);
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.invokeValidPreconditions(ctx, "param", attrs);

        assertFalse("Preconditions should be invalid when value attribute is missing", result);
        List<String> warnings = action.getWarnings();
        assertThat("Two deprecation warnings should still be added", warnings, hasSize(2));
    }

    @Test
    public void testBuildCurrentModel_CreatesParamModelWithCorrectProperties() {
        TestableParamAction action = new TestableParamAction();
        action.setContext(new ContextBase());

        Attributes attrs = createAttributes("testName", Action.NAME_ATTRIBUTE,
                                            "testValue", Action.VALUE_ATTRIBUTE);
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.invokeBuildCurrentModel(ctx, "param", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;

        // NamedModel (superclass) provides getName()/setName – we rely on it being present.
        // Using reflection as a safety net in case the method is not public.
        try {
            java.lang.reflect.Method getNameMethod = paramModel.getClass().getMethod("getName");
            String name = (String) getNameMethod.invoke(paramModel);
            assertEquals("ParamModel name should match the attribute", "testName", name);
        } catch (Exception e) {
            fail("Unable to retrieve name from ParamModel via reflection: " + e);
        }

        assertEquals("ParamModel value should match the attribute", "testValue", paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModel_MissingAttributes_ResultsInNullProperties() {
        TestableParamAction action = new TestableParamAction();
        action.setContext(new ContextBase());

        // No attributes supplied
        Attributes attrs = createAttributes(null, null, null, null);
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.invokeBuildCurrentModel(ctx, "param", attrs);

        assertNotNull("Model should still be created even if attributes are missing", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;

        // Expect name and value to be null
        try {
            java.lang.reflect.Method getNameMethod = paramModel.getClass().getMethod("getName");
            String name = (String) getNameMethod.invoke(paramModel);
            assertNull("ParamModel name should be null when attribute is missing", name);
        } catch (Exception e) {
            fail("Unable to retrieve name from ParamModel via reflection: " + e);
        }

        assertNull("ParamModel value should be null when attribute is missing", paramModel.getValue());
    }
}
