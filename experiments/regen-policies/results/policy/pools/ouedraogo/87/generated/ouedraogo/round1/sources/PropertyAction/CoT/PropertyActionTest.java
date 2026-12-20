package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Test suite for {@link PropertyAction}.
 *
 * <p>This class demonstrates:
 * <ul>
 *   <li>Extraction of the public API of {@code PropertyAction} (including inherited methods).</li>
 *   <li>Basic functionality tests for each public method.</li>
 *   <li>Edge‑case and exception handling tests (missing attributes, deprecated element name, etc.).</li>
 *   <li>Use of real objects (no custom subclassing of library classes) and Mockito only for
 *       collaborators such as {@link Context}, {@link StatusManager},
 *       {@link SaxEventInterpreter} and {@link Attributes}.</li>
 * </ul>
 * </p>
 */
public class PropertyActionTest {

    /* ----------------------------------------------------------------------
     *  Public API of PropertyAction (including inherited public methods)
     * ---------------------------------------------------------------------- */
    // From BaseModelAction (public)
    //   void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    //   void body(SaxEventInterpretationContext, String) throws ActionException
    //   void end(SaxEventInterpretationContext, String) throws ActionException
    // From Action (public)
    //   String toString()
    //   static int getLineNumber(SaxEventInterpretationContext)
    // ---------------------------------------------------------------------- */

