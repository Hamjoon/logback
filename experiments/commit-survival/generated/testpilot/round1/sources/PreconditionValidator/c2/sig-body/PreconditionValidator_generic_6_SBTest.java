package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_generic_6_SBTest {

    @Test
    public void testGeneric() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SAX attributes – return null for the requested attribute
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("myAttr")).thenReturn(null);

        // mock the interpretation context and its locator (line number = 42)
        Locator locator = mock(Locator.class);
        when(locator.getLineNumber()).thenReturn(42);
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        when(ic.getLocator()).thenReturn(locator);

        // create the validator and inject the mocked fields via reflection
        PreconditionValidator validator = new PreconditionValidator();

        // tag used in the error message
        setField(validator, "tag", "myTag");
        setField(validator, "attributes", attributes);
        setField(validator, "intercon", ic); // field name used in the source snippet

        // spy the validator so we can verify the call to addError
        PreconditionValidator spy = Mockito.spy(validator);

        // ----- act -----------------------------------------------------------
        spy.generic("myAttr");

        // ----- assert --------------------------------------------------------
        // verify that addError was called with the expected message
        verify(spy).addError(argThat(msg ->
                msg.contains("Missing attribute [myAttr]") &&
                msg.contains("element [myTag]") &&
                msg.contains("line 42")
        ));

        // the validator must be marked as invalid
        Boolean valid = (Boolean) getField(spy, "valid");
        assertFalse("Validator should be invalid when attribute is missing", valid);
    }

    // -----------------------------------------------------------------------
    // Helper methods to set / get private/protected fields via reflection
    // -----------------------------------------------------------------------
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
        throw new NoSuchFieldException(name);
    }
}
