package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportActionTest {

    /** --------------------------------------------------------------------
     *  1. List of public (and protected) methods of ImportAction
     *  --------------------------------------------------------------------
     *
     *  Inherited from BaseModelAction / Action (public):
     *   - void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                String name, Attributes attributes) throws ActionException
     *   - void body(SaxEventInterpretationContext ec, String body) throws ActionException
     *   - void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *              String name) throws ActionException
     *
     *  Declared in ImportAction (protected):
     *   - boolean validPreconditions(SaxEventInterpretationContext intercon,
     *                               String name, Attributes attributes)
     *   - Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
     *                             String localName, Attributes attributes)
     *
     *  -------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  Helper to create a minimal SaxEventInterpretationContext.
     *  The real Context and SaxEventInterpreter implementations are not needed
     *  for the behaviours we are testing (they are only stored internally).
     *  -------------------------------------------------------------------- */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both parameters may be null – the constructor does not dereference them
        // for the operations we perform in the tests.
        return new SaxEventInterpretationContext(null, null);
    }

    /** --------------------------------------------------------------------
     *  Helper to invoke a protected method via reflection.
     *  -------------------------------------------------------------------- */
    private Object invokeProtected(Object target, String methodName,
                                   Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** --------------------------------------------------------------------
     *  Basic test for buildCurrentModel – happy path.
     *  -------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Prepare attributes containing the CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyConfig");

        Model model = (Model) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",               // local name – not used by the method
                attrs
        );

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be instance of ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name must be copied from attribute",
                "com.example.MyConfig",
                importModel.getClassName());
    }

    /** --------------------------------------------------------------------
     *  Edge case: attribute CLASS_ATTRIBUTE missing – className should be null.
     *  -------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes

        Model model = (Model) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",
                emptyAttrs
        );

        assertNotNull("Model should still be created", model);
        assertTrue("Model should be ImportModel", model instanceof ImportModel);
        assertNull("Class name must be null when attribute is absent",
                ((ImportModel) model).getClassName());
    }

    /** --------------------------------------------------------------------
     *  Basic test for validPreconditions – attribute present → true.
     *  -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsWhenClassAttributePresent() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Config");

        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",
                attrs
        );

        assertTrue("validPreconditions should return true when class attribute is present", result);
    }

    /** --------------------------------------------------------------------
     *  Edge case: class attribute missing → false.
     *  -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsWhenClassAttributeMissing() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty

        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",
                attrs
        );

        assertFalse("validPreconditions should return false when class attribute is missing", result);
    }

    /** --------------------------------------------------------------------
     *  Edge case: class attribute present but empty string → false (treated as invalid).
     *  -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsWithEmptyClassAttribute() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   "); // whitespace only

        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",
                attrs
        );

        // The real PreconditionValidator treats a blank value as invalid; we assert false.
        assertFalse("validPreconditions should return false for blank class attribute", result);
    }

    /** --------------------------------------------------------------------
     *  Edge case: null Attributes reference – should be handled gracefully (return false).
     *  -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsWithNullAttributes() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",
                (Attributes) null
        );

        assertFalse("validPreconditions should return false when attributes is null", result);
    }

    /** --------------------------------------------------------------------
     *  Edge case: null SaxEventInterpretationContext – should not throw NPE.
     *  -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsWithNullContext() throws Exception {
        ImportAction action = new ImportAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Config");

        Boolean result = (Boolean) invokeProtected(
                action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                (SaxEventInterpretationContext) null,
                "import",
                attrs
        );

        // The validator only checks the attribute, so the result should be true.
        assertTrue("validPreconditions should return true even when context is null (attribute present)", result);
    }

    /** --------------------------------------------------------------------
     *  Verify that buildCurrentModel returns a fresh ImportModel each call
     *  (no shared mutable state).
     *  -------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModelCreatesDistinctInstances() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "A");

        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "B");

        ImportModel model1 = (ImportModel) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",
                attrs1
        );

        ImportModel model2 = (ImportModel) invokeProtected(
                action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx,
                "import",
                attrs2
        );

        assertNotSame("Two calls must return distinct ImportModel instances", model1, model2);
        assertEquals("First model class name", "A", model1.getClassName());
        assertEquals("Second model class name", "B", model2.getClassName());
    }
}
