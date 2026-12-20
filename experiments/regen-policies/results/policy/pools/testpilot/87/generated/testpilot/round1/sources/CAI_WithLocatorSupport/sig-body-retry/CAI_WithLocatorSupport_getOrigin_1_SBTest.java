package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CAI_WithLocatorSupport_getOrigin_1_SBTest {

    @Test
    public void testGetOrigin() throws Exception {
        // ----- prepare a mock Locator -----
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(20);

        // ----- prepare a mock SaxEventInterpreter and inject the mock Locator -----
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        // SaxEventInterpreter has a package‑private field named "locator"
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(mockInterpreter, mockLocator);

        // ----- prepare a mock Context (required by the constructor) -----
        Context mockContext = Mockito.mock(Context.class);

        // ----- create a CAI_WithLocatorSupport instance using the required constructor -----
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, mockInterpreter);

        // The protected field "origin" lives in ContextAwareBase (the superclass of ContextAwareImpl)
        Field originField = ContextAwareImpl.class.getSuperclass().getDeclaredField("origin");
        originField.setAccessible(true);
        // Ensure the origin field points to our mock interpreter (the constructor may already do this,
        // but setting it explicitly makes the test robust)
        originField.set(cai, mockInterpreter);

        // ----- invoke the protected getOrigin() via reflection -----
        Method getOriginMethod = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);
        Object resultWithLocator = getOriginMethod.invoke(cai);
        String expectedWithLocator = SaxEventInterpreter.class.getName() + "@10:20";
        assertEquals("Origin string should contain line/column numbers when locator is present",
                expectedWithLocator, resultWithLocator);

        // ----- now test the case where the locator is null -----
        locatorField.set(mockInterpreter, null);
        Object resultWithoutLocator = getOriginMethod.invoke(cai);
        String expectedWithoutLocator = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals("Origin string should fall back to NA when locator is absent",
                expectedWithoutLocator, resultWithoutLocator);
    }
}
