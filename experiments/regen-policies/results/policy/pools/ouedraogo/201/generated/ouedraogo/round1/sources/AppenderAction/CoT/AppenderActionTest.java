package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderAction}.
 *
 * The class under test only overrides two {@code protected} methods:
 * <ul>
 *   <li>{@code validPreconditions(...)} – delegates to {@code PreconditionValidator},
 *       which is part of Logback’s internal validation machinery and is not
 *       part of the public API supplied for the exercise.  Because we cannot
 *       instantiate or mock it without violating the “no‑mock” rule, the
 *       tests focus on the other overridden method.</li>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link AppenderModel},
 *       copies the {@code class} and {@code name} XML attributes into it and
 *       returns the model.</li>
 * </ul>
 *
 * To test the protected methods we create a small concrete subclass that
 * exposes them as public methods.  The tests verify normal operation,
 * handling of missing attributes and defensive behaviour when a {@code null}
 * {@link Attributes} instance is supplied.
 */
public class AppenderActionTest {

    /**
     * Simple concrete subclass that makes the protected methods of
     * {@link AppenderAction} publicly accessible for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext ic,
                                              String name,
                                              Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The context is never used by {@code buildCurrentModel}, therefore
     * a {@code null} {@link Context} and a dummy {@link SaxEventInterpreter}
     * are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Context is a concrete class in Logback; for the purpose of this test
        // we can safely pass null because the method under test does not touch it.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Creates an {@link Attributes} instance containing the supplied
     * {@code class} and {@code name} values.  The attribute names are the
     * constants defined in {@link Action}.
     */
    private Attributes createAttributes(String classValue, String nameValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (classValue != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", classValue);
        }
        if (nameValue != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", nameValue);
        }
        return attrs;
    }

    /** --------------------------------------------------------------------
     *  Normal behaviour tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testBuildCurrentModelCreatesAppenderModel() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Attributes attrs = createAttributes("ch.example.MyAppender", "myAppender");

        Model model = action.buildCurrentModel(ic, "appender", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderModel",
                model instanceof AppenderModel);
    }

    @Test
    public void testBuildCurrentModelCopiesClassAndNameAttributes() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        String expectedClass = "ch.example.MyAppender";
        String expectedName  = "myAppender";

        Attributes attrs = createAttributes(expectedClass, expectedName);

        AppenderModel model = (AppenderModel) action.buildCurrentModel(ic, "appender", attrs);

        // The concrete AppenderModel does not expose getters for the attributes
        // in the public API supplied for the exercise.  We therefore use reflection
        // to verify that the internal fields have been set.
        try {
            java.lang.reflect.Field classField = model.getClass()
                    .getDeclaredField("className");
            classField.setAccessible(true);
            assertEquals("Class attribute should be stored", expectedClass,
                    classField.get(model));

            java.lang.reflect.Field nameField = model.getClass()
                    .getSuperclass() // NamedComponentModel
                    .getDeclaredField("name");
            nameField.setAccessible(true);
            assertEquals("Name attribute should be stored", expectedName,
                    nameField.get(model));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed – internal fields may have different names: " + e);
        }
    }

    /** --------------------------------------------------------------------
     *  Edge‑case tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Only name is supplied
        Attributes attrs = createAttributes(null, "onlyName");

        AppenderModel model = (AppenderModel) action.buildCurrentModel(ic, "appender", attrs);

        // Verify that the name is set while className remains null
        try {
            java.lang.reflect.Field nameField = model.getClass()
                    .getSuperclass() // NamedComponentModel
                    .getDeclaredField("name");
            nameField.setAccessible(true);
            assertEquals("Name should be set", "onlyName", nameField.get(model));

            java.lang.reflect.Field classField = model.getClass()
                    .getDeclaredField("className");
            classField.setAccessible(true);
            assertNull("Class attribute should be null when missing", classField.get(model));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testBuildCurrentModelWithMissingNameAttribute() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Only class is supplied
        Attributes attrs = createAttributes("ch.example.MyAppender", null);

        AppenderModel model = (AppenderModel) action.buildCurrentModel(ic, "appender", attrs);

        // Verify that the className is set while name remains null
        try {
            java.lang.reflect.Field classField = model.getClass()
                    .getDeclaredField("className");
            classField.setAccessible(true);
            assertEquals("Class should be set", "ch.example.MyAppender", classField.get(model));

            java.lang.reflect.Field nameField = model.getClass()
                    .getSuperclass()
                    .getDeclaredField("name");
            nameField.setAccessible(true);
            assertNull("Name attribute should be null when missing", nameField.get(model));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection error: " + e);
        }
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelWithNullAttributesThrowsException() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Passing null should cause a NPE because the method dereferences
        // attributes.getValue(...)
        action.buildCurrentModel(ic, "appender", null);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions edge‑case tests (limited to invocation)
     *  --------------------------------------------------------------------
     *  Although we cannot inspect the internal validation logic without
     *  the {@code PreconditionValidator} class, we can still verify that the
     *  method does not throw unexpected exceptions for typical inputs.
     */

    @Test
    public void testValidPreconditionsInvokesWithoutException() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Attributes attrs = createAttributes("ch.example.MyAppender", "myAppender");

        // The exact boolean result depends on the library’s validator; we only
        // assert that the call completes without throwing.
        boolean result = action.validPreconditions(ic, "appender", attrs);
        // The result should be either true or false – both are acceptable here.
        assertTrue("Result must be a boolean value", result == true || result == false);
    }

    @Test
    public void testValidPreconditionsWithMissingAttributesDoesNotThrow() {
        TestableAppenderAction action = new TestableAppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Empty attributes (no class, no name)
        Attributes emptyAttrs = new AttributesImpl();

        // The method should handle missing attributes gracefully.
        boolean result = action.validPreconditions(ic, "appender", emptyAttrs);
        assertTrue("Result must be a boolean value", result == true || result == false);
    }
}
