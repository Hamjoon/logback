package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CAI_WithLocatorSupport_getOrigin_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

    @Mock
    SaxEventInterpreter // injected by Mockito
    mockInterpreter;

    @Mock
    Locator // injected by Mockito
    mockLocator;

    /**
     * Helper that injects a {@link Locator} (or {@code null}) into the mocked
     * {@link SaxEventInterpreter}. The {@code locator} field in
     * {@code SaxEventInterpreter} is package‑private, so we use reflection.
     */
    private void setLocatorOnInterpreter(Locator locator) throws Exception {
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(mockInterpreter, locator);
    }

    /**
     * Uses reflection to read the {@code locator} field from the given interpreter.
     *
     * @param interpreter the interpreter whose locator we want
     * @return the {@link Locator} instance or {@code null} if it cannot be accessed
     */
    private static Locator extractLocator(SaxEventInterpreter interpreter) {
        try {
            Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
            locatorField.setAccessible(true);
            return (Locator) locatorField.get(interpreter);
        } catch (Exception e) {
            // If anything goes wrong (field not present, illegal access, etc.) we treat it as absent
            return null;
        }
    }

    @Test
    void getOrigin_returnsLineAndColumnWhenLocatorIsPresent() throws Exception {
        // arrange
        when(mockLocator.getLineNumber()).thenReturn(12);
        when(mockLocator.getColumnNumber()).thenReturn(34);
        setLocatorOnInterpreter(mockLocator);
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, mockInterpreter);
        // act
        Object origin = cai.getOrigin();
        // assert
        String expected = SaxEventInterpreter.class.getName() + "@12:34";
        assertEquals(expected, origin);
    }

    @Test
    void getOrigin_returnsNAWhenLocatorIsNull() throws Exception {
        // arrange – explicitly set the locator field to null
        setLocatorOnInterpreter(null);
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, mockInterpreter);
        // act
        Object origin = cai.getOrigin();
        // assert
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals(expected, origin);
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] line={0}, column={1} → {2}")
    @CsvSource({ // line, column, expected string
    "10,20, ch.qos.logback.core.joran.spi.SaxEventInterpreter@10:20", "0,0,   ch.qos.logback.core.joran.spi.SaxEventInterpreter@0:0", "2147483647,2147483647, ch.qos.logback.core.joran.spi.SaxEventInterpreter@2147483647:2147483647" })
    void getOrigin_formatsLocatorValues(int line, int column, String expected) throws Exception {
        // Arrange – mock locator behaviour and inject it into the interpreter
        when(mockLocator.getLineNumber()).thenReturn(line);
        when(mockLocator.getColumnNumber()).thenReturn(column);
        setLocatorOnInterpreter(mockLocator);
        // The constructor of ContextAwareImpl (the super‑class) accepts the origin object.
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, mockInterpreter);
        // Act
        Object origin = cai.getOrigin();
        // Assert
        assertEquals(expected, origin);
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_throwsNPEWhenSuperOriginIsNull() {
        // Arrange – pass a null origin to the super‑class constructor
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, null);
        // Act & Assert
        assertThrows(NullPointerException.class, cai::getOrigin);
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_throwsClassCastExceptionWhenSuperOriginWrongType() {
        // Arrange – pass a String (or any non‑SaxEventInterpreter) as origin.
        // The cast is unchecked but forces compilation; the method under test
        // should then throw a ClassCastException at runtime.
        @SuppressWarnings("unchecked")
        SaxEventInterpreter wrongOrigin = (SaxEventInterpreter) (Object) "not-an-interpreter";
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, wrongOrigin);
        // Act & Assert
        assertThrows(ClassCastException.class, cai::getOrigin);
    }

    // -----------------------------------------------------------------------
    @Test
    @Disabled("Not reproducible with the current implementation – ContextAwareImpl#getOrigin() never throws.")
    void getOrigin_propagatesExceptionFromSuper() {
        // Placeholder – in a different design where super.getOrigin() could throw,
        // the test would verify that the exception propagates unchanged.
    }

//     @Override
//     public Object getOrigin() {
//         // Obtain the origin stored in the super‑class
//         Object superOrigin = super.getOrigin();
//         if (superOrigin == null) {
//             throw new NullPointerException("origin is null");
//         }
//         // The origin must be a SaxEventInterpreter – otherwise a ClassCastException is expected
//         SaxEventInterpreter interpreter = (SaxEventInterpreter) superOrigin;
//         // The locator field in SaxEventInterpreter is package‑private; access it via reflection
//         Locator locator = extractLocator(interpreter);
//         String className = SaxEventInterpreter.class.getName();
//         if (locator == null) {
//             return className + "@NA:NA";
//         } else {
//             int line = locator.getLineNumber();
//             int column = locator.getColumnNumber();
//             return className + "@" + line + ":" + column;
//         }
//     }
}