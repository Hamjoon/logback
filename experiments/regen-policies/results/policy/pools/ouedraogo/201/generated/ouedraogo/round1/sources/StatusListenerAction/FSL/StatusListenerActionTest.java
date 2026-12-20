package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /**
     * Helper that creates a {@link StatusListenerAction} and a dummy
     * {@link SaxEventInterpretationContext}.  The context is constructed with
     * {@code null} arguments because the {@code validPreconditions} implementation
     * only uses the context to obtain a line number for error messages – a
     * {@code null} context is sufficient for the purpose of these unit tests.
     */
    private static class TestFixture {
        final StatusListenerAction action = new StatusListenerAction();
        final SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() {
        TestFixture f = new TestFixture();

        // Attributes without the CLASS_ATTRIBUTE entry
        AttributesImpl attrs = new AttributesImpl();

        boolean result = f.action.validPreconditions(f.ctx, "statusListener", attrs);
        assertFalse("validPreconditions should return false when class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsEmpty() {
        TestFixture f = new TestFixture();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");

        boolean result = f.action.validPreconditions(f.ctx, "statusListener", attrs);
        assertFalse("validPreconditions should return false when class attribute is empty", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsAllSpaces() {
        TestFixture f = new TestFixture();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   ");

        boolean result = f.action.validPreconditions(f.ctx, "statusListener", attrs);
        assertFalse("validPreconditions should return false when class attribute contains only spaces", result);
    }

    @Test
    public void validPreconditions_returnsTrueWhenClassAttributeIsPresent() {
        TestFixture f = new TestFixture();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = f.action.validPreconditions(f.ctx, "statusListener", attrs);
        assertTrue("validPreconditions should return true when a non‑empty class attribute is supplied", result);
    }

    @Test
    public void buildCurrentModel_returnsStatusListenerModelWithCorrectClassName() throws Exception {
        TestFixture f = new TestFixture();

        final String expectedClassName = "com.example.MyStatusListener";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        Model model = f.action.buildCurrentModel(f.ctx, "statusListener", attrs);

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        // The class name is stored in the superclass ComponentModel (not part of the
        // public API).  We obtain it via reflection.
        Field classNameField = null;
        Class<?> current = model.getClass();
        while (current != null && classNameField == null) {
            try {
                classNameField = current.getDeclaredField("className");
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        assertNotNull("Unable to locate 'className' field via reflection", classNameField);
        classNameField.setAccessible(true);
        Object value = classNameField.get(model);
        assertEquals("The className stored in the model must match the attribute value",
                expectedClassName, value);
    }

    @Test
    public void buildCurrentModel_returnsDistinctInstancesOnEachCall() {
        TestFixture f = new TestFixture();

        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "A");

        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "B");

        Model model1 = f.action.buildCurrentModel(f.ctx, "statusListener", attrs1);
        Model model2 = f.action.buildCurrentModel(f.ctx, "statusListener", attrs2);

        assertNotSame("Each invocation should produce a new model instance", model1, model2);
    }

    @Test
    public void defaultFieldValues_areInitializedCorrectly() {
        StatusListenerAction action = new StatusListenerAction();

        // The fields are package‑private; we can read them directly.
        assertFalse("inError should be false by default", action.inError);
        assertNull("effectivelyAdded should be null by default", action.effectivelyAdded);
        assertNull("statusListener should be null by default", action.statusListener);
    }
}
