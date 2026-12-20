package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ParamAction}.
 *
 * The tests exercise the two protected methods defined in {@code ParamAction}:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – checks that the method returns {@code true}
 *       only when both {@code name} and {@code value} attributes are present.</li>
 *   <li>{@code buildCurrentModel(...)} – verifies that a {@link ParamModel} is created
 *       and that its {@code name} and {@code value} properties are populated from the
 *       supplied {@link org.xml.sax.Attributes}.</li>
 * </ul>
 *
 * Because the methods under test are {@code protected}, a small concrete subclass
 * {@code TestableParamAction} is defined inside the test class to expose them as
 * {@code public} methods.  The test does **not** use any mocking framework; all
 * objects are real instances from the public API listed in the prompt.
 */
public class ParamActionTest {

    /**
     * A tiny concrete subclass that simply makes the protected methods of
     * {@link ParamAction} public so that they can be called from the test code.
     */
    private static class TestableParamAction extends ParamAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext intercon,
                                           String name,
                                           org.xml.sax.Attributes attributes) {
            return super.validPreconditions(intercon, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, name, attributes);
        }
    }

    /**
     * A very small {@link SaxEventInterpretationContext} implementation that can be
     * instantiated without a real {@link ch.qos.logback.core.Context} or
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  The base class
     * does not touch the supplied arguments in the code paths exercised by
     * {@code ParamAction}, so passing {@code null} is safe for the purpose of
     * these unit tests.
     */
    private static class DummySaxEventInterpretationContext extends SaxEventInterpretationContext {
        public DummySaxEventInterpretationContext() {
            super(null, null);
        }
    }

    /**
     * Helper that creates an {@link AttributesImpl} containing the supplied
     * name and value attributes (or none when the argument is {@code null}).
     */
    private static AttributesImpl createAttributes(String nameValue, String valueValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (nameValue != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        }
        if (valueValue != null) {
            attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", valueValue);
        }
        return attrs;
    }

    @Test
    public void testValidPreconditions_AllAttributesPresent() {
        TestableParamAction action = new TestableParamAction();
        DummySaxEventInterpretationContext ctx = new DummySaxEventInterpretationContext();

        AttributesImpl attrs = createAttributes("myParam", "myValue");

        boolean result = action.validPreconditions(ctx, "param", attrs);
        assertTrue("validPreconditions should return true when both name and value are present", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute() {
        TestableParamAction action = new TestableParamAction();
        DummySaxEventInterpretationContext ctx = new DummySaxEventInterpretationContext();

        // only value attribute
        AttributesImpl attrs = createAttributes(null, "myValue");

        boolean result = action.validPreconditions(ctx, "param", attrs);
        assertFalse("validPreconditions should return false when the name attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingValueAttribute() {
        TestableParamAction action = new TestableParamAction();
        DummySaxEventInterpretationContext ctx = new DummySaxEventInterpretationContext();

        // only name attribute
        AttributesImpl attrs = createAttributes("myParam", null);

        boolean result = action.validPreconditions(ctx, "param", attrs);
        assertFalse("validPreconditions should return false when the value attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModel_PopulatesNameAndValue() {
        TestableParamAction action = new TestableParamAction();
        DummySaxEventInterpretationContext ctx = new DummySaxEventInterpretationContext();

        String expectedName = "sampleName";
        String expectedValue = "sampleValue";
        AttributesImpl attrs = createAttributes(expectedName, expectedValue);

        Model model = action.buildCurrentModel(ctx, "param", attrs);
        assertNotNull("buildCurrentModel must return a non‑null Model", model);
        assertTrue("Returned model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;

        // The ParamModel API (via its superclass NamedModel) provides getName().
        // Use reflection in case the method is not directly visible in the compiled
        // test environment.
        try {
            java.lang.reflect.Method getNameMethod = paramModel.getClass().getMethod("getName");
            String actualName = (String) getNameMethod.invoke(paramModel);
            assertEquals("ParamModel name should match the attribute value", expectedName, actualName);
        } catch (Exception e) {
            fail("Unable to invoke getName() on ParamModel: " + e);
        }

        assertEquals("ParamModel value should match the attribute value", expectedValue, paramModel.getValue());
    }

    @Test
    public void testBuildCurrentModel_NullAttributesResultInNullFields() {
        TestableParamAction action = new TestableParamAction();
        DummySaxEventInterpretationContext ctx = new DummySaxEventInterpretationContext();

        // No attributes at all
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ctx, "param", attrs);
        assertNotNull("buildCurrentModel must return a non‑null Model even when attributes are empty", model);
        assertTrue("Returned model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;

        // Expect both name and value to be null
        try {
            java.lang.reflect.Method getNameMethod = paramModel.getClass().getMethod("getName");
            Object name = getNameMethod.invoke(paramModel);
            assertNull("ParamModel name should be null when the attribute is missing", name);
        } catch (Exception e) {
            fail("Unable to invoke getName() on ParamModel: " + e);
        }

        assertNull("ParamModel value should be null when the attribute is missing", paramModel.getValue());
    }
}
