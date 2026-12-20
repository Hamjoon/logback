package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of the public API of {@code ImportAction} (inherited from {@code BaseModelAction}).</li>
 *   <li>Basic behaviour of the two protected overrides:
 *        <ul>
 *          <li>{@code buildCurrentModel(...)} – creates an {@link ImportModel} and populates the class name.</li>
 *          <li>{@code validPreconditions(...)} – delegates to {@code PreconditionValidator} and returns its validity flag.</li>
 *        </ul>
 *   </li>
 *   <li>Edge‑case handling such as missing or empty {@code class} attribute.</li>
 *   <li>Exception‑propagation scenarios (illegal arguments, reflection errors).</li>
 * </ul>
 *
 * Because the methods under test are {@code protected}, the suite accesses them via reflection.
 * No mocking frameworks are used; real objects are instantiated according to the public API
 * supplied in the exercise description.
 */
public class ImportActionTest {

    /** Helper to invoke a protected method on {@link ImportAction} via reflection. */
    private Object invokeProtected(Method method, ImportAction action,
                                   Object... args) throws InvocationTargetException, IllegalAccessException {
        method.setAccessible(true);
        return method.invoke(action, args);
    }

    /** Creates a minimal {@link SaxEventInterpretationContext} – both constructor arguments may be {@code null}
     *  because the tests do not depend on the context’s internal behaviour. */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /** ------------------------------------------------------------
     *  1. Public API extraction (informational only – the class only
     *     inherits public methods from {@code BaseModelAction}).
     *  ------------------------------------------------------------ */
    @Test
    public void testPublicMethodsExistence() {
        // The public methods are defined in the superclass BaseModelAction.
        // We only verify that ImportAction inherits them.
        Class<?> clazz = ImportAction.class;
        try {
            clazz.getMethod("begin", SaxEventInterpretationContext.class, String.class,
                    org.xml.sax.Attributes.class);
            clazz.getMethod("body", SaxEventInterpretationContext.class, String.class);
            clazz.getMethod("end", SaxEventInterpretationContext.class, String.class);
        } catch (NoSuchMethodException e) {
            fail("Expected public method missing: " + e.getMessage());
        }
    }

    /** ------------------------------------------------------------
     *  2. Basic test for {@code buildCurrentModel(...)} – normal case.
     *  ------------------------------------------------------------ */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");

        Method buildMethod = ImportAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);

        // Act
        Model result = (Model) invokeProtected(buildMethod, action,
                createInterpretationContext(), "import", attrs);

        // Assert
        assertNotNull("buildCurrentModel must return a non‑null model", result);
        assertTrue("Returned model should be an ImportModel", result instanceof ImportModel);
        ImportModel importModel = (ImportModel) result;
        assertEquals("Class name should be copied from the attribute",
                "com.example.MyClass", importModel.getClassName());
    }

    /** ------------------------------------------------------------
     *  3. Edge case – missing {@code class} attribute.
     *  ------------------------------------------------------------ */
    @Test
    public void testBuildCurrentModelMissingClassAttribute() throws Exception {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        Method buildMethod = ImportAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);

        // Act
        Model result = (Model) invokeProtected(buildMethod, action,
                createInterpretationContext(), "import", attrs);

        // Assert
        assertNotNull("Model must still be created even if class attribute is missing", result);
        assertTrue(result instanceof ImportModel);
        ImportModel importModel = (ImportModel) result;
        assertNull("Class name should be null when attribute is absent",
                importModel.getClassName());
    }

    /** ------------------------------------------------------------
     *  4. Basic test for {@code validPreconditions(...)} – attribute present.
     *  ------------------------------------------------------------ */
    @Test
    public void testValidPreconditionsWithClassAttribute() throws Exception {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.SomeClass");

        Method validMethod = ImportAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);

        // Act
        Boolean valid = (Boolean) invokeProtected(validMethod, action,
                createInterpretationContext(), "import", attrs);

        // Assert
        // The exact outcome depends on PreconditionValidator implementation.
        // According to the library contract, a present class attribute should be valid.
        assertTrue("validPreconditions should return true when class attribute is supplied", valid);
    }

    /** ------------------------------------------------------------
     *  5. Edge case – missing {@code class} attribute.
     *  ------------------------------------------------------------ */
    @Test
    public void testValidPreconditionsWithoutClassAttribute() throws Exception {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl(); // empty

        Method validMethod = ImportAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);

        // Act
        Boolean valid = (Boolean) invokeProtected(validMethod, action,
                createInterpretationContext(), "import", attrs);

        // Assert
        // Without a class attribute the validator should mark the pre‑conditions as invalid.
        assertFalse("validPreconditions should return false when class attribute is missing", valid);
    }

    /** ------------------------------------------------------------
     *  6. Edge case – empty class attribute value.
     *  ------------------------------------------------------------ */
    @Test
    public void testValidPreconditionsWithEmptyClassAttribute() throws Exception {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   "); // whitespace only

        Method validMethod = ImportAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);

        // Act
        Boolean valid = (Boolean) invokeProtected(validMethod, action,
                createInterpretationContext(), "import", attrs);

        // Assert
        // An empty/blank class name is considered invalid by the validator.
        assertFalse("validPreconditions should return false for blank class attribute", valid);
    }

    /** ------------------------------------------------------------
     *  7. Defensive test – passing {@code null} attributes should
     *     result in a {@code NullPointerException} (the method does not
     *     guard against null according to its source code).
     *  ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelNullAttributes() throws Throwable {
        // Arrange
        ImportAction action = new ImportAction();

        Method buildMethod = ImportAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);

        try {
            // Act – this should throw NPE when attributes.getValue(...) is invoked.
            invokeProtected(buildMethod, action,
                    createInterpretationContext(), "import", null);
        } catch (InvocationTargetException ite) {
            // unwrap the underlying exception for JUnit's expected exception handling
            throw ite.getCause();
        }
    }

    /** ------------------------------------------------------------
     *  8. Defensive test – passing {@code null} for the interpretation
     *     context to {@code validPreconditions} should also throw
     *     {@code NullPointerException}.
     *  ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsNullContext() throws Throwable {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Foo");

        Method validMethod = ImportAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);

        try {
            // Act
            invokeProtected(validMethod, action,
                    null, "import", attrs);
        } catch (InvocationTargetException ite) {
            throw ite.getCause();
        }
    }
}
