package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_validateZeroAttributes_1_SBTest {

    /**
     * Tests {@link PreconditionValidator#validateZeroAttributes()} for the two
     * possible execution paths:
     * <ul>
     *   <li>when {@code attributes} is {@code null} – the validator must stay
     *       valid and must not log an error;</li>
     *   <li>when {@code attributes} contains at least one attribute – the
     *       validator must become invalid and must log an appropriate error
     *       message that contains the tag name and the line number.</li>
     * </ul>
     */
    @Test
    public void testValidateZeroAttributes() throws Exception {
        // -----------------------------------------------------------------
        // 1) attributes == null  →  no error, validator stays valid
        // -----------------------------------------------------------------
        PreconditionValidator validatorNoAttrs = new PreconditionValidator();
        setField(validatorNoAttrs, "tag", "myTag");
        setField(validatorNoAttrs, "attributes", null);
        // a dummy context – not used when attributes are null
        setField(validatorNoAttrs, "seic", Mockito.mock(SaxEventInterpretationContext.class));

        PreconditionValidator returned1 = validatorNoAttrs.validateZeroAttributes();

        // same instance must be returned
        assertSame("validateZeroAttributes should return the same validator", validatorNoAttrs, returned1);
        // validator must stay valid
        assertTrue("Validator should stay valid when attributes are null", (Boolean) getField(validatorNoAttrs, "valid"));
        // no error must have been logged – we verify that addError was never called
        PreconditionValidator spyNoAttrs = Mockito.spy(validatorNoAttrs);
        spyNoAttrs.validateZeroAttributes();
        Mockito.verify(spyNoAttrs, Mockito.never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // 2) attributes.getLength() != 0  →  error logged, validator invalid
        // -----------------------------------------------------------------
        PreconditionValidator validatorWithAttrs = Mockito.spy(new PreconditionValidator());

        // mock Attributes with a non‑zero length
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(3);
        setField(validatorWithAttrs, "attributes", attrs);
        setField(validatorWithAttrs, "tag", "myTag");

        // mock SaxEventInterpretationContext to return a deterministic line number
        SaxEventInterpretationContext seic = Mockito.mock(SaxEventInterpretationContext.class);
        // the real Action.getLineNumber() calls seic.getLineNumber()
        Mockito.when(seic.getLineNumber()).thenReturn(42);
        setField(validatorWithAttrs, "seic", seic);

        PreconditionValidator returned2 = validatorWithAttrs.validateZeroAttributes();

        // same instance must be returned
        assertSame("validateZeroAttributes should return the same validator", validatorWithAttrs, returned2);
        // validator must be marked as invalid
        assertFalse("Validator should be invalid when attributes are present",
                (Boolean) getField(validatorWithAttrs, "valid"));

        // verify that an error containing the tag and line number was added
        Mockito.verify(validatorWithAttrs).addError(
                Mockito.matches("Element \\[myTag\\] should have no attributes, near line 42"));
    }

    // -----------------------------------------------------------------
    // Reflection helpers – they allow us to set/get package‑private or
    // protected fields of PreconditionValidator without depending on its
    // exact visibility modifiers.
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
