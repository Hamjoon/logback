package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Comprehensive JUnit‑4 test suite for {@link GreenCompositeConverter}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>Extraction of all public methods inherited by {@code GreenCompositeConverter}.</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case and exception‑handling tests (null child, null event, option list handling, etc.).</li>
 *   <li>Verification that the protected {@code getForegroundColorCode} method always returns
 *       {@link ANSIConstants#GREEN_FG}.</li>
 * </ul>
 *
 * <p>Only concrete classes provided by the library (or simple test‑only subclasses) are used;
 * no mocking frameworks are employed, respecting the constraints of the assignment.</p>
 */
public class GreenCompositeConverterTest {

    /** Simple concrete {@link Converter} that always returns a predefined string. */
    private static class FixedStringConverter<E> extends Converter<E> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    private GreenCompositeConverter<Object> converter;
    private FixedStringConverter<Object> child;

    @Before
    public void setUp() {
        converter = new GreenCompositeConverter<>();
        child = new FixedStringConverter<>("payload");
        converter.setChildConverter(child);
    }

    // -----------------------------------------------------------------------
    // 1. Public method list (extracted from the inheritance hierarchy)
    // -----------------------------------------------------------------------
    // public String convert(E event)
    // public void setChildConverter(Converter<E> child)
    // public Converter<E> getChildConverter()
    // public String toString()
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // public void setOptionList(List<String> optionList)
    // public String getFirstOption()
    // public List<String> getOptionList()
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

    // -----------------------------------------------------------------------
    // 2. Basic functional tests for each public method
    // -----------------------------------------------------------------------

    @Test
    public void testConvertAddsGreenForegroundCode() {
        String result = converter.convert(new Object());
        assertNotNull("convert() must never return null", result);
        // The concrete implementation of ForegroundCompositeConverterBase wraps the
        // child output with the foreground colour code and the reset code.
        // At a minimum we expect the GREEN colour code to be present.
        assertThat("Result should contain the GREEN foreground ANSI code",
                result, containsString(ANSIConstants.GREEN_FG));
    }

    @Test
    public void testGetChildConverter() {
        assertSame("getChildConverter() must return the previously set child",
                child, converter.getChildConverter());
    }

    @Test
    public void testSetChildConverterReplacesExisting() {
        FixedStringConverter<Object> newChild = new FixedStringConverter<>("new");
        converter.setChildConverter(newChild);
        assertSame(newChild, converter.getChildConverter());
        assertEquals("new", converter.convert(new Object()));
    }

    @Test
    public void testToStringIsNotNull() {
        assertNotNull("toString() must never return null", converter.toString());
    }

    @Test
    public void testLifecycleMethods() {
        assertFalse("Initially the converter must be stopped", converter.isStarted());
        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());
        converter.stop();
        assertFalse("After stop() the converter must be stopped again", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        List<String> options = Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);
        assertEquals("First option must be returned by getFirstOption()", "opt1", converter.getFirstOption());
        assertEquals("Option list returned by getOptionList() must match the one set",
                options, converter.getOptionList());
    }

    @Test
    public void testContextAwareMethods() {
        Context mockContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops.
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setName(String name) {}
            @Override public String getName() { return "test"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        converter.setContext(mockContext);
        assertSame("getContext() must return the context that was set", mockContext, converter.getContext());

        // The following calls are exercised simply to ensure they do not throw.
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
    }

    @Test
    public void testFormattingInfoAccessors() {
        FormatInfo fmtInfo = new FormatInfo();
        converter.setFormattingInfo(fmtInfo);
        assertSame("FormattingInfo retrieved must be the same instance that was set",
                fmtInfo, converter.getFormattingInfo());
    }

    @Test
    public void testWriteAppendsConvertedText() {
        StringBuilder sb = new StringBuilder();
        converter.write(sb, new Object());
        String result = sb.toString();
        assertNotNull("Result of write() must not be null", result);
        assertThat("Result of write() must contain the GREEN ANSI code",
                result, containsString(ANSIConstants.GREEN_FG));
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildThrowsNPE() {
        GreenCompositeConverter<Object> noChild = new GreenCompositeConverter<>();
        // No child converter set – the base implementation is expected to dereference it.
        noChild.convert(new Object());
    }

    @Test
    public void testConvertWithNullEvent() {
        // The child converter we use ignores the event, therefore a null event should be safe.
        String result = converter.convert(null);
        assertNotNull("convert(null) must return a non‑null string", result);
        assertThat("Result must still contain the GREEN ANSI code", result,
                containsString(ANSIConstants.GREEN_FG));
    }

    @Test
    public void testSetOptionListWithNullIsHandledGracefully() {
        // According to the contract, setting a null list should not cause an exception.
        converter.setOptionList(null);
        assertNull("getOptionList() should return null after setting null", converter.getOptionList());
        assertNull("getFirstOption() should return null when option list is null", converter.getFirstOption());
    }

    // -----------------------------------------------------------------------
    // 4. Verification of the protected getForegroundColorCode() implementation
    // -----------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsGreenConstant() throws Exception {
        Method method = GreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, new Object());
        assertEquals("The foreground colour code must be GREEN_FG",
                ANSIConstants.GREEN_FG, code);
    }

    // -----------------------------------------------------------------------
    // 5. Additional sanity checks (null arguments for ContextAware API)
    // -----------------------------------------------------------------------

    @Test
    public void testAddInfoWithThrowable() {
        // Ensure that the overloaded method accepting a Throwable does not throw.
        converter.addInfo("msg with throwable", new RuntimeException("test"));
    }

    @Test
    public void testAddWarnWithThrowable() {
        converter.addWarn("warn with throwable", new IllegalArgumentException("test"));
    }

    @Test
    public void testAddErrorWithThrowable() {
        converter.addError("error with throwable", new IllegalStateException("test"));
    }
}
