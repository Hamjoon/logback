package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link BlackCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery – all inherited public methods are exercised.</li>
 *   <li>Normal behaviour (typical use cases).</li>
 *   <li>Edge‑case handling (null arguments, missing child converter, lifecycle).</li>
 *   <li>Exception scenarios where the contract of the base classes is violated.</li>
 * </ul>
 */
public class BlackCompositeConverterTest {

    /** Helper child converter that simply returns a fixed string. */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            return value;
        }
    }

    /** -----------------------------------------------------------------
     *  1.  Public method list (inherited) – sanity check that they are
     *      reachable and behave as documented.
     *  ----------------------------------------------------------------- */
    @Test
    public void testLifecycleMethods() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();

        // initially stopped
        assertFalse("Converter should not be started before start()", conv.isStarted());

        // start → isStarted becomes true
        conv.start();
        assertTrue("Converter should be started after start()", conv.isStarted());

        // stop → isStarted becomes false again
        conv.stop();
        assertFalse("Converter should be stopped after stop()", conv.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();

        // set a non‑null option list
        conv.setOptionList(Collections.singletonList("ignore"));
        assertEquals("First option should be the one we set", "ignore", conv.getFirstOption());

        // set null – the base class permits null; getFirstOption should return null
        conv.setOptionList(null);
        assertNull("First option must be null after setting null option list", conv.getFirstOption());
    }

    @Test
    public void testContextAwareMethods() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();
        Context mockContext = new Context() {
            // Minimal stub – only needed to satisfy the interface
            @Override public String getName() { return "testCtx"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
            @Override public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };
        conv.setContext(mockContext);
        assertSame("Context should be the one we set", mockContext, conv.getContext());
    }

    /** -----------------------------------------------------------------
     *  2.  Core functionality – colour wrapping.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetForegroundColorCodeReturnsBlack() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();
        // The contract of the class is to always return ANSIConstants.BLACK_FG
        assertEquals("Foreground colour must be black", ANSIConstants.BLACK_FG, conv.getForegroundColorCode("anyEvent"));
        // also works with a null event (event is not used)
        assertEquals("Foreground colour must be black even for null event",
                ANSIConstants.BLACK_FG, conv.getForegroundColorCode(null));
    }

    @Test
    public void testConvertWrapsChildOutputWithBlackAnsiCode() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();

        // child that returns a known payload
        FixedStringConverter child = new FixedStringConverter("payload");
        conv.setChildConverter(child);

        String result = conv.convert("ignoredEvent");

        // Expected pattern: BLACK_FG + child output + reset (DEFAULT_FG)
        // The exact reset code is defined in ANSIConstants.DEFAULT_FG
        String expectedPrefix = ANSIConstants.BLACK_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;

        assertThat("Result should start with black foreground ANSI code",
                result, startsWith(expectedPrefix));
        assertThat("Result should end with reset ANSI code",
                result, endsWith(expectedSuffix));
        assertThat("Result must contain the child payload",
                result, containsString("payload"));
    }

    /** -----------------------------------------------------------------
     *  3.  Edge cases – missing child, null arguments.
     *  ----------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testConvertWithoutChildThrowsException() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();
        // No child converter set – the base class is expected to throw
        // IllegalStateException (the actual Logback implementation does this).
        conv.convert("event");
    }

    @Test
    public void testTransformIsProtectedButWorksThroughConvert() {
        // This test indirectly verifies that the protected transform method
        // correctly delegates to getForegroundColorCode and the child.
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("X");
        conv.setChildConverter(child);

        // Using convert (which internally calls transform)
        String out = conv.convert("any");
        assertThat(out, both(startsWith(ANSIConstants.BLACK_FG)).and(containsString("X")));
    }

    /** -----------------------------------------------------------------
     *  4.  toString() – ensure it does not throw and returns a non‑null value.
     *  ----------------------------------------------------------------- */
    @Test
    public void testToStringIsNonNull() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();
        assertNotNull("toString must never return null", conv.toString());
        // The default implementation includes the class name
        assertThat(conv.toString(), containsString("BlackCompositeConverter"));
    }

    /** -----------------------------------------------------------------
     *  5.  Child converter chain handling (set/get).
     *  ----------------------------------------------------------------- */
    @Test
    public void testChildConverterGetterSetter() {
        BlackCompositeConverter<String> conv = new BlackCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("Y");
        conv.setChildConverter(child);
        assertSame("Getter should return the same instance set via setter", child, conv.getChildConverter());
    }
}
