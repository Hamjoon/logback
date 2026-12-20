package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import org.xml.sax.Locator;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;

public class CAI_WithLocatorSupportTest {

    /**
     * Helper method to invoke the protected {@code getOrigin()} method of
     * {@link CAI_WithLocatorSupport} via reflection.
     */
    private String invokeGetOrigin(CAI_WithLocatorSupport cai) throws Exception {
        Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        Object result = m.invoke(cai);
        return result != null ? result.toString() : null;
    }

    @Test
    public void testGetOrigin_WithLocator() throws Exception {
        // Arrange – create a simple Locator implementation
        Locator locator = new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return 42; }
            @Override public int getColumnNumber() { return 7; }
        };

        // SaxEventInterpreter can be constructed with null dependencies because
        // CAI_WithLocatorSupport only uses the interpreter's {@code locator} field.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                null,               // Context – not needed for this test
                null,               // RuleStore – not needed
                null,               // ElementPath – not needed
                Collections.emptyList() // empty event list
        );

        // Set the locator on the interpreter (the class under test reads this field)
        interpreter.setDocumentLocator(locator);

        // Create the CAI_WithLocatorSupport instance
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(null, interpreter);

        // Act – invoke the protected getOrigin()
        String origin = invokeGetOrigin(cai);

        // Assert – should contain class name and the line/column numbers
        String expectedPrefix = SaxEventInterpreter.class.getName() + "@";
        assertTrue("Origin should start with class name prefix", origin.startsWith(expectedPrefix));
        assertTrue("Origin should contain line and column numbers", origin.endsWith("42:7"));
    }

    @Test
    public void testGetOrigin_WithoutLocator() throws Exception {
        // Arrange – interpreter without a locator (default is null)
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                null,
                null,
                null,
                Collections.emptyList()
        );

        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(null, interpreter);

        // Act
        String origin = invokeGetOrigin(cai);

        // Assert – when locator is null the method must return NA:NA
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals("Origin should indicate missing locator", expected, origin);
    }
}
