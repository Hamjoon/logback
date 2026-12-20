package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /**
     * Helper subclass that makes the protected {@code validPreconditions} and
     * {@code buildCurrentModel} methods publicly accessible for the tests.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name,
                                          org.xml.sax.Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The concrete
     * {@code Context} and {@code SaxEventInterpreter} are not needed for the
     * behaviour under test, therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsFalse_whenClassAttributeMissing() {
        // given
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no CLASS_ATTRIBUTE added

        // when
        boolean result = action.validPreconditions(ic, "statusListener", attrs);

        // then
        assertFalse("validPreconditions should be false when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalse_whenClassAttributeEmpty() {
        // given
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // add the CLASS_ATTRIBUTE with an empty value
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");

        // when
        boolean result = action.validPreconditions(ic, "statusListener", attrs);

        // then
        assertFalse("validPreconditions should be false when the class attribute is empty", result);
    }

    @Test
    public void validPreconditions_returnsTrue_whenClassAttributePresent() {
        // given
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.example.MyStatusListener");

        // when
        boolean result = action.validPreconditions(ic, "statusListener", attrs);

        // then
        assertTrue("validPreconditions should be true when a non‑empty class attribute is supplied", result);
    }

    @Test
    public void buildCurrentModel_createsStatusListenerModelWithCorrectClassName() {
        // given
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        final String expectedClassName = "ch.example.MyStatusListener";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        // when
        Model model = action.buildCurrentModel(ic, "statusListener", attrs);

        // then
        assertNotNull("The returned model must not be null", model);
        assertTrue("The model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        // Verify that the class name was stored correctly.
        // StatusListenerModel inherits from ComponentModel which (in Logback) provides
        // a getClassName()/setClassName() pair.  We use reflection to avoid a direct
        // compile‑time dependency on that method.
        try {
            java.lang.reflect.Method getter = model.getClass().getMethod("getClassName");
            Object value = getter.invoke(model);
            assertEquals("The class name stored in the model must match the attribute value",
                    expectedClassName, value);
        } catch (Exception e) {
            fail("Unable to read class name from the created StatusListenerModel via reflection: " + e);
        }
    }
}
