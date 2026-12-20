package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class BoldMagentaCompositeConverterTest {

    private BoldMagentaCompositeConverter<Object> converter;
    private Object event;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        converter = new BoldMagentaCompositeConverter<>();
        event = new Object(); // simple dummy event
    }

    /**
     * 1. Verify that the protected method getForegroundColorCode()
     *    returns the expected ANSI sequence (BOLD + MAGENTA_FG).
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Use reflection to invoke the protected method
        java.lang.reflect.Method method = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, event);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * 2. Basic functional test: with a child converter that returns a known string,
     *    the convert() method must embed the child output between the ANSI codes.
     */
    @Test
    public void testConvertWithChildConverter() {
        @SuppressWarnings("unchecked")
        Converter<Object> child = mock(Converter.class);
        when(child.convert(event)).thenReturn("CHILD_OUTPUT");

        converter.setChildConverter(child);
        String result = converter.convert(event);

        // The result should contain the ANSI prefix, the child output and the reset code (if any)
        assertThat(result, allOf(
                containsString(ANSIConstants.BOLD),
                containsString(ANSIConstants.MAGENTA_FG),
                containsString("CHILD_OUTPUT")
        ));
    }

    /**
     * 3. Edge case: no child converter is set.
     *    The implementation of CompositeConverter returns null when child is absent.
     *    We assert that convert() returns null (or at least does not throw).
     */
    @Test
    public void testConvertWithoutChildConverter() {
        converter.setChildConverter(null);
        String result = converter.convert(event);
        assertNull(result);
    }

    /**
     * 4. Edge case: null event passed to convert().
     *    The method should handle it gracefully (return null or a string containing only the ANSI codes).
     */
    @Test
    public void testConvertWithNullEvent() {
        @SuppressWarnings("unchecked")
        Converter<Object> child = mock(Converter.class);
        when(child.convert(null)).thenReturn("NULL_EVENT_OUTPUT");
        converter.setChildConverter(child);

        String result = converter.convert(null);
        assertThat(result, allOf(
                containsString(ANSIConstants.BOLD),
                containsString(ANSIConstants.MAGENTA_FG),
                containsString("NULL_EVENT_OUTPUT")
        ));
    }

    /**
     * 5. Verify lifecycle methods start(), stop() and isStarted().
     */
    @Test
    public void testLifecycle() {
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * 6. Option handling: setting a null option list and retrieving first option.
     */
    @Test
    public void testOptionHandlingWithNullList() {
        converter.setOptionList(null);
        assertNull(converter.getFirstOption());
    }

    /**
     * 7. Option handling: setting a non‑empty option list.
     */
    @Test
    public void testOptionHandlingWithValues() {
        List<String> opts = Collections.singletonList("opt1");
        converter.setOptionList(opts);
        assertEquals("opt1", converter.getFirstOption());
    }

    /**
     * 8. Context handling: set and get a mock Context.
     */
    @Test
    public void testContextHandling() {
        Context mockContext = mock(Context.class);
        converter.setContext(mockContext);
        assertSame(mockContext, converter.getContext());
    }

    /**
     * 9. Verify that status/info/warn/error adding methods do not throw
     *    when the internal context is null.
     */
    @Test
    public void testStatusAndLoggingMethodsWhenContextIsNull() {
        // Ensure context is null
        converter.setContext(null);

        // These calls should not throw NullPointerException
        converter.addInfo("info message");
        converter.addInfo("info with throwable", new RuntimeException());
        converter.addWarn("warn message");
        converter.addWarn("warn with throwable", new IllegalStateException());
        converter.addError("error message");
        converter.addError("error with throwable", new Exception());

        // Adding a Status object
        Status mockStatus = mock(Status.class);
        converter.addStatus(mockStatus);
    }

    /**
     * 10. FormattingInfo getter/setter round‑trip.
     */
    @Test
    public void testFormattingInfoAccessors() {
        FormatInfo fmt = new FormatInfo(1, 10, true);
        converter.setFormattingInfo(fmt);
        assertSame(fmt, converter.getFormattingInfo());
    }

    /**
     * 11. Write method should append the converted string to the supplied StringBuilder.
     */
    @Test
    public void testWriteAppendsConvertedString() {
        @SuppressWarnings("unchecked")
        Converter<Object> child = mock(Converter.class);
        when(child.convert(event)).thenReturn("WRITE_CHILD");
        converter.setChildConverter(child);

        StringBuilder sb = new StringBuilder();
        converter.write(sb, event);
        String output = sb.toString();

        assertThat(output, allOf(
                containsString(ANSIConstants.BOLD),
                containsString(ANSIConstants.MAGENTA_FG),
                containsString("WRITE_CHILD")
        ));
    }

    /**
     * 12. Child converter getter/setter round‑trip.
     */
    @Test
    public void testChildConverterAccessors() {
        @SuppressWarnings("unchecked")
        Converter<Object> child = mock(Converter.class);
        converter.setChildConverter(child);
        assertSame(child, converter.getChildConverter());
    }

    /**
     * 13. toString() should return a non‑null, non‑empty representation.
     */
    @Test
    public void testToStringNotEmpty() {
        String s = converter.toString();
        assertNotNull(s);
        assertFalse(s.trim().isEmpty());
    }

    /**
     * 14. Ensure that calling setOptionList with an immutable list does not break.
     */
    @Test
    public void testSetOptionListImmutable() {
        List<String> immutable = Collections.singletonList("immutable");
        converter.setOptionList(immutable);
        assertEquals("immutable", converter.getFirstOption());
    }

    /**
     * 15. Verify that passing a null child to setChildConverter does not cause
     *     later convert() to throw an exception (already covered in testConvertWithoutChildConverter).
     */
    @Test
    public void testSetChildConverterNullDoesNotThrowLater() {
        converter.setChildConverter(null);
        // No exception expected
        assertNull(converter.convert(event));
    }
}
