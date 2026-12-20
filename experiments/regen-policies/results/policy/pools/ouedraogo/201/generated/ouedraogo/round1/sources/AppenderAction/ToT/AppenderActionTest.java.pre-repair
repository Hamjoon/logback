package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderAction}.
 *
 * <p>Only the public API and the classes listed in the specification are used.
 * No mocking frameworks or external libraries are employed – real objects are
 * instantiated directly.  The protected methods of {@code AppenderAction} are
 * exercised via a small concrete subclass that simply exposes them as public
 * methods.</p>
 */
public class AppenderActionTest {

    /**
     * A tiny concrete subclass that makes the protected methods of
     * {@link AppenderAction} accessible to the test code.
     */
    private static class TestableAppenderAction extends AppenderAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               AttributesImpl attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ic,
                                           String name,
                                           AttributesImpl attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    /**
     * Helper that reads a (possibly private) field value via reflection.
     */
    private static Object getFieldValue(Object target, String fieldName) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass(); // climb the hierarchy
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
    }

    /**
     * -----------------------------------------------------------------
     *  Tests for {@link AppenderAction#validPreconditions(...)}.
     * -----------------------------------------------------------------
     */

    @Test
    public void validPreconditions_returnsTrueWhenBothAttributesPresent() {
        TestableAppenderAction action = new TestableAppenderAction();

        // Build Attributes with both required attributes
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Context is not used by the validator, null is acceptable
        SaxEventInterpretationContext ic = new SaxEventInterpretContextStub();

        boolean result = action.callValidPreconditions(ic, "appender", attrs);
        assertTrue("Preconditions should be satisfied when class and name are supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() {
        TestableAppenderAction action = new TestableAppenderAction();

        AttributesImpl attrs = new AttributesImpl();
        // name attribute only
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        SaxEventInterpretationContext ic = new SaxEventInterpretContextStub();

        boolean result = action.callValidPreconditions(ic, "appender", attrs);
        assertFalse("Preconditions should fail when class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameAttributeMissing() {
        TestableAppenderAction action = new TestableAppenderAction();

        AttributesImpl attrs = new AttributesImpl();
        // class attribute only
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");

        SaxEventInterpretationContext ic = new SaxEventInterpretContextStub();

        boolean result = action.callValidPreconditions(ic, "appender", attrs);
        assertFalse("Preconditions should fail when name attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenBothAttributesEmpty() {
        TestableAppenderAction action = new TestableAppenderAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");

        SaxEventInterpretationContext ic = new SaxEventInterpretContextStub();

        boolean result = action.callValidPreconditions(ic, "appender", attrs);
        assertFalse("Preconditions should fail when both attributes are empty strings", result);
    }

    /**
     * -----------------------------------------------------------------
     *  Tests for {@link AppenderAction#buildCurrentModel(...)}.
     * -----------------------------------------------------------------
     */

    @Test
    public void buildCurrentModel_createsAppenderModelWithCorrectValues() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        SaxEventInterpretationContext ic = new SaxEventInterpretContextStub();

        Model model = action.callBuildCurrentModel(ic, "appender", attrs);

        // Verify the concrete type
        assertTrue("Returned model should be an instance of AppenderModel",
                model instanceof AppenderModel);

        // Verify the fields set by the action (using reflection)
        Object className = getFieldValue(model, "className");
        Object name = getFieldValue(model, "name");

        assertEquals("className field must match the CLASS attribute",
                "ch.example.MyAppender", className);
        assertEquals("name field must match the NAME attribute",
                "myAppender", name);
    }

    @Test
    public void buildCurrentModel_handlesMissingAttributesGracefully() throws Exception {
        TestableAppenderAction action = new TestableAppenderAction();

        // No attributes at all
        AttributesImpl attrs = new AttributesImpl();

        SaxEventInterpretationContext ic = new SaxEventInterpretContextStub();

        Model model = action.callBuildCurrentModel(ic, "appender", attrs);

        assertTrue("Even with missing attributes a model instance should be created",
                model instanceof AppenderModel);

        // Missing values should result in null fields (the validator would have blocked this,
        // but the builder itself does not enforce non‑null values)
        Object className = getFieldValue(model, "className");
        Object name = getFieldValue(model, "name");

        assertNull("className should be null when CLASS attribute is absent", className);
        assertNull("name should be null when NAME attribute is absent", name);
    }

    /**
     * -----------------------------------------------------------------
     *  Minimal stub implementation of {@link SaxEventInterpretationContext}
     *  sufficient for the tests above.  The constructor requires a {@code Context}
     *  and a {@code SaxEventInterpreter}; both can be {@code null} because the
     *  methods exercised in this test class never dereference them.
     * -----------------------------------------------------------------
     */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        public SaxEventInterpretContextStub() {
            super(null, null);
        }
    }
}
