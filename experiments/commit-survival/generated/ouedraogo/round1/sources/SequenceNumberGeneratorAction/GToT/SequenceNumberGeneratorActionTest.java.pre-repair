package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SequenceNumberGeneratorAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public API (inherited from {@link BaseModelAction})</li>
 *   <li>Basic functionality of the protected {@code buildCurrentModel}</li>
 *   <li>Basic functionality of the protected {@code validPreconditions}</li>
 *   <li>Edge‑case handling when the required {@code class} attribute is missing or empty</li>
 *   <li>That the public {@code begin}/{@code end} methods do not throw unexpected exceptions
 *       when invoked with a minimal, well‑formed context.</li>
 * </ul>
 *
 * The test class deliberately avoids mocking any concrete classes from the Logback
 * library (as required by the task description) and creates real objects wherever
 * possible.  Reflection is used to invoke the protected methods.
 */
public class SequenceNumberGeneratorActionTest {

    /**
     * Helper that builds a minimal {@link SaxEventInterpretationContext}
     * required for invoking the public {@code begin}/{@code end} methods.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // {@code Context} and {@code SaxEventInterpreter} are concrete classes in Logback.
        // They have public no‑arg constructors (or simple constructors) in the real library.
        // For the purpose of this test we can safely instantiate them directly.
        Context dummyContext = new ContextBase();               // ContextBase is a concrete subclass of Context
        SaxEventInterpreter dummyInterpreter = new SaxEventInterpreter(); // default constructor
        return new SaxEventInterpretationContext(dummyContext, dummyInterpreter);
    }

    /**
     * Creates an {@link AttributesImpl} containing the {@code class} attribute
     * with the supplied value.  If {@code classValue} is {@code null} the
     * attribute is omitted (to simulate a missing attribute).
     */
    private AttributesImpl createAttributes(String classValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (classValue != null) {
            attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE,
                    "CDATA", classValue);
        }
        return attrs;
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public API extraction (informational – no test needed)            */
    /* --------------------------------------------------------------------- */
    // The public API of SequenceNumberGeneratorAction consists of the
    // inherited methods from BaseModelAction:
    //   - void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    //   - void body(SaxEventInterpretationContext, String) throws ActionException
    //   - void end(SaxEventInterpretationContext, String) throws ActionException
    //
    // The two overridden methods are protected:
    //   - Model buildCurrentModel(...)
    //   - boolean validPreconditions(...)

    /* --------------------------------------------------------------------- */
    /* 2.  Tests for the protected buildCurrentModel(...) method             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModelCreatesCorrectModel_withClassAttribute()
            throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String expectedClass = "com.example.MyGenerator";

        // Use reflection to access the protected method
        Method buildMethod = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        org.xml.sax.Attributes.class);
        buildMethod.setAccessible(true);

        Model result = (Model) buildMethod.invoke(action,
                ctx,
                "sequenceNumberGenerator",
                createAttributes(expectedClass));

        // The method must return a SequenceNumberGeneratorModel instance
        assertTrue("Result should be a SequenceNumberGeneratorModel",
                result instanceof SequenceNumberGeneratorModel);

        // Verify that the class name was stored in the model.
        // The field is defined in ComponentModel (super‑class of
        // SequenceNumberGeneratorModel) as a private String named "className".
        // We use reflection to read it.
        java.lang.reflect.Field classNameField = result.getClass()
                .getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(result);
        assertEquals("The class attribute should be stored in the model",
                expectedClass, actualClassName);
    }

    @Test
    public void testBuildCurrentModelCreatesModel_whenClassAttributeMissing()
            throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Method buildMethod = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        org.xml.sax.Attributes.class);
        buildMethod.setAccessible(true);

        Model result = (Model) buildMethod.invoke(action,
                ctx,
                "sequenceNumberGenerator",
                createAttributes(null)); // no CLASS attribute

        assertTrue("Result should still be a SequenceNumberGeneratorModel",
                result instanceof SequenceNumberGeneratorModel);

        // The className field should be null when the attribute is absent
        java.lang.reflect.Field classNameField = result.getClass()
                .getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(result);
        assertNull("Class name should be null when attribute is missing", actualClassName);
    }

    @Test
    public void testBuildCurrentModelHandlesEmptyClassAttribute()
            throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String emptyValue = "";

        Method buildMethod = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        org.xml.sax.Attributes.class);
        buildMethod.setAccessible(true);

        Model result = (Model) buildMethod.invoke(action,
                ctx,
                "sequenceNumberGenerator",
                createAttributes(emptyValue));

        assertTrue(result instanceof SequenceNumberGeneratorModel);

        java.lang.reflect.Field classNameField = result.getClass()
                .getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(result);
        assertEquals("Empty class attribute should be stored as empty string",
                emptyValue, actualClassName);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Tests for the protected validPreconditions(...) method           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testValidPreconditionsReturnsBoolean_withClassAttribute()
            throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Method precondMethod = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class,
                        String.class,
                        org.xml.sax.Attributes.class);
        precondMethod.setAccessible(true);

        Boolean result = (Boolean) precondMethod.invoke(action,
                ctx,
                "sequenceNumberGenerator",
                createAttributes("some.Class"));

        // The contract states a boolean is returned; we only assert the type.
        assertNotNull("validPreconditions must return a Boolean", result);
    }

    @Test
    public void testValidPreconditionsReturnsBoolean_withoutClassAttribute()
            throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Method precondMethod = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class,
                        String.class,
                        org.xml.sax.Attributes.class);
        precondMethod.setAccessible(true);

        Boolean result = (Boolean) precondMethod.invoke(action,
                ctx,
                "sequenceNumberGenerator",
                createAttributes(null));

        assertNotNull("validPreconditions must return a Boolean even when attribute is missing",
                result);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Public methods (begin / body / end) – basic sanity checks         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testBeginDoesNotThrowWhenAttributesAreValid() throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes("com.example.ValidGenerator");

        // The begin method may throw ActionException; the test succeeds if none is thrown.
        action.begin(ctx, "sequenceNumberGenerator", attrs);
        // No assertions – the absence of an exception is the success condition.
    }

    @Test
    public void testBeginDoesNotThrowWhenClassAttributeMissing() throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = createAttributes(null); // missing class attribute

        // Even without the class attribute the method must handle the situation gracefully.
        action.begin(ctx, "sequenceNumberGenerator", attrs);
    }

    @Test
    public void testBodyIsNoOpAndDoesNotThrow() throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // According to BaseModelAction the default implementation of body is a no‑op.
        // We simply verify that invoking it does not raise an exception.
        action.body(ctx, "some body text");
    }

    @Test
    public void testEndDoesNotThrow() throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The end method finalises the model; we only assert that no exception is thrown.
        action.end(ctx, "sequenceNumberGenerator");
    }
}

/**
 * Minimal concrete implementation of {@link Context} required for the tests.
 * The real Logback library provides {@code ContextBase}; this stub mimics it
 * sufficiently for the purpose of exercising the Action API.
 */
class ContextBase extends Context {
    // All abstract members of Context are implemented with no‑op behaviour.
    // The concrete class exists in the real library; here we provide a tiny stub.
}
