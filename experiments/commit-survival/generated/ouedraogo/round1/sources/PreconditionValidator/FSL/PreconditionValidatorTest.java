package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PreconditionValidator}.
 *
 * <p>The tests create real {@link PreconditionValidator} instances using
 * minimal stub implementations of the required Logback interfaces.  No
 * mocking frameworks are used, and only the classes and methods that appear
 * in the source code or the supplied dependency signatures are referenced.</p>
 */
public class PreconditionValidatorTest {

    /** Minimal {@link ContextAware} implementation – all methods are no‑ops. */
    private static class DummyContextAware implements ContextAware {
        private Context context;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Very small {@link Attributes} implementation – only the methods used by
     *  {@code PreconditionValidator} are implemented. */
    private static class SimpleAttributes implements Attributes {
        private final java.util.Map<String, String> map = new java.util.HashMap<>();

        /** Adds an attribute; {@code value} may be {@code null}. */
        SimpleAttributes add(String name, String value) {
            map.put(name, value);
            return this;
        }

        @Override public int getLength() { return map.size(); }

        @Override public String getValue(String qName) { return map.get(qName); }

        // The remaining methods are not needed for the validator logic.
        @Override public String getURI(int index) { return null; }
        @Override public String getLocalName(int index) { return null; }
        @Override public String getQName(int index) { return null; }
        @Override public String getType(int index) { return null; }
        @Override public String getValue(int index) { return null; }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) { return -1; }
        @Override public String getType(String uri, String localName) { return null; }
        @Override public String getType(String qName) { return null; }
    }

    /** Helper to create a fresh validator instance for each test. */
    private PreconditionValidator newValidator(Attributes attrs) {
        DummyContextAware origin = new DummyContextAware();
        // The context can be null – the validator only forwards it to the base class.
        SaxEventInterpretationContext intercon = new SaxEventInterpretContextStub();
        return new PreconditionValidator(origin, intercon, "testTag", attrs);
    }

    /** A stub for {@link SaxEventInterpretationContext}.  The constructor of the
     *  real class is public and only stores the supplied arguments; its behaviour
     *  is not exercised by {@code PreconditionValidator} except for being passed
     *  to {@code Action.getLineNumber}.  Passing {@code null} values is safe for the
     *  purposes of these tests. */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        SaxEventInterpretContextStub() {
            super(null, null);
        }
    }

    @Test
    public void testValidateZeroAttributes_NullAttributes() {
        PreconditionValidator v = newValidator(null);
        PreconditionValidator returned = v.validateZeroAttributes();

        assertSame("Method should return the same instance", v, returned);
        assertTrue("Validator must stay valid when attributes are null", v.isValid());
    }

    @Test
    public void testValidateZeroAttributes_EmptyAttributes() {
        SimpleAttributes attrs = new SimpleAttributes(); // length == 0
        PreconditionValidator v = newValidator(attrs);
        v.validateZeroAttributes();

        assertTrue("Validator must stay valid for empty attribute list", v.isValid());
    }

    @Test
    public void testValidateZeroAttributes_NonEmptyAttributes() {
        SimpleAttributes attrs = new SimpleAttributes().add("foo", "bar");
        PreconditionValidator v = newValidator(attrs);
        v.validateZeroAttributes();

        assertFalse("Validator must become invalid when attributes are present", v.isValid());
    }

    @Test
    public void testValidateClassAttribute_Missing() {
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE
        PreconditionValidator v = newValidator(attrs);
        v.validateClassAttribute();

        assertFalse("Missing class attribute should invalidate the validator", v.isValid());
    }

    @Test
    public void testValidateClassAttribute_Present() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add(Action.CLASS_ATTRIBUTE, "some.class.Name");
        PreconditionValidator v = newValidator(attrs);
        v.validateClassAttribute();

        assertTrue("Present non‑empty class attribute should keep validator valid", v.isValid());
    }

    @Test
    public void testValidateNameAttribute_Missing() {
        SimpleAttributes attrs = new SimpleAttributes();
        PreconditionValidator v = newValidator(attrs);
        v.validateNameAttribute();

        assertFalse("Missing name attribute should invalidate the validator", v.isValid());
    }

    @Test
    public void testValidateNameAttribute_Present() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add(Action.NAME_ATTRIBUTE, "myName");
        PreconditionValidator v = newValidator(attrs);
        v.validateNameAttribute();

        assertTrue("Present non‑empty name attribute should keep validator valid", v.isValid());
    }

    @Test
    public void testValidateValueAttribute_Missing() {
        SimpleAttributes attrs = new SimpleAttributes();
        PreconditionValidator v = newValidator(attrs);
        v.validateValueAttribute();

        assertFalse("Missing value attribute should invalidate the validator", v.isValid());
    }

    @Test
    public void testValidateValueAttribute_Present() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add(JoranConstants.VALUE_ATTR, "someValue");
        PreconditionValidator v = newValidator(attrs);
        v.validateValueAttribute();

        assertTrue("Present non‑empty value attribute should keep validator valid", v.isValid());
    }

    @Test
    public void testValidateRefAttribute_Missing() {
        SimpleAttributes attrs = new SimpleAttributes();
        PreconditionValidator v = newValidator(attrs);
        v.validateRefAttribute();

        assertFalse("Missing ref attribute should invalidate the validator", v.isValid());
    }

    @Test
    public void testValidateRefAttribute_Present() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add(JoranConstants.REF_ATTRIBUTE, "refId");
        PreconditionValidator v = newValidator(attrs);
        v.validateRefAttribute();

        assertTrue("Present non‑empty ref attribute should keep validator valid", v.isValid());
    }

    @Test
    public void testGeneric_EmptyValue() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add("custom", ""); // empty string should be treated as missing
        PreconditionValidator v = newValidator(attrs);
        v.generic("custom");

        assertFalse("Empty attribute value should invalidate the validator", v.isValid());
    }

    @Test
    public void testGeneric_NullValue() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add("custom", null); // null value should be treated as missing
        PreconditionValidator v = newValidator(attrs);
        v.generic("custom");

        assertFalse("Null attribute value should invalidate the validator", v.isValid());
    }

    @Test
    public void testGeneric_PresentValue() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add("custom", "present");
        PreconditionValidator v = newValidator(attrs);
        v.generic("custom");

        assertTrue("Non‑empty attribute value should keep validator valid", v.isValid());
    }

    @Test
    public void testIsValid_InitialState() {
        PreconditionValidator v = newValidator(new SimpleAttributes());
        assertTrue("Validator should be valid immediately after construction", v.isValid());
    }

    @Test
    public void testMethodChaining() {
        SimpleAttributes attrs = new SimpleAttributes()
                .add(Action.CLASS_ATTRIBUTE, "c")
                .add(Action.NAME_ATTRIBUTE, "n")
                .add(JoranConstants.VALUE_ATTR, "v")
                .add(JoranConstants.REF_ATTRIBUTE, "r");
        PreconditionValidator v = newValidator(attrs);

        // Chain several validations; each should return the same instance.
        PreconditionValidator chain = v.validateClassAttribute()
                                      .validateNameAttribute()
                                      .validateValueAttribute()
                                      .validateRefAttribute()
                                      .validateZeroAttributes(); // will be invalid because attrs not empty

        assertSame("All validation methods must return the original validator", v, chain);
        assertFalse("After the final validation (non‑empty attrs) validator must be invalid", v.isValid());
    }
}
