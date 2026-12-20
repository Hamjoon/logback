package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getOrigin()} implementation of
 * {@link CAI_WithLocatorSupport}. The test creates a concrete instance of the
 * abstract class via a Mockito partial mock, injects a {@code SaxEventInterpreter}
 * with a mocked {@code Locator}, and verifies that the returned string contains
 * the expected line/column information. It also verifies the fallback when the
 * locator is {@code null}.
 */
public class CAI_WithLocatorSupport_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a mock SaxEventInterpreter with a non‑null Locator
        // --------------------------------------------------------------------
        // The SaxEventInterpreter class is package‑private, so we obtain it via reflection.
        Class<?> interpreterClass = Class.forName("ch.qos.logback.core.joran.spi.SaxEventInterpreter");
        Object interpreterMock = Mockito.mock(interpreterClass);

        // Mock a Locator that returns known line/column numbers.
        Locator locatorMock = Mockito.mock(Locator.class);
        Mockito.when(locatorMock.getLineNumber()).thenReturn(42);
        Mockito.when(locatorMock.getColumnNumber()).thenReturn(7);

        // Inject the mock Locator into the interpreter (field name is "locator").
        Field locatorField = interpreterClass.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreterMock, locatorMock);

        // --------------------------------------------------------------------
        // 2. Create a partial mock of CAI_WithLocatorSupport that calls real methods.
        // --------------------------------------------------------------------
        CAI_WithLocatorSupport caiMock = Mockito.mock(CAI_WithLocatorSupport.class, Mockito.CALLS_REAL_METHODS);

        // The protected field "origin" lives in ContextAwareImpl (the superclass).
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);
        originField.set(caiMock, interpreterMock);

        // --------------------------------------------------------------------
        // 3. Invoke the protected getOrigin() via reflection and verify the result.
        // --------------------------------------------------------------------
        Method getOriginMethod = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);
        Object result = getOriginMethod.invoke(caiMock);
        String expected = interpreterClass.getName() + "@42:7";
        assertEquals("Origin string with locator should match", expected, result);

        // --------------------------------------------------------------------
        // 4. Repeat the test with a null locator to exercise the fallback path.
        // --------------------------------------------------------------------
        locatorField.set(interpreterMock, null); // make locator null

        Object resultNoLocator = getOriginMethod.invoke(caiMock);
        String expectedNoLocator = interpreterClass.getName() + "@NA:NA";
        assertEquals("Origin string without locator should use NA placeholders", expectedNoLocator, resultNoLocator);
    }
}
