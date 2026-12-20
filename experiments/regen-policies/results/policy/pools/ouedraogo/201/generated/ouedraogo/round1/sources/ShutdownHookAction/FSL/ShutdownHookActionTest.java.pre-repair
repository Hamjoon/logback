package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ShutdownHookAction}.
 *
 * The class under test only overrides two protected methods:
 * <ul>
 *   <li>{@code validPreconditions} – always returns {@code true}</li>
 *   <li>{@code buildCurrentModel} – creates a {@link ShutdownHookModel} and sets its
 *       class name from the {@code class} attribute.</li>
 * </ul>
 *
 * Because the overridden methods are {@code protected}, a small test‑specific subclass
 * is used to expose them.  The tests verify:
 * <ol>
 *   <li>that {@code validPreconditions} returns {@code true} for a variety of inputs,</li>
 *   <li>that {@code buildCurrentModel} returns a fresh {@link ShutdownHookModel} instance,</li>
 *   <li>that the {@code class} attribute is correctly transferred to the model, and</li>
 *   <li>that a missing {@code class} attribute results in a {@code null} class name.</li>
 * </ol>
 */
public class ShutdownHookActionTest {

    /**
     * Helper subclass that exposes the protected methods of {@link ShutdownHookAction}
     * for testing.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Creates an {@link Attributes} instance containing a single attribute
     * whose name is {@link Action#CLASS_ATTRIBUTE} and whose value is the supplied
     * {@code className}.
     */
    private static Attributes attributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        // The Action class defines the constant CLASS_ATTRIBUTE – we use it as the qualified name.
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    /**
     * Creates an empty {@link Attributes} instance (no attributes at all).
     */
    private static Attributes emptyAttributes() {
        return new AttributesImpl();
    }

    @Test
    public void validPreconditions_ShouldAlwaysReturnTrue() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // Normal case – non‑null parameters
        assertTrue("validPreconditions must return true for ordinary arguments",
                action.callValidPreconditions(null, "shutdownHook", attributesWithClass("X")));

        // Null context
        assertTrue("validPreconditions must ignore a null interpretation context",
                action.callValidPreconditions(null, "shutdownHook", attributesWithClass("X")));

        // Null name
        assertTrue("validPreconditions must ignore a null element name",
                action.callValidPreconditions(null, null, attributesWithClass("X")));

        // Null attributes
        assertTrue("validPreconditions must ignore null attributes",
                action.callValidPreconditions(null, "shutdownHook", null));

        // All nulls
        assertTrue("validPreconditions must ignore all null arguments",
                action.callValidPreconditions(null, null, null));
    }

    @Test
    public void buildCurrentModel_ShouldCreateShutdownHookModelWithClassName() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        String expectedClassName = "com.example.MyShutdownHook";

        Model model = action.callBuildCurrentModel(null, "shutdownHook", attributesWithClass(expectedClassName));

        // The returned model must be a ShutdownHookModel
        assertTrue("Model created by buildCurrentModel must be a ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // Verify that the class name was stored in the model.
        // ComponentModel (the superclass) defines setClassName; a corresponding getter is not part of the public API,
        // therefore we use reflection to read the private field "className".
        try {
            java.lang.reflect.Field field = model.getClass().getSuperclass().getDeclaredField("className");
            field.setAccessible(true);
            Object actual = field.get(model);
            assertEquals("The className property of the model must match the attribute value",
                    expectedClassName, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access className field via reflection: " + e);
        }
    }

    @Test
    public void buildCurrentModel_ShouldHandleMissingClassAttributeGracefully() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        Model model = action.callBuildCurrentModel(null, "shutdownHook", emptyAttributes());

        assertTrue("Model must still be a ShutdownHookModel even when class attribute is absent",
                model instanceof ShutdownHookModel);

        // The className field should be null when the attribute is missing.
        try {
            java.lang.reflect.Field field = model.getClass().getSuperclass().getDeclaredField("className");
            field.setAccessible(true);
            Object actual = field.get(model);
            assertNull("className should be null when the CLASS attribute is not supplied", actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access className field via reflection: " + e);
        }
    }

    @Test
    public void buildCurrentModel_ShouldReturnNewInstanceOnEachCall() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        Model first = action.callBuildCurrentModel(null, "shutdownHook", attributesWithClass("A"));
        Model second = action.callBuildCurrentModel(null, "shutdownHook", attributesWithClass("B"));

        assertNotSame("Each invocation must create a distinct model instance", first, second);
    }
}
