package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link GrayCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited by {@code GrayCompositeConverter}</li>
 *   <li>Typical usage (setting a child converter and invoking {@code convert})</li>
 *   <li>Edge‑case handling such as {@code null} arguments and empty option lists</li>
 *   <li>Lifecycle methods defined in {@link ch.qos.logback.core.spi.LifeCycle}</li>
 *   <li>Context‑aware methods (ensuring they do not throw)</li>
 * </ul>
 *
 * No external mocking framework is used – only concrete classes that are part of the
 * public API are instantiated.
 */
public class GrayCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String payload;

        ConstantConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Helper subclass that exposes the protected {@code getForegroundColorCode}
     * method for direct testing.
     */
    private static class TestableGrayCompositeConverter extends GrayCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            // expose the protected method as public
            return super.getForegroundColorCode(event);
        }
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 1.  Verify that the foreground colour code is the expected ANSI code. ***/
    @Test
    public void testGetForegroundColorCode() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();
        // The contract of GrayCompositeConverter is to return BOLD + BLACK_FG
        String expected = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertEquals("Foreground colour code must be BOLD + BLACK_FG",
                expected, converter.getForegroundColorCode(new Object()));
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 2.  Basic conversion flow – child converter present.                 ***/
    @Test
    public void testConvertWithChildConverter() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        // child that simply returns “hello”
        ConstantConverter child = new ConstantConverter("hello");
        gray.setChildConverter(child);

        // The expected output is the colour code, the child output and the reset code.
        // The reset code is defined in ANSIConstants (RESET).  The parent class
        // CompositeConverter adds the reset automatically – we assert the prefix.
        String result = gray.convert(new Object());
        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with the gray colour prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
        assertTrue("Result should contain the child payload",
                result.contains("hello"));
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 3.  Convert when no child converter is set – should return null.     ***/
    @Test
    public void testConvertWithoutChildConverter() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        assertNull("convert() must return null when child converter is null",
                gray.convert(new Object()));
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 4.  Child converter getter / setter round‑trip.                       ***/
    @Test
    public void testChildConverterGetterSetter() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("payload");
        gray.setChildConverter(child);
        assertSame("Getter must return the same instance set via setter",
                child, gray.getChildConverter());

        // Setting null should be allowed and reflected by the getter
        gray.setChildConverter(null);
        assertNull("Getter must return null after setting null child", gray.getChildConverter());
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 5.  Lifecycle – start / stop / isStarted.                            ***/
    @Test
    public void testLifecycle() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        assertFalse("Initially the converter must not be started", gray.isStarted());

        gray.start();
        assertTrue("After start() the converter must be started", gray.isStarted());

        gray.stop();
        assertFalse("After stop() the converter must not be started", gray.isStarted());
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 6.  Option list handling – empty and null lists.                     ***/
    @Test
    public void testOptionListHandling() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();

        // Empty list – first option should be null
        List<String> empty = Collections.emptyList();
        gray.setOptionList(empty);
        assertNull("First option must be null for empty list", gray.getFirstOption());
        assertTrue("Option list returned must be empty", gray.getOptionList().isEmpty());

        // Null list – should be handled without NPE
        gray.setOptionList(null);
        assertNull("First option must be null for null list", gray.getFirstOption());
        assertNull("Option list should be null after setting null", gray.getOptionList());
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 7.  toString() should never return null and should contain class name. ***/
    @Test
    public void testToStringNotNull() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        String s = gray.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain class simple name",
                s.contains(GrayCompositeConverter.class.getSimpleName()));
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 8.  FormattingInfo accessor methods – simply verify they delegate.   ***/
    @Test
    public void testFormattingInfoAccessors() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        FormatInfo info = new FormatInfo(1, 2, true);
        gray.setFormattingInfo(info);
        assertSame("FormattingInfo getter must return the same instance set",
                info, gray.getFormattingInfo());
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 9.  write(StringBuilder, E) – should write the same string as convert(). ***/
    @Test
    public void testWriteMethod() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("world");
        gray.setChildConverter(child);

        StringBuilder sb = new StringBuilder();
        gray.write(sb, new Object());

        String written = sb.toString();
        assertNotNull("Written string must not be null", written);
        assertTrue("Written string should contain colour prefix",
                written.startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
        assertTrue("Written string should contain child payload",
                written.contains("world"));
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 10.  Context‑aware methods – ensure they accept null arguments without throwing. ***/
    @Test
    public void testContextAwareMethodsAcceptNulls() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();

        // The library is expected to tolerate nulls for these methods.
        // No assertions – the test will fail if an exception is thrown.
        gray.setContext(null);
        assertNull("getContext() must return null after setting null", gray.getContext());

        gray.addStatus(null);
        gray.addInfo("info message");
        gray.addInfo("info with throwable", new RuntimeException("test"));
        gray.addWarn("warn message");
        gray.addWarn("warn with throwable", new IllegalArgumentException("test"));
        gray.addError("error message");
        gray.addError("error with throwable", new IllegalStateException("test"));
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 11.  addInfo/addWarn/addError overloads – verify they do not throw. ***/
    @Test
    public void testAddInfoWarnErrorNoException() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();

        // Simple sanity checks – the methods return void, we just ensure they complete.
        gray.addInfo("simple info");
        gray.addInfo("info with ex", new Exception("dummy"));
        gray.addWarn("simple warn");
        gray.addWarn("warn with ex", new Exception("dummy"));
        gray.addError("simple error");
        gray.addError("error with ex", new Exception("dummy"));
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 12.  setChildConverter with a converter that returns null – ensure convert() handles it gracefully. ***/
    @Test
    public void testConvertChildReturnsNull() {
        GrayCompositeConverter<Object> gray = new GrayCompositeConverter<>();
        // Converter that deliberately returns null
        Converter<Object> nullReturning = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        gray.setChildConverter(nullReturning);
        String result = gray.convert(new Object());
        // Expected: just the colour codes (parent may still append reset)
        assertNotNull("Result should not be null even if child returns null", result);
        assertTrue("Result must start with colour prefix", result.startsWith(ANSIConstants.BOLD + ANSIConstants.BLACK_FG));
    }
}
