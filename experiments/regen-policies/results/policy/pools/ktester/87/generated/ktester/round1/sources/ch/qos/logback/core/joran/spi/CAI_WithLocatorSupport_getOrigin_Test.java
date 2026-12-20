package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;

@ExtendWith(MockitoExtension.class)
class CAI_WithLocatorSupport_getOrigin_Test {

    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockElementPath;

    @Mock
    Locator mockLocator;

    private SaxEventInterpreter interpreter;

    private CAI_WithLocatorSupport cai;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a real SaxEventInterpreter with mocked collaborators.
        // An empty list of SaxEvent is sufficient for the test.
        List<SaxEvent> emptyEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, emptyEvents);
        // The interpreter's `locator` field is package‑private, so we can set it via reflection.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        // default – will be overridden in individual tests
        locatorField.set(interpreter, null);
        // Instantiate the class under test with the same interpreter.
        cai = new CAI_WithLocatorSupport(mockContext, interpreter);
    }

    @Test
    void getOrigin_whenLocatorIsPresent_returnsLineAndColumnInfo() throws Exception {
        // Arrange – configure the mock Locator.
        Assertions.assertNotNull(mockLocator);
        when(mockLocator.getLineNumber()).thenReturn(12);
        when(mockLocator.getColumnNumber()).thenReturn(34);
        // Inject the mock locator into the interpreter.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, mockLocator);
        // Act
        Object origin = cai.getOrigin();
        // Assert – the format is "fullClassName@line:column"
        String expected = SaxEventInterpreter.class.getName() + "@12:34";
        assertEquals(expected, origin);
    }

    @Test
    void getOrigin_whenLocatorIsNull_returnsNAString() {
        // The interpreter's locator field is already null from @BeforeEach.
        // Act
        Object origin = cai.getOrigin();
        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals(expected, origin);
    }

    /**
     * Parameterized test covering locator present with different line/column values.
     *
     * @param line     the line number reported by the mock Locator
     * @param column   the column number reported by the mock Locator
     * @param expected the expected string returned by {@code getOrigin()}
     */
    @ParameterizedTest(name = "line={0}, column={1} → expected=\"{2}\"")
    @CsvSource({ // Positive values – typical case
    "10,20,ch.qos.logback.core.joran.spi.SaxEventInterpreter@10:20", // Zero values – edge case
    "0,0,ch.qos.logback.core.joran.spi.SaxEventInterpreter@0:0", // Negative values – edge case
    "-5,-12,ch.qos.logback.core.joran.spi.SaxEventInterpreter@-5:-12" })
    void getOrigin_whenLocatorIsPresent_returnsFormattedString(int line, int column, String expected) throws Exception {
        // Arrange – configure the mock Locator.
        when(mockLocator.getLineNumber()).thenReturn(line);
        when(mockLocator.getColumnNumber()).thenReturn(column);
        // Inject the mock locator into the interpreter via reflection.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, mockLocator);
        // Act
        Object origin = cai.getOrigin();
        // Assert – format must be "fullClassName@line:column".
        assertEquals(expected, origin);
    }

    @Test
    void getOrigin_whenSuperOriginIsNull_throwsNullPointerException() throws Exception {
        // Force ContextAwareImpl's private 'origin' field to null.
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);
        // super.getOrigin() will now return null
        originField.set(cai, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> cai.getOrigin(), "Expected NullPointerException when super.getOrigin() returns null");
    }

    @Test
    void getOrigin_whenSuperOriginWrongType_throwsClassCastException() throws Exception {
        // Set the 'origin' field to an object that is NOT a SaxEventInterpreter.
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);
        // wrong type
        originField.set(cai, new Object());
        // Act & Assert
        assertThrows(ClassCastException.class, () -> cai.getOrigin(), "Expected ClassCastException when super.getOrigin() is of the wrong type");
    }
}