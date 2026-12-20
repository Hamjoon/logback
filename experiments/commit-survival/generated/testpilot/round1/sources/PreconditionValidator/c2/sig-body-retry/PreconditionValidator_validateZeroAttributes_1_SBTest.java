package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_validateZeroAttributes_1_SBTest {

    @Test
    public void testValidateZeroAttributes() throws Exception {
        // --------------------------------------------------------------------
        // 1) attributes == null  -> should return the same instance,
        //    keep valid == true and must NOT call addError(...)
        // --------------------------------------------------------------------
        ContextAware contextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // create the validator with a null Attributes instance (as required by the ctor)
        PreconditionValidator validator = Mockito.spy(
                new PreconditionValidator(contextAware, ic, "myTag", null));

        // set fields via reflection (the ctor already set tag & intercon, but we keep it explicit)
        setField(validator, "attributes", null);
        setField(validator, "tag", "myTag");
        setField(validator, "intercon", ic);

        // invoke
        PreconditionValidator returned = validator.validateZeroAttributes();

        // assertions
        assertSame("validateZeroAttributes must return the same instance", validator, returned);
        // the 'valid' flag is package‑private; we access it via reflection as well
        boolean validFlag = (boolean) getField(validator, "valid");
        assertTrue("When attributes are null the validator must stay valid", validFlag);
        // no error should have been added
        Mockito.verify(validator, Mockito.never()).addError(Mockito.anyString());

        // --------------------------------------------------------------------
        // 2) attributes with non‑zero length -> should set valid == false
        //    and call addError with a message that contains the tag name
        // --------------------------------------------------------------------
        // reset the spy to clear previous interactions
        Mockito.reset(validator);

        // mock Attributes with length != 0
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(3);
        setField(validator, "attributes", attrs);
        setField(validator, "tag", "myTag");
        setField(validator, "intercon", ic);

        // invoke again
        returned = validator.validateZeroAttributes();

        // assertions
        assertSame("validateZeroAttributes must return the same instance", validator, returned);
        validFlag = (boolean) getField(validator, "valid");
        assertFalse("Validator must be marked invalid when attributes are present", validFlag);
        // verify that addError was called with a message containing the tag name
        Mockito.verify(validator, Mockito.times(1))
                .addError(Mockito.argThat(msg -> msg != null && msg.contains("myTag")));
    }

    // ------------------------------------------------------------------------
    // Helper methods to set / get private fields via reflection
    // ------------------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
