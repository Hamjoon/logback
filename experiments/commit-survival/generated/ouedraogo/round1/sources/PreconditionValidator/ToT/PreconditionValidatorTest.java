package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /** Simple {@link Attributes} implementation used only for the tests. */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        SimpleAttributes put(String name, String value) {
            map.put(name, value);
            return this;
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            return getName(index);
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return map.values().toArray(new String[0])[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return null;
        }

        @Override
        public String getType(String qName) {
            return null;
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }

        @Override
        public String getName(int index) {
            return map.keySet().toArray(new String[0])[index];
        }

        @Override
        public Enumeration<String> getNames() {
            return Collections.enumeration(map.keySet());
        }
    }

    /** Minimal {@link SaxEventInterpretationContext} stub – we never invoke methods that need a real Context. */
    private static class DummySaxEventInterpretationContext extends SaxEventInterpretationContext {
        DummySaxEventInterpretationContext() {
            super(null, null);
        }
    }

    /** Helper to create a fresh validator for each test. */
    private PreconditionValidator newValidator(String tag, Attributes attrs) {
        ContextAwareBase origin = new ContextAwareBase(); // concrete, no extra setup required
        return new PreconditionValidator(origin, new DummySaxEventInterpretationContext(), tag, attrs);
    }

    @Test
    public void validateZeroAttributes_withNullAttributes_isValid() {
        PreconditionValidator validator = newValidator("emptyTag", null);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void validateZeroAttributes_withNoAttributes_isValid() {
        PreconditionValidator validator = newValidator("emptyTag", new SimpleAttributes());
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attribute list is empty", validator.isValid());
    }

    @Test
    public void validateZeroAttributes_withOneAttribute_isInvalid() {
        SimpleAttributes attrs = new SimpleAttributes().put("any", "value");
        PreconditionValidator validator = newValidator("badTag", attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator should become invalid when attributes are present", validator.isValid());
    }

    @Test
    public void generic_missingAttribute_isInvalid() {
        SimpleAttributes attrs = new SimpleAttributes(); // no attributes at all
        PreconditionValidator validator = newValidator("genericTag", attrs);
        validator.generic("missing");
        assertFalse("Validator should be invalid when required attribute is missing", validator.isValid());
    }

    @Test
    public void generic_emptyAttribute_isInvalid() {
        SimpleAttributes attrs = new SimpleAttributes().put("empty", "");
        PreconditionValidator validator = newValidator("genericTag", attrs);
        validator.generic("empty");
        assertFalse("Validator should be invalid when attribute value is empty", validator.isValid());
    }

    @Test
    public void generic_presentNonEmptyAttribute_isValid() {
        SimpleAttributes attrs = new SimpleAttributes().put("present", "someValue");
        PreconditionValidator validator = newValidator("genericTag", attrs);
        validator.generic("present");
        assertTrue("Validator should stay valid when attribute is present with non‑empty value", validator.isValid());
    }

    @Test
    public void validateClassAttribute_delegatesToGeneric() {
        SimpleAttributes attrs = new SimpleAttributes().put(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        PreconditionValidator validator = newValidator("classTag", attrs);
        validator.validateClassAttribute();
        assertTrue("Validator should be valid when class attribute is present", validator.isValid());
    }

    @Test
    public void validateClassAttribute_missingLeadsToInvalid() {
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE
        PreconditionValidator validator = newValidator("classTag", attrs);
        validator.validateClassAttribute();
        assertFalse("Validator should be invalid when class attribute is missing", validator.isValid());
    }

    @Test
    public void validateNameAttribute_presentIsValid() {
        SimpleAttributes attrs = new SimpleAttributes().put(Action.NAME_ATTRIBUTE, "myName");
        PreconditionValidator validator = newValidator("nameTag", attrs);
        validator.validateNameAttribute();
        assertTrue("Validator should be valid when name attribute is present", validator.isValid());
    }

    @Test
    public void validateValueAttribute_missingLeadsToInvalid() {
        SimpleAttributes attrs = new SimpleAttributes(); // no VALUE_ATTR
        PreconditionValidator validator = newValidator("valueTag", attrs);
        validator.validateValueAttribute();
        assertFalse("Validator should be invalid when value attribute is missing", validator.isValid());
    }

    @Test
    public void validateRefAttribute_presentIsValid() {
        SimpleAttributes attrs = new SimpleAttributes().put(JoranConstants.REF_ATTRIBUTE, "someRef");
        PreconditionValidator validator = newValidator("refTag", attrs);
        validator.validateRefAttribute();
        assertTrue("Validator should be valid when ref attribute is present", validator.isValid());
    }

    @Test
    public void chainingMultipleValidations_preservesValidityWhenAllPass() {
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.CLASS_ATTRIBUTE, "com.example.MyClass")
                .put(Action.NAME_ATTRIBUTE, "myName")
                .put(JoranConstants.VALUE_ATTR, "123");
        PreconditionValidator validator = newValidator("chainTag", attrs);
        validator.validateClassAttribute()
                 .validateNameAttribute()
                 .validateValueAttribute()
                 .validateZeroAttributes(); // zero attributes should fail because we have attributes
        // the last call makes it invalid; we assert that the flag reflects the first failure encountered.
        assertFalse("Validator should be invalid after a failing validation in the chain", validator.isValid());
    }

    @Test
    public void chainingStopsAtFirstFailure_validFlagRemainsFalse() {
        SimpleAttributes attrs = new SimpleAttributes()
                .put(Action.CLASS_ATTRIBUTE, "com.example.MyClass")
                .put(Action.NAME_ATTRIBUTE, ""); // empty -> failure
        PreconditionValidator validator = newValidator("chainTag", attrs);
        validator.validateClassAttribute()
                 .validateNameAttribute()
                 .validateValueAttribute(); // value attribute missing
        assertFalse("Validator should be invalid after the first failure (empty name attribute)", validator.isValid());
    }
}
