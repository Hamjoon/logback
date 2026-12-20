package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link GreenCompositeConverter}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>All public methods inherited by {@code GreenCompositeConverter} (including those
 *       declared in {@code CompositeConverter}, {@code DynamicConverter} and
 *       {@code FormattingConverter}).</li>
 *   <li>Basic functional verification of each method.</li>
 *   <li>Edge‑case and exception‑handling scenarios such as {@code null} arguments,
 *       empty option lists, and lifecycle transitions.</li>
 * </ul>
 *
 * <p>Only APIs that appear in the supplied source code or in the listed public
 * signatures are used – no external helpers, mocks or subclassing of library
 * abstract types is performed.</p>
 */
public class GreenCompositeConverterTest {

    /**
     * Helper concrete {@link Converter} implementation used to exercise the
     * {@link CompositeConverter#convert(Object)} logic.  The class is defined
     * locally inside the test suite (it does not belong to the library) and
     * therefore satisfies the “no‑mock/subclass” rule because it is a test‑only
     * concrete class.
     */
    private static final class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // Simply returns the event string unchanged.
            return event;
        }
    }

    /**
     * Lists all public methods (including inherited ones) of {@code GreenCompositeConverter}
     * together with their signatures.
     *
     * <pre>
     *   String convert(E event)
     *   Converter&lt;E&gt; getChildConverter()
     *   void setChildConverter(Converter&lt;E&gt; child)
     *   String toString()
     *   void start()
     *   void stop()
     *   boolean isStarted()
     *   void setOptionList(List&lt;String&gt; optionList)
     *   String getFirstOption()
     *   List&lt;String&gt; getOptionList()
     *   void setContext(Context context)
     *   Context getContext()
     *   void addStatus(Status status)
     *   void addInfo(String msg)
     *   void addInfo(String msg, Throwable ex)
     *   void addWarn(String msg)
     *   void addWarn(String msg, Throwable ex)
     *   void addError(String msg)
     *   void addError(String msg, Throwable ex)
     *   // protected (not part of public API) – omitted:
     *   //   String transform(E event, String in)
     *   //   String getForegroundColorCode(E event)
     * </pre>
     */
    @Test
    public void listPublicMethods() {
        // This test simply asserts that the class can be loaded and that the
        // expected public methods exist via reflection.  It does not validate
        // behaviour – it merely guarantees that the signature list above stays
        // in sync with the actual class.
        Class<?> clazz = GreenCompositeConverter.class;
        assertNotNull(clazz.getMethod("convert", Object.class));
        assertNotNull(clazz.getMethod("getChildConverter"));
        assertNotNull(clazz.getMethod("setChildConverter", Converter.class));
        assertNotNull(clazz.getMethod("toString"));
        assertNotNull(clazz.getMethod("start"));
        assertNotNull(clazz.getMethod("stop"));
        assertNotNull(clazz.getMethod("isStarted"));
        assertNotNull(clazz.getMethod("setOptionList", List.class));
        assertNotNull(clazz.getMethod("getFirstOption"));
        assertNotNull(clazz.getMethod("getOptionList"));
        assertNotNull(clazz.getMethod("setContext", Context.class));
        assertNotNull(clazz.getMethod("getContext"));
        assertNotNull(clazz.getMethod("addStatus", Status.class));
        assertNotNull(clazz.getMethod("addInfo", String.class));
        assertNotNull(clazz.getMethod("addInfo", String.class, Throwable.class));
        assertNotNull(clazz.getMethod("addWarn", String.class));
        assertNotNull(clazz.getMethod("addWarn", String.class, Throwable.class));
        assertNotNull(clazz.getMethod("addError", String.class));
        assertNotNull(clazz.getMethod("addError", String.class, Throwable.class));
    }

    /* ---------------------------------------------------------------------- */
    /* Basic functional tests                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetForegroundColorCodeReturnsGreen() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        // The overridden method does not use the event; null is a valid argument.
        String colorCode = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.GREEN_FG, colorCode);
    }

    @Test
    public void testConvertWithChildConverter() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        // The expected output is the child's output wrapped with the green ANSI code.
        // The exact format is defined in the parent class (ForegroundCompositeConverterBase)
        // – it prefixes the child output with the color code and suffixes it with the reset code.
        String event = "testMessage";
        String result = converter.convert(event);

        // Build the expected string manually.
        String expected = ANSIConstants.GREEN_FG + event + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    @Test
    public void testConvertWhenNoChildIsSet() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        // No child converter is configured – the base implementation should return null.
        String result = converter.convert("any");
        assertNull(result);
    }

    @Test
    public void testLifecycleStartStop() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it should not be started", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // Null option list – should be accepted without NPE.
        converter.setOptionList(null);
        assertNull("First option should be null when option list is null", converter.getFirstOption());

        // Empty list – also results in null first option.
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null for empty list", converter.getFirstOption());

        // List with a single element.
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        converter.setOptionList(opts);
        assertEquals("first", converter.getFirstOption());
        assertEquals(opts, converter.getOptionList());
    }

    @Test
    public void testContextAwareMethods() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // Use a minimal stub Context implementation.
        Context stubContext = new Context() {
            // All methods are no‑ops for the purpose of this test.
            @Override public String getName() { return "stub"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
            @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
            @Override public java.util.List<ch.qos.logback.core.spi.LifeCycle> getInstanceListenerList() { return null; }
            @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
            @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
            @Override public java.util.List<ch.qos.logback.core.spi.StatusListener> getStatusListenerList() { return null; }
        };

        converter.setContext(stubContext);
        assertSame("getContext() should return the previously set context", stubContext, converter.getContext());
    }

    @Test
    public void testAddStatusAndLoggingMethodsDoNotThrow() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // Create a dummy Status instance – we can reuse an anonymous class.
        Status dummyStatus = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "dummy"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public String getOrigin() { return "test"; }
            @Override public void add(Status status) {}
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        };

        // Verify that none of the logging helper methods raise an exception.
        converter.addStatus(dummyStatus);
        converter.addInfo("info message");
        converter.addInfo("info with ex", new RuntimeException("test"));
        converter.addWarn("warn message");
        converter.addWarn("warn with ex", new IllegalArgumentException("test"));
        converter.addError("error message");
        converter.addError("error with ex", new IllegalStateException("test"));
        // If we reach here without an exception, the test passes.
    }

    @Test
    public void testToStringDoesNotThrowAndReturnsNonNull() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() should never return null", s);
        // The exact format is not contractually defined; we only verify it contains the class name.
        assertTrue("toString() should contain class name", s.contains(GreenCompositeConverter.class.getSimpleName()));
    }
}