    private PropertyAction action;
    private SaxEventInterpretationContext interpretationContext;
    private Context mockContext;
    private StatusManager mockStatusManager;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // Mock collaborators required to build a SaxEventInterpretationContext
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        mockInterpreter = mock(SaxEventInterpreter.class);

        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        action = new PropertyAction();
        action.setContext(mockContext);
    }

    /* ----------------------------------------------------------------------
     *  Helper to create a mock Attributes instance that returns the supplied
     *  values for the well‑known attribute names.
     * ---------------------------------------------------------------------- */
    private Attributes mockAttributes(String name, String value, String file,
                                      String resource, String scope) {
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(name);
        when(attrs.getValue(Action.VALUE_ATTRIBUTE)).thenReturn(value);
        when(attrs.getValue(Action.FILE_ATTRIBUTE)).thenReturn(file);
        when(attrs.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn(resource);
        when(attrs.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn(scope);
        return attrs;
    }

    /* ----------------------------------------------------------------------
     *  1. Basic test for the public method {@code begin(...)}.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBeginCreatesAndPushesPropertyModel() throws ActionException {
        Attributes attrs = mockAttributes("myProp", "123", null, null, "local");

        // invoke the method under test
        action.begin(interpretationContext, "property", attrs);

        // After begin, the top of the model stack must be a PropertyModel
        Model top = interpretationContext.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("Top model should be a PropertyModel", top instanceof PropertyModel);

        PropertyModel pm = (PropertyModel) top;
        assertEquals("myProp", pm.getName());
        assertEquals("123", pm.getValue());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertEquals("local", pm.getScopeStr());
    }

    /* ----------------------------------------------------------------------
     *  2. Basic test for the public method {@code body(...)}.
     *  The default implementation in BaseModelAction does nothing, therefore
     *  we only verify that no exception is thrown.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBodyDoesNotThrow() throws ActionException {
        // No model is needed for this test; just call the method.
        action.body(interpretationContext, "some body text");
        // If we reach here, the method behaved as expected (no exception)
    }

    /* ----------------------------------------------------------------------
     *  3. Basic test for the public method {@code end(...)}.
     *  The default implementation in BaseModelAction removes the current model
     *  from the stack.  We verify that the stack is emptied after a matching
     *  begin/end pair.
     *  ------------------------------------------------------------------- */
    @Test
    public void testEndPopsModel() throws ActionException {
        Attributes attrs = mockAttributes("p", "v", null, null, null);
        action.begin(interpretationContext, "property", attrs);
        assertFalse("Stack must not be empty after begin()", interpretationContext.isModelStackEmpty());

        action.end(interpretationContext, "property");
        assertTrue("Stack must be empty after end()", interpretationContext.isModelStackEmpty());
    }

    /* ----------------------------------------------------------------------
     *  4. Test for {@code toString()} – it should return a non‑null string that
     *  contains the class name.
     *  ------------------------------------------------------------------- */
    @Test
    public void testToStringContainsClassName() {
        String s = action.toString();
        assertNotNull("toString() must not return null", s);
        assertThat(s, containsString(PropertyAction.class.getSimpleName()));
    }

    /* ----------------------------------------------------------------------
     *  5. Test for the static utility {@code Action.getLineNumber(...)}.
     *  The method is static; we only verify that it forwards the call to the
     *  underlying interpreter without throwing.
     *  ------------------------------------------------------------------- */
    @Test
    public void testGetLineNumberStatic() {
        // The mock interpreter will return a fixed line number when asked.
        when(mockInterpreter.getLineNumber()).thenReturn(42);
        int line = Action.getLineNumber(interpretationContext);
        assertEquals(42, line);
    }

    /* ----------------------------------------------------------------------
     *  6. Edge‑case test for {@code validPreconditions(...)} when the element
     *     name is deprecated ("substitutionProperty").
     *
     *     We use a Mockito spy to verify that a warning is emitted via
     *     {@code addWarn(String)}.
     *  ------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsAddsWarningForDeprecatedElement() throws Exception {
        PropertyAction spyAction = Mockito.spy(new PropertyAction());
        // The spy must have the same context as the real action
        spyAction.setContext(mockContext);

        Attributes attrs = mockAttributes(null, null, null, null, null);
        // Use reflection because the method is protected
        java.lang.reflect.Method m = PropertyAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(spyAction, interpretationContext, "substitutionProperty", attrs);
        assertTrue("validPreconditions should return true even for deprecated element", result);

        // Verify that a warning was added
        verify(spyAction, times(1)).addWarn(
                "[substitutionProperty] element has been deprecated. Please use the [variable] element instead.");
    }

    /* ----------------------------------------------------------------------
     *  7. Edge‑case test for {@code validPreconditions(...)} with a normal
     *     element name – no warning must be emitted.
     *  ------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsNoWarningForNormalElement() throws Exception {
        PropertyAction spyAction = Mockito.spy(new PropertyAction());
        spyAction.setContext(mockContext);

        Attributes attrs = mockAttributes(null, null, null, null, null);
        java.lang.reflect.Method m = PropertyAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(spyAction, interpretationContext, "property", attrs);
        assertTrue(result);

        // No warning should be added
        verify(spyAction, never()).addWarn(anyString());
    }

    /* ----------------------------------------------------------------------
     *  8. Edge‑case test for {@code buildCurrentModel(...)} when some
     *     attributes are missing (null).  The resulting PropertyModel must
     *     contain null for those fields.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModelWithMissingAttributes() throws Exception {
        // Only provide the 'name' attribute; everything else will be null.
        Attributes attrs = mockAttributes("onlyName", null, null, null, null);

        java.lang.reflect.Method m = PropertyAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Model model = (Model) m.invoke(action, interpretationContext, "property", attrs);

        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("onlyName", pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertNull(pm.getScopeStr());
    }

    /* ----------------------------------------------------------------------
     *  9. Edge‑case test for {@code buildCurrentModel(...)} with all attributes
     *     present – verifies that each setter is exercised.
     *  ------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModelAllAttributesSet() throws Exception {
        Attributes attrs = mockAttributes("fullProp", "val", "path/file.properties",
                "classpath:myresource.xml", "system");

        java.lang.reflect.Method m = PropertyAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Model model = (Model) m.invoke(action, interpretationContext, "property", attrs);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("fullProp", pm.getName());
        assertEquals("val", pm.getValue());
        assertEquals("path/file.properties", pm.getFile());
        assertEquals("classpath:myresource.xml", pm.getResource());
        assertEquals("system", pm.getScopeStr());
    }

    /* ----------------------------------------------------------------------
     *  10. Verify that {@code begin(...)} propagates an {@link ActionException}
     *      when the underlying interpreter throws an exception while retrieving
     *      the line number (simulated via the mock interpreter).
     *  ------------------------------------------------------------------- */
    @Test(expected = ActionException.class)
    public void testBeginPropagatesActionExceptionFromInterpreter() throws Exception {
        // Force the interpreter to throw a RuntimeException when getLineNumber() is called.
        when(mockInterpreter.getLineNumber()).thenThrow(new RuntimeException("boom"));
        // Re‑create the context with the faulty interpreter
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Attributes attrs = mockAttributes("p", "v", null, null, null);
        // The call should result in an ActionException wrapping the RuntimeException
        action.begin(interpretationContext, "property", attrs);
    }

    /* ----------------------------------------------------------------------
     *  11. Verify that {@code end(...)} does not throw when called with an
     *      empty model stack (graceful handling).  This is an edge case that
     *      should not result in an exception.
     *  ------------------------------------------------------------------- */
    @Test
    public void testEndGracefullyHandlesEmptyStack() throws ActionException {
        // Ensure the stack is empty
        assertTrue(interpretationContext.isModelStackEmpty());

        // Should not throw
        action.end(interpretationContext, "property");
    }
}
