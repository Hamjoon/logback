package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getOrigin()} method of {@link CAI_WithLocatorSupport}.
 * The test creates a {@code CAI_WithLocatorSupport} instance, injects a mocked
 * {@code SaxEventInterpreter} (the object returned by the superclass implementation)
 * and verifies the string that is built from the {@code Locator} information.
 */
public class CAI_WithLocatorSupport_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a CAI_WithLocatorSupport instance (it is abstract, so we
        //    create an anonymous concrete subclass).
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, null) {
            // no additional behaviour – just a concrete instance
        };

        // --------------------------------------------------------------------
        // 2. Obtain the private "interpreter" field defined in CAI_WithLocatorSupport.
        //    This field is what the getOrigin() implementation uses.
        // --------------------------------------------------------------------
        Field interpreterField = CAI_WithLocatorSupport.class.getDeclaredField("interpreter");
        interpreterField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Load the SaxEventInterpreter class and create a mock of it.
        // --------------------------------------------------------------------
        Class<?> seiClass = Class.forName("ch.qos.logback.core.joran.spi.SaxEventInterpreter");
        Object seiMock = Mockito.mock(seiClass);

        // --------------------------------------------------------------------
        // 4. Access the (package‑private) "locator" field inside SaxEventInterpreter.
        // --------------------------------------------------------------------
        Field locatorField = seiClass.getDeclaredField("locator");
        locatorField.setAccessible(true);

        // --------------------------------------------------------------------
        // 5. First scenario – a non‑null Locator.
        // --------------------------------------------------------------------
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(20);
        locatorField.set(seiMock, mockLocator);          // inject locator
        interpreterField.set(cai, seiMock);              // inject interpreter

        // Invoke the protected method via reflection.
        Method getOriginMethod = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);
        Object resultWithLocator = getOriginMethod.invoke(cai);

        String expectedWithLocator = seiClass.getName() + "@10:20";
        assertEquals("Origin string should contain line/column numbers",
                expectedWithLocator, resultWithLocator);

        // --------------------------------------------------------------------
        // 6. Second scenario – a null Locator.
        // --------------------------------------------------------------------
        locatorField.set(seiMock, null);                 // remove locator
        interpreterField.set(cai, seiMock);              // re‑inject interpreter (same instance)

        Object resultWithoutLocator = getOriginMethod.invoke(cai);
        String expectedWithoutLocator = seiClass.getName() + "@NA:NA";
        assertEquals("Origin string should fall back to NA when locator is null",
                expectedWithoutLocator, resultWithoutLocator);
    }
}
