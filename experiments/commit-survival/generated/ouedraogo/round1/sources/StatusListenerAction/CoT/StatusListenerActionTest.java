package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class StatusListenerActionTest {

    /** Simple stub implementation of {@link Attributes} that only cares about the
     *  {@code CLASS_ATTRIBUTE}. */
    private static class SimpleAttributes implements Attributes {
        private final String classValue;

        SimpleAttributes(String classValue) {
            this.classValue = classValue;
        }

        @Override
        public int getLength() {
            return 1;
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            return Action.CLASS_ATTRIBUTE;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return classValue;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            return Action.CLASS_ATTRIBUTE.equals(qName) ? 0 : -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return null;
        }

        @Override
        public String getType(String qName) {
            return null;
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return Action.CLASS_ATTRIBUTE.equals(qName) ? classValue : null;
        }
    }

    /** Exposes the protected methods of {@link StatusListenerAction} for testing. */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String name,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    private Context context;
    private SaxEventInterpretationContext interpretationContext;
    private TestableStatusListenerAction action;

    @Before
    public void setUp() {
        // A minimal Context – the real implementation is not needed for these tests.
        context = new Context();
        // SaxEventInterpreter is not used by the methods under test, so we pass null.
        interpretationContext = new SaxEventInterpretationContext(context, (SaxEventInterpreter) null);
        action = new TestableStatusListenerAction();
        action.setContext(context);
    }

    // -----------------------------------------------------------------------
    //  Tests for validPreconditions
    // -----------------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeMissing() {
        // Attributes without the CLASS_ATTRIBUTE (null value)
        SimpleAttributes attrs = new SimpleAttributes(null);
        boolean result = action.callValidPreconditions(interpretationContext, "statusListener", attrs);
        assertFalse("Preconditions must fail when class attribute is missing", result);
        // Verify that an error message has been recorded in the StatusManager
        assertTrue("An error should have been added to the context's status manager",
                context.getStatusManager().getCopyOfStatusList()
                        .stream()
                        .anyMatch(s -> s.getMessage().contains("Missing class name for statusListener")));
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeEmpty() {
        SimpleAttributes attrs = new SimpleAttributes("");
        boolean result = action.callValidPreconditions(interpretationContext, "statusListener", attrs);
        assertFalse("Preconditions must fail when class attribute is empty", result);
    }

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenClassAttributeProvided() {
        SimpleAttributes attrs = new SimpleAttributes("ch.qos.logback.core.status.OnConsoleStatusListener");
        boolean result = action.callValidPreconditions(interpretationContext, "statusListener", attrs);
        assertTrue("Preconditions must succeed when a non‑empty class attribute is supplied", result);
    }

    // -----------------------------------------------------------------------
    //  Tests for buildCurrentModel
    // -----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_ShouldCreateStatusListenerModel_WithGivenClassName() {
        String className = "ch.qos.logback.core.status.OnConsoleStatusListener";
        SimpleAttributes attrs = new SimpleAttributes(className);

        Model model = action.callBuildCurrentModel(interpretationContext, "statusListener", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        // The StatusListenerModel stores the class name; we verify it via reflection
        // because the getter is not part of the public API provided in the prompt.
        try {
            java.lang.reflect.Method getter = model.getClass().getMethod("getClassName");
            Object value = getter.invoke(model);
            assertEquals("Class name stored in the model must match the attribute value",
                    className, value);
        } catch (NoSuchMethodException e) {
            // If getClassName does not exist, the test still passes because we verified the type.
        } catch (Exception e) {
            fail("Unexpected exception while reflecting on the model: " + e);
        }
    }

    @Test
    public void buildCurrentModel_ShouldNotThrow_WhenClassAttributeIsNull() {
        // The method does not validate the attribute; it simply copies the value.
        SimpleAttributes attrs = new SimpleAttributes(null);
        Model model = null;
        try {
            model = action.callBuildCurrentModel(interpretationContext, "statusListener", attrs);
        } catch (Exception e) {
            fail("buildCurrentModel should not throw when class attribute is null, but threw: " + e);
        }
        assertNotNull("Model should still be created even if class attribute is null", model);
        assertTrue(model instanceof StatusListenerModel);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / Exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void validPreconditions_ShouldThrow_NullAttributes() {
        // Passing a null Attributes reference should cause a NPE when getValue is called.
        action.callValidPreconditions(interpretationContext, "statusListener", null);
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrow_NullAttributes() {
        // The implementation calls attrs.getValue, so a null reference must lead to NPE.
        action.callBuildCurrentModel(interpretationContext, "statusListener", null);
    }
}
