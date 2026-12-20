package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
        // Build a real SaxEventInterpreter – its constructor needs a few collaborators.
        List<SaxEvent> emptyEvents = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, emptyEvents);
        // The CAI_WithLocatorSupport instance under test (origin = interpreter).
        cai = new CAI_WithLocatorSupport(mockContext, interpreter);
    }

    @Test
    @DisplayName("getOrigin() returns locator information when locator is present")
    void testGetOriginWithLocator() throws Exception {
        // Arrange – inject a mock Locator with known line/column numbers.
        when(mockLocator.getLineNumber()).thenReturn(10);
        when(mockLocator.getColumnNumber()).thenReturn(20);
        // SaxEventInterpreter stores the locator in a package‑private field named 'locator'.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, mockLocator);
        // Act
        Object origin = cai.getOrigin();
        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@10:20";
        assertEquals(expected, origin);
    }

    @Test
    @DisplayName("getOrigin() returns NA when locator is absent")
    void testGetOriginWithoutLocator() throws Exception {
        // Arrange – ensure the locator field is null.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, null);
        // Act
        Object origin = cai.getOrigin();
        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals(expected, origin);
    }

    /**
     * Verifies that when the underlying {@link SaxEventInterpreter} holds a non‑null
     * {@link Locator}, {@code getOrigin()} returns the fully‑qualified interpreter
     * class name followed by “@line:column”.
     *
     * Two variations are exercised:
     *   1. Normal values (10,20)
     *   2. Zero values (0,0) – the method does not treat zero specially.
     */
    @ParameterizedTest(name = "[{index}] line={0}, column={1} → expected={2}")
    @CsvSource({ "10,20,ch.qos.logback.core.joran.spi.SaxEventInterpreter@10:20", "0,0,ch.qos.logback.core.joran.spi.SaxEventInterpreter@0:0" })
    void testGetOrigin_WithLocator_NonNull(int line, int column, String expected) throws Exception {
        // Arrange – stub the mock Locator.
        when(mockLocator.getLineNumber()).thenReturn(line);
        when(mockLocator.getColumnNumber()).thenReturn(column);
        // Inject the mock Locator into the interpreter (package‑private field).
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, mockLocator);
        // Act
        Object origin = cai.getOrigin();
        // Assert
        assertEquals(expected, origin);
    }

    /**
     * When the interpreter's locator field is {@code null}, the method must return
     * “SaxEventInterpreter@NA:NA”.
     */
    @Test
    @DisplayName("getOrigin() returns NA when locator is absent")
    void testGetOrigin_WithLocator_Null() throws Exception {
        // Ensure the locator field is null.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, null);
        // Act
        Object origin = cai.getOrigin();
        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals(expected, origin);
    }

    /**
     * If the {@code super.getOrigin()} value is not a {@link SaxEventInterpreter},
     * the cast inside {@code getOrigin()} throws a {@link ClassCastException}.
     */
    @Test
    @DisplayName("getOrigin() throws ClassCastException when super origin is not SaxEventInterpreter")
    void testGetOrigin_SuperOrigin_NotSaxEventInterpreter()throws Exception {
        // Build a CAI_WithLocatorSupport with a valid interpreter first.
        CAI_WithLocatorSupport caiWithWrongOrigin = new CAI_WithLocatorSupport(mockContext, interpreter);
        // Replace the protected 'origin' field (declared in ContextAwareImpl) with a plain Object.
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);
        originField.set(caiWithWrongOrigin, new Object());
        // Act & Assert
        assertThrows(ClassCastException.class, caiWithWrongOrigin::getOrigin);
    }

    /**
     * Negative line/column numbers are concatenated verbatim.
     */
    @Test
    @DisplayName("getOrigin() handles negative line/column numbers")
    void testGetOrigin_WithLocator_NegativeValues() throws Exception {
        when(mockLocator.getLineNumber()).thenReturn(-5);
        when(mockLocator.getColumnNumber()).thenReturn(-12);
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, mockLocator);
        Object origin = cai.getOrigin();
        String expected = SaxEventInterpreter.class.getName() + "@-5:-12";
        assertEquals(expected, origin);
    }

    /**
     * Verify that the method works with the maximum {@code int} values.
     */
    @Test
    @DisplayName("getOrigin() handles Integer.MAX_VALUE for line/column")
    void testGetOrigin_WithLocator_MaxIntValues() throws Exception {
        int max = Integer.MAX_VALUE;
        when(mockLocator.getLineNumber()).thenReturn(max);
        when(mockLocator.getColumnNumber()).thenReturn(max);
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(interpreter, mockLocator);
        Object origin = cai.getOrigin();
        String expected = SaxEventInterpreter.class.getName() + "@" + max + ":" + max;
        assertEquals(expected, origin);
    }

    /**
     * When {@code super.getOrigin()} returns {@code null}, the subsequent
     * dereference of {@code i.locator} triggers a {@link NullPointerException}.
     */
    @Test
    @DisplayName("getOrigin() throws NullPointerException when super origin is null")
    void testGetOrigin_SuperOrigin_Null() {
        // Pass null as the origin to the superclass constructor.
        CAI_WithLocatorSupport caiWithNullOrigin = new CAI_WithLocatorSupport(mockContext, null);
        // Act & Assert
        assertThrows(NullPointerException.class, caiWithNullOrigin::getOrigin);
    }
}