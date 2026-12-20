package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link CAI_WithLocatorSupport#getOrigin()}.
 *
 * <p>The original test failed because {@code CAI_WithLocatorSupport} does not have a
 * no‑arg constructor – it requires a {@link Context} and a {@link SaxEventInterpreter}.
 * Moreover the test referenced {@code InterpretationContext} and {@code Attributes}
 * without importing them. This version supplies the required constructor arguments,
 * provides a minimal concrete subclass, and adds the missing imports.</p>
 */
public class CAI_WithLocatorSupport_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() throws Exception {
        // ----- arrange -----
        // mock Locator with known line/column numbers
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        Mockito.when(locator.getColumnNumber()).thenReturn(7);

        // mock SaxEventInterpreter and inject the mock locator via reflection
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, locator);

        // mock Context (required by the super‑class constructor)
        Context context = Mockito.mock(Context.class);

        // create a concrete instance of CAI_WithLocatorSupport (it is abstract)
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(context, interpreter) {
            // provide a no‑op implementation of the Action interface methods
            @Override
            public void begin(InterpretationContext ic, String name, Attributes attributes) {
                // no‑op
            }

            @Override
            public void end(InterpretationContext ic, String name) {
                // no‑op
            }
        };

        // inject the mocked interpreter as the origin used by the super implementation
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);
        originField.set(cai, interpreter);

        // ----- act & assert (locator present) -----
        Method getOriginMethod = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);
        Object resultWithLocator = getOriginMethod.invoke(cai);
        String expectedWithLocator = SaxEventInterpreter.class.getName() + "@42:7";
        assertEquals("Origin string should contain line/column numbers from the locator",
                expectedWithLocator, resultWithLocator);

        // ----- act & assert (locator absent) -----
        // set the locator field to null
        locatorField.set(interpreter, null);
        Object resultWithoutLocator = getOriginMethod.invoke(cai);
        String expectedWithoutLocator = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals("Origin string should fall back to NA when locator is null",
                expectedWithoutLocator, resultWithoutLocator);
    }
}
