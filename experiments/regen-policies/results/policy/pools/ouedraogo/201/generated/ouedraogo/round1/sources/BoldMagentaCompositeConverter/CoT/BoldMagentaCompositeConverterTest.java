package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldMagentaCompositeConverterTest {

    private BoldMagentaCompositeConverter<String> converter;

    /** Simple concrete Converter used as a child for the composite converter. */
    private static class SimpleStringConverter extends Converter<String> {
        private final String result;

        SimpleStringConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    @Before
    public void setUp() {
        converter = new BoldMagentaCompositeConverter<>();
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(Object event) throws Exception {
        Method m = BoldMagentaCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    // ------------------------------------------------------------------------
    // 1.  Public method signatures (extracted from the class hierarchy)
    // ------------------------------------------------------------------------
    // public String convert(E event)
    // public Converter<E> getChildConverter()
    // public void setChildConverter(Converter<E> child)
    // public String toString()
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // public void setOptionList(List<String> optionList)
    // public String getFirstOption()
    // public void setContext(Context context)
    // public Context getContext()
    // public void addStatus(Status status)
    // public void addInfo(String msg)
    // public void addInfo(String msg, Throwable ex)
    // public void addWarn(String msg)
    // public void addWarn(String msg, Throwable ex)
    // public void addError(String msg)
    // public void addError(String msg, Throwable ex)
    // public FormatInfo getFormattingInfo()
    // public void setFormattingInfo(FormatInfo formattingInfo)
    // public void write(StringBuilder buf, E event)

    // ------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCode_returnsBoldMagenta() throws Exception {
        String code = invokeGetForegroundColorCode("anyEvent");
        assertNotNull("Color code must not be null", code);
        assertEquals("Color code must be BOLD + MAGENTA_FG",
                ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    @Test
    public void testGetForegroundColorCode_withNullEvent() throws Exception {
        String code = invokeGetForegroundColorCode(null);
        assertEquals("Even with a null event the same code should be returned",
                ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutputWithColorCode() {
        // Arrange
        SimpleStringConverter child = new SimpleStringConverter("payload");
        converter.setChildConverter(child);

        // Act
        String result = converter.convert("ignoredEvent");

        // Assert
        assertNotNull("Result must not be null", result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
        assertThat(result, endsWith("payload"));
        // The result should contain exactly one occurrence of the payload
        assertEquals(1, result.split("payload", -1).length - 1);
    }

    @Test
    public void testConvert_withNullChild_returnsNull() {
        // No child converter is set
        String result = converter.convert("event");
        assertNull("When child converter is null, convert should return null", result);
    }

    // ------------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testConvert_childReturnsNull() {
        // Child converter returns null – the composite should still prepend the ANSI code
        SimpleStringConverter child = new SimpleStringConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert("event");
        assertNotNull("Result should not be null even if child returns null", result);
        assertEquals("Result should be only the color code when child output is null",
                ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, result);
    }

    @Test
    public void testLifecycle_startStop_isStarted() {
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    @Test
    public void testOptionList_handlingEmptyAndNull() {
        // Setting an empty option list
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when list is empty", converter.getFirstOption());

        // Setting a null option list should be tolerated (no NPE)
        converter.setOptionList(null);
        assertNull("First option should be null when option list is null", converter.getFirstOption());
    }

    @Test
    public void testContextAware_methods_doNotThrow() {
        // Use a dummy Context implementation (could be null – the contract permits it)
        Context dummyContext = null;
        // These methods are void and should not throw any exception
        converter.setContext(dummyContext);
        assertNull("Context should be null after setting null", converter.getContext());

        // Status, Info, Warn, Error – we just call them to ensure no unexpected RuntimeException
        converter.addInfo("info message");
        converter.addInfo("info with throwable", new RuntimeException("test"));
        converter.addWarn("warn message");
        converter.addWarn("warn with throwable", new IllegalStateException("test"));
        converter.addError("error message");
        converter.addError("error with throwable", new AssertionError("test"));
        converter.addStatus(null); // allowed to pass null per the interface contract
    }

    // ------------------------------------------------------------------------
    // 4.  toString() sanity check (inherited from CompositeConverter)
    // ------------------------------------------------------------------------

    @Test
    public void testToString_containsClassName() {
        String s = converter.toString();
        assertNotNull("toString must not return null", s);
        assertThat(s, containsString(BoldMagentaCompositeConverter.class.getSimpleName()));
    }
}
