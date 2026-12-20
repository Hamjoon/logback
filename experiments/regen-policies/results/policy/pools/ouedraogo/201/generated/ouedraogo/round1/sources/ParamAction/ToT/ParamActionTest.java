package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link ParamAction}.
 *
 * <p>We test the two protected methods that contain the actual logic:
 *
 * <ul>
 *   <li>{@code validPreconditions(..)} – verifies that the required
 *       {@code name} and {@code value} attributes are present and that the
 *       expected deprecation warnings are issued.</li>
 *   <li>{@code buildCurrentModel(..)} – verifies that a {@link ParamModel}
 *       is created and populated with the attribute values.</li>
 * </ul>
 *
 * <p>Because {@code ParamAction} inherits {@code addWarn(..)} from
 * {@link ch.qos.logback.core.spi.ContextAwareBase}, we subclass the action
 * inside the test suite to capture the warning messages instead of relying on
 * the internal {@code StatusManager} implementation.  All other objects
 * ( {@link SaxEventInterpretationContext}, {@link AttributesImpl} …) are
 * instantiated directly – no mocking or subclassing of library abstract classes
 * is performed, in accordance with the task constraints.
 */
public class ParamActionTest {

    /** Helper subclass that records every call to {@code addWarn}. */
    private static class RecordingParamAction extends ParamAction {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " : " + ex);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    private RecordingParamAction action;
    private SaxEventInterpretationContext interpretationContext;

    @Before
    public void setUp() {
        // Context and SaxEventInterpreter are not needed for the logic we test,
        // therefore we pass {@code null} for both.  The constructor of
        // SaxEventInterpretationContext accepts null values.
        interpretationContext = new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
        action = new RecordingParamAction();
    }

    /**
     * Helper to create an {@link AttributesImpl} with the given name/value pairs.
     */
    private AttributesImpl attrs(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for validPreconditions(..)                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_WithNameAndValue_ReturnsTrueAndAddsWarnings() {
        // both required attributes are present
        AttributesImpl attributes = attrs(Action.NAME_ATTRIBUTE, "myParam",
                                          Action.VALUE_ATTRIBUTE, "myValue");

        boolean result = action.validPreconditions(interpretationContext, "param", attributes);

        assertTrue("Preconditions should be satisfied when name and value are present", result);
        List<String> warnings = action.getWarnings();
        assertEquals("Exactly two deprecation warnings must be added", 2, warnings.size());

        assertTrue("First warning must contain deprecation notice",
                warnings.get(0).contains("<param> element is deprecated"));
        assertTrue("Second warning must contain the URL from CoreConstants",
                warnings.get(1).contains(CoreConstants.CODES_URL + "#param"));
    }

    @Test
    public void validPreconditions_MissingName_ReturnsFalseAndAddsWarnings() {
        // only value attribute present
        AttributesImpl attributes = attrs(Action.VALUE_ATTRIBUTE, "onlyValue");

        boolean result = action.validPreconditions(interpretationContext, "param", attributes);

        assertFalse("Preconditions must fail when the name attribute is missing", result);
        // warnings are emitted irrespective of the validation outcome
        assertEquals("Two warnings should still be emitted even on failure", 2, action.getWarnings().size());
    }

    @Test
    public void validPreconditions_MissingValue_ReturnsFalseAndAddsWarnings() {
        // only name attribute present
        AttributesImpl attributes = attrs(Action.NAME_ATTRIBUTE, "onlyName");

        boolean result = action.validPreconditions(interpretationContext, "param", attributes);

        assertFalse("Preconditions must fail when the value attribute is missing", result);
        assertEquals("Two warnings should still be emitted even on failure", 2, action.getWarnings().size());
    }

    @Test
    public void validPreconditions_EmptyAttributes_ReturnsFalseAndAddsWarnings() {
        // no attributes at all
        AttributesImpl attributes = new AttributesImpl();

        boolean result = action.validPreconditions(interpretationContext, "param", attributes);

        assertFalse("Preconditions must fail when both attributes are absent", result);
        assertEquals("Two warnings should still be emitted even on failure", 2, action.getWarnings().size());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for buildCurrentModel(..)                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_CreatesParamModelWithCorrectValues() {
        AttributesImpl attributes = attrs(Action.NAME_ATTRIBUTE, "host",
                                          Action.VALUE_ATTRIBUTE, "localhost");

        Model model = action.buildCurrentModel(interpretationContext, "param", attributes);

        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;

        // NamedModel (super‑class of ParamModel) defines getName()/setName.
        // The method is not listed in the supplied API, but it exists in the
        // real library; we use reflection to avoid compile‑time dependency.
        try {
            java.lang.reflect.Method getName = paramModel.getClass().getMethod("getName");
            java.lang.reflect.Method getValue = paramModel.getClass().getMethod("getValue");

            String name = (String) getName.invoke(paramModel);
            String value = (String) getValue.invoke(paramModel);

            assertEquals("ParamModel name must match the attribute", "host", name);
            assertEquals("ParamModel value must match the attribute", "localhost", value);
        } catch (Exception e) {
            fail("Reflection on ParamModel failed: " + e);
        }
    }

    @Test
    public void buildCurrentModel_HandlesMissingAttributesGracefully() {
        // No attributes – both name and value will be null
        AttributesImpl attributes = new AttributesImpl();

        Model model = action.buildCurrentModel(interpretationContext, "param", attributes);

        assertNotNull("Model must still be created even with missing attributes", model);
        assertTrue("Model should be a ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;

        try {
            java.lang.reflect.Method getName = paramModel.getClass().getMethod("getName");
            java.lang.reflect.Method getValue = paramModel.getClass().getMethod("getValue");

            assertNull("Name should be null when attribute is absent", getName.invoke(paramModel));
            assertNull("Value should be null when attribute is absent", getValue.invoke(paramModel));
        } catch (Exception e) {
            fail("Reflection on ParamModel failed: " + e);
        }
    }

    @Test
    public void buildCurrentModel_IgnoresAdditionalAttributes() {
        // Add an extra attribute that ParamAction does not care about
        AttributesImpl attributes = attrs(Action.NAME_ATTRIBUTE, "foo",
                                          Action.VALUE_ATTRIBUTE, "bar",
                                          "unused", "ignored");

        Model model = action.buildCurrentModel(interpretationContext, "param", attributes);

        assertTrue("Result must be a ParamModel", model instanceof ParamModel);
        ParamModel paramModel = (ParamModel) model;

        try {
            java.lang.reflect.Method getName = paramModel.getClass().getMethod("getName");
            java.lang.reflect.Method getValue = paramModel.getClass().getMethod("getValue");

            assertEquals("foo", getName.invoke(paramModel));
            assertEquals("bar", getValue.invoke(paramModel));
        } catch (Exception e) {
            fail("Reflection on ParamModel failed: " + e);
        }
    }
}
