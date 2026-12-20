package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ShutdownHookAction}.
 *
 * The tests focus on the two protected methods that {@code ShutdownHookAction}
 * overrides from {@link BaseModelAction}:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – expected to always return {@code true}</li>
 *   <li>{@code buildCurrentModel(...)} – creates a {@link ShutdownHookModel}
 *       and copies the {@code class} attribute (named {@code CLASS_ATTRIBUTE}) into the model</li>
 * </ul>
 *
 * Because the methods are {@code protected}, a small concrete subclass
 * {@code TestableShutdownHookAction} is defined inside the test class to expose
 * them as {@code public} methods.  This approach avoids the use of mocking
 * frameworks and respects the instruction to construct real objects only.
 */
public class ShutdownHookActionTest {

    /**
     * Concrete subclass that simply forwards the protected methods of
     * {@link ShutdownHookAction} as {@code public} methods so that they can be
     * invoked from the test code.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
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

    /* --------------------------------------------------------------------- */
    /* 1.  Extraction of public (exposed) methods                           */
    /* --------------------------------------------------------------------- */
    // The class itself does not declare any public methods, but the two
    // protected overrides are exercised through the Testable subclass.
    // Their signatures are:
    //   public boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
    //   public Model    buildCurrentModel(SaxEventInterpretationContext, String, Attributes)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic functional tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testValidPreconditionsAlwaysTrue() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // empty attributes

        boolean result = action.validPreconditions(ctx, "shutdownHook", attrs);
        assertTrue("validPreconditions should always return true", result);
    }

    @Test
    public void testBuildCurrentModelCreatesShutdownHookModel() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // Prepare attributes with the required CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyHook");

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);

        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Returned model must be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);
    }

    @Test
    public void testBuildCurrentModelCopiesClassAttribute() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        final String expectedClassName = "com.example.MyHook";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertTrue(model instanceof ShutdownHookModel);

        // The className field is defined in ComponentModel (the superclass of
        // ShutdownHookModel).  It is not part of the public API, therefore we
        // use reflection to verify that the value has been set correctly.
        Field classNameField = findFieldInHierarchy(model.getClass(), "className");
        assertNotNull("Unable to locate 'className' field via reflection", classNameField);
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertEquals("The class attribute must be stored inside the model",
                expectedClassName, actual);
    }

    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // Attributes without CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "someOtherAttribute", "CDATA", "value");

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertTrue(model instanceof ShutdownHookModel);

        // The className field should be null when the attribute is absent
        Field classNameField = findFieldInHierarchy(model.getClass(), "className");
        assertNotNull(classNameField);
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertNull("When CLASS_ATTRIBUTE is missing the model's className must be null", actual);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case / exception handling tests                              */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullAttributesThrowsNPE() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // Passing a null Attributes reference should result in NPE because
        // the base implementation (which always returns true) does not use it,
        // but the contract of the method in the real framework expects a non‑null
        // argument.  This test documents the expected failure mode.
        action.validPreconditions(ctx, "shutdownHook", null);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelWithNullAttributesThrowsNPE() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // The overridden method accesses attributes.getValue(...), so a null
        // reference must cause a NullPointerException.
        action.buildCurrentModel(ctx, "shutdownHook", null);
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a minimal {@link SaxEventInterpretationContext} required for the
     * tests.  The constructor needs a {@link Context} and a {@link SaxEventInterpreter};
     * both can be dummy (null) because the action under test does not interact
     * with them.
     */
    private SaxEventInterpretationContext createDummyInterpretationContext() {
        // Context and SaxEventInterpreter are part of the Logback SPI.  For the
        // purpose of these unit tests we can safely pass {@code null} because
        // the action does not dereference them.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Walks the class hierarchy to locate a field with the given name.
     *
     * @param clazz the start class
     * @param name  field name to look for
     * @return the {@link Field} object or {@code null} if not found
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
