package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefinePropertyAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public (inherited) method signatures – listed for documentation.</li>
 *   <li>Basic behaviour of {@code buildCurrentModel} – the method should create a {@link DefineModel}
 *       and copy the attribute values.</li>
 *   <li>Edge‑case handling of missing or empty attribute values.</li>
 *   <li>Behaviour of {@code validPreconditions} for the typical valid/invalid attribute
 *       combinations (name and class are required by the underlying {@code PreconditionValidator}).</li>
 * </ul>
 *
 * The protected methods are accessed via reflection because they are not part of the public API
 * of {@code DefinePropertyAction}.  No mocking frameworks are used for library classes – real
 * instances of {@link SaxEventInterpretationContext} (created with {@code null} arguments, which is
 * sufficient for the validator) and {@link AttributesImpl} are employed.
 */
public class DefinePropertyActionTest {

    /* ----------------------------------------------------------------------
     *  1.  PUBLIC METHOD LIST (inherited from BaseModelAction / Action)
     * ----------------------------------------------------------------------
     *
     *   public void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                     String name,
     *                     Attributes attributes) throws ActionException
     *
     *   public void body(SaxEventInterpretationContext ec,
     *                    String body) throws ActionException
     *
     *   public void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *                   String name) throws ActionException
     *
     *   protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
     *                                     String name,
     *                                     Attributes attributes)
     *
     *   protected boolean validPreconditions(SaxEventInterpretationContext ic,
     *                                         String name,
     *                                         Attributes attributes)
     *
     *   // plus methods inherited from ContextAwareBase (e.g., addInfo, addWarn, …)
     */

    // ----------------------------------------------------------------------
    // Helper to create a minimal SaxEventInterpretationContext instance.
    // ----------------------------------------------------------------------
    private SaxEventInterpretationContext createInterpretationContext() {
        // The constructor only needs a Context and a SaxEventInterpreter.
        // For the purpose of these unit tests the concrete values are irrelevant,
        // therefore we pass nulls (the validator does not dereference them).
        return new SaxEventInterpretationContext(null, null);
    }

    // ----------------------------------------------------------------------
    // 2. BASIC TESTS FOR buildCurrentModel
    // ----------------------------------------------------------------------
    @Test
    public void testBuildCurrentModelSetsAllAttributes() throws Exception {
        // Arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyClass");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act – invoke the protected method via reflection
        Method method = DefinePropertyAction.class.getDeclaredMethod(
                "buildCurrentModel", SaxEventInterpretationContext.class, String.class, AttributesImpl.class);
        method.setAccessible(true);
        Model model = (Model) method.invoke(action, ic, "define", attrs);

        // Assert
        assertTrue("Returned model should be a DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;
        assertEquals("my.package.MyClass", defineModel.getClassName());
        assertEquals("myProperty", defineModel.getName());
        assertEquals("context", defineModel.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelWithMissingAttributes() throws Exception {
        // Arrange – only the mandatory 'class' attribute is supplied
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyClass");
        // name and scope are omitted (they will be null inside the model)

        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Method method = DefinePropertyAction.class.getDeclaredMethod(
                "buildCurrentModel", SaxEventInterpretationContext.class, String.class, AttributesImpl.class);
        method.setAccessible(true);
        Model model = (Model) method.invoke(action, ic, "define", attrs);

        // Assert
        assertTrue(model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;
        assertEquals("my.package.MyClass", defineModel.getClassName());
        assertNull("Name attribute missing → null", defineModel.getName());
        assertNull("Scope attribute missing → null", defineModel.getScopeStr());
    }

    // ----------------------------------------------------------------------
    // 3. EDGE‑CASE / EXCEPTION TESTS FOR validPreconditions
    // ----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsAllRequiredAttributesPresent() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyClass");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");

        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Method method = DefinePropertyAction.class.getDeclaredMethod(
                "validPreconditions", SaxEventInterpretationContext.class, String.class, AttributesImpl.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action, ic, "define", attrs);

        assertTrue("When both class and name are present, preconditions should be valid", result);
    }

    @Test
    public void testValidPreconditionsMissingNameAttribute() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyClass");
        // NAME_ATTRIBUTE is deliberately omitted

        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Method method = DefinePropertyAction.class.getDeclaredMethod(
                "validPreconditions", SaxEventInterpretationContext.class, String.class, AttributesImpl.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action, ic, "define", attrs);

        assertFalse("Missing name attribute should make preconditions invalid", result);
    }

    @Test
    public void testValidPreconditionsMissingClassAttribute() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        // CLASS_ATTRIBUTE is deliberately omitted

        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Method method = DefinePropertyAction.class.getDeclaredMethod(
                "validPreconditions", SaxEventInterpretationContext.class, String.class, AttributesImpl.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action, ic, "define", attrs);

        assertFalse("Missing class attribute should make preconditions invalid", result);
    }

    @Test
    public void testValidPreconditionsEmptyAttributeValues() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   "); // whitespace only
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");   // empty string

        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Method method = DefinePropertyAction.class.getDeclaredMethod(
                "validPreconditions", SaxEventInterpretationContext.class, String.class, AttributesImpl.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action, ic, "define", attrs);

        // The underlying validator treats blank values as invalid; we expect false.
        assertFalse("Blank class and empty name should be considered invalid", result);
    }

    // ----------------------------------------------------------------------
    // 4.  Verify that the public inherited methods are reachable (smoke test)
    // ----------------------------------------------------------------------
    @Test
    public void testBeginDoesNotThrowWhenPreconditionsValid() throws Exception {
        // Arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyClass");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act & Assert – the method should complete without throwing ActionException
        action.begin(ic, "define", attrs);
    }

    @Test
    public void testEndDoesNotThrowWhenModelStackIsEmpty() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act & Assert – end should be a no‑op when there is no model on the stack.
        action.end(ic, "define");
    }
}
