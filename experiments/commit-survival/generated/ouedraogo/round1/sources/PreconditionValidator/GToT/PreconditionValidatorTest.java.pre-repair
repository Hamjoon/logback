package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PreconditionValidator}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (constructor, each validator, {@code generic} and {@code isValid})</li>
 *   <li>Typical (happy‑path) usage</li>
 *   <li>Edge cases such as {@code null} attributes, missing attributes,
 *       empty attribute values and unexpected attribute counts</li>
 *   <li>Verification that the internal {@code valid} flag is correctly
 *       updated after each validation step.</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are created
 * from the public API that is listed in the problem statement.
 */
public class PreconditionValidatorTest {

    /* --------------------------------------------------------------
     * Helper classes / methods
     * -------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation required only to satisfy
     * the {@code setContext} / {@code getContext} calls inside
     * {@link PreconditionValidator}. All methods are no‑ops.
     */
    private static class SimpleContext implements Context {

        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }

        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(Status status) { /* no‑op */ }

        // The real Context interface contains many more methods (putObject,
        // getObject, etc.).  Providing empty implementations for all of them
        // satisfies the compiler without affecting the behaviour we test.
        @Override public void putObject(String key, Object value) { }
        @Override public Object getObject(String key) { return null; }
        @Override public void removeObject(String key) { }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
        @Override public void reset() { }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) { }
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /**
     * Factory method that builds a {@link PreconditionValidator} with the
     * supplied {@link Attributes}.  The method also creates the required
     * {@code origin} and {@code SaxEventInterpretationContext} objects.
     */
    private PreconditionValidator validatorFor(AttributesImpl attrs) {
        // origin – a simple ContextAwareBase that holds a SimpleContext
        ContextAwareBase origin = new ContextAwareBase() {};
        origin.setContext(new SimpleContext());

        // interpretation context – the constructor requires a Context and a
        // SaxEventInterpreter; the latter can be {@code null} for our tests.
        SaxEventInterpretationContext intercon =
                new SaxEventInterpretationContext(new SimpleContext(), null);

        // tag name used only for error messages – any non‑null value works.
        return new PreconditionValidator(origin, intercon, "testTag", attrs);
    }

    /* --------------------------------------------------------------
     * 1.  Public method signatures (extracted for documentation)
     * --------------------------------------------------------------
     *
     *  public PreconditionValidator(ContextAware origin,
     *                                 SaxEventInterpretationContext intercon,
     *                                 String name,
     *                                 Attributes attributes)
     *
     *  public PreconditionValidator validateZeroAttributes()
     *  public PreconditionValidator validateClassAttribute()
     *  public PreconditionValidator validateNameAttribute()
     *  public PreconditionValidator validateValueAttribute()
     *  public PreconditionValidator validateRefAttribute()
     *  public PreconditionValidator generic(String attributeName)
     *  public boolean isValid()
     */

    /* --------------------------------------------------------------
     * 2.  Basic (happy‑path) test cases
     * -------------------------------------------------------------- */

    @Test
    public void testValidateZeroAttributes_WithNoAttributes_ShouldBeValid() {
        AttributesImpl attrs = null; // simulate missing attribute container
        PreconditionValidator v = validatorFor(attrs);
        v.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", v.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithEmptyAttributes_ShouldBeValid() {
        AttributesImpl attrs = new AttributesImpl(); // length == 0
        PreconditionValidator v = validatorFor(attrs);
        v.validateZeroAttributes();
        assertTrue(v.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNonEmptyAttributes_ShouldInvalidate() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        PreconditionValidator v = validatorFor(attrs);
        v.validateZeroAttributes();
        assertFalse("Validator must be invalid when attributes are present", v.isValid());
    }

    @Test
    public void testGeneric_MissingAttribute_ShouldInvalidate() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator v = validatorFor(attrs);
        v.generic("missing");
        assertFalse(v.isValid());
    }

    @Test
    public void testGeneric_PresentNonEmptyAttribute_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "present", "present", "CDATA", "someValue");
        PreconditionValidator v = validatorFor(attrs);
        v.generic("present");
        assertTrue(v.isValid());
    }

    @Test
    public void testGeneric_PresentEmptyAttribute_ShouldInvalidate() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "empty", "empty", "CDATA", ""); // empty string
        PreconditionValidator v = validatorFor(attrs);
        v.generic("empty");
        assertFalse(v.isValid());
    }

    @Test
    public void testValidateClassAttribute_WithClassAttr_ShouldBeValid() {
        AttributesImpl attrs = new AttributesImpl();
        // Action.CLASS_ATTRIBUTE is defined as "class" in Logback source.
        attrs.addAttribute("", "class", "class", "CDATA", "com.example.MyClass");
        PreconditionValidator v = validatorFor(attrs);
        v.validateClassAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void testValidateClassAttribute_Missing_ShouldInvalidate() {
        AttributesImpl attrs = new AttributesImpl(); // no "class" attribute
        PreconditionValidator v = validatorFor(attrs);
        v.validateClassAttribute();
        assertFalse(v.isValid());
    }

    @Test
    public void testValidateNameAttribute_WithNameAttr_ShouldBeValid() {
        AttributesImpl attrs = new AttributesImpl();
        // Action.NAME_ATTRIBUTE is defined as "name".
        attrs.addAttribute("", "name", "name", "CDATA", "myName");
        PreconditionValidator v = validatorFor(attrs);
        v.validateNameAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void testValidateNameAttribute_Missing_ShouldInvalidate() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validatorFor(attrs);
        v.validateNameAttribute();
        assertFalse(v.isValid());
    }

    @Test
    public void testValidateValueAttribute_WithValueAttr_ShouldBeValid() {
        AttributesImpl attrs = new AttributesImpl();
        // JoranConstants.VALUE_ATTR is defined as "value".
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR,
                "CDATA", "someValue");
        PreconditionValidator v = validatorFor(attrs);
        v.validateValueAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void testValidateValueAttribute_Missing_ShouldInvalidate() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validatorFor(attrs);
        v.validateValueAttribute();
        assertFalse(v.isValid());
    }

    @Test
    public void testValidateRefAttribute_WithRefAttr_ShouldBeValid() {
        AttributesImpl attrs = new AttributesImpl();
        // JoranConstants.REF_ATTRIBUTE is defined as "ref".
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE,
                "CDATA", "someRef");
        PreconditionValidator v = validatorFor(attrs);
        v.validateRefAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void testValidateRefAttribute_Missing_ShouldInvalidate() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validatorFor(attrs);
        v.validateRefAttribute();
        assertFalse(v.isValid());
    }

    /* --------------------------------------------------------------
     * 3.  Chaining & combined scenarios (edge cases)
     * -------------------------------------------------------------- */

    @Test
    public void testChaining_ValidThenInvalid_ShouldReflectLastState() {
        AttributesImpl attrs = new AttributesImpl();
        // first call: zero attributes – valid
        // second call: require a "class" attribute – missing => invalid
        PreconditionValidator v = validatorFor(attrs);
        v.validateZeroAttributes()
         .validateClassAttribute(); // missing "class"
        assertFalse(v.isValid());
    }

    @Test
    public void testChaining_MultipleValidations_AllValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "class", "class", "CDATA", "com.Foo");
        attrs.addAttribute("", "name", "name", "CDATA", "myName");
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR,
                "CDATA", "val");
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE,
                "CDATA", "ref");
        PreconditionValidator v = validatorFor(attrs);
        v.validateClassAttribute()
         .validateNameAttribute()
         .validateValueAttribute()
         .validateRefAttribute()
         .validateZeroAttributes(); // will invalidate because attrs not empty
        // The last validation should flip the flag to false
        assertFalse(v.isValid());
    }

    @Test
    public void testIsValid_DefaultState_ShouldBeTrue() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validatorFor(attrs);
        assertTrue("A freshly created validator should be valid", v.isValid());
    }

    /* --------------------------------------------------------------
     * 4.  Defensive test – null Attributes passed to generic()
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGeneric_WithNullAttributes_ShouldThrowNPE() {
        // Build validator with a null Attributes container.
        PreconditionValidator v = validatorFor(null);
        // The generic method accesses attributes.getValue(..) unconditionally,
        // thus a NPE is expected.
        v.generic("any");
    }
}
