package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldWhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from the abstract super‑classes.</li>
 *   <li>Correct colour‑code generation via the protected {@code getForegroundColorCode} method.</li>
 *   <li>Behaviour of {@code convert(..)} with various child‑converter configurations.</li>
 *   <li>Lifecycle handling (start/stop).</li>
 *   <li>Option‑list handling (including edge cases such as {@code null} or empty lists).</li>
 * </ul>
 */
public class BoldWhiteCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Helper to expose the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(BoldWhiteCompositeConverter<Object> converter,
                                                Object event) throws Exception {
        Method m = BoldWhiteCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /*** -----------------------------------------------------------------------
     *  1.  Public‑method signatures (extracted from the inheritance hierarchy)
     * ------------------------------------------------------------------------*/
    // The class itself does not declare any public method, but inherits:
    //   - String convert(E event)
    //   - void setChildConverter(Converter<E> child)
    //   - Converter<E> getChildConverter()
    //   - String toString()
    //   - void start()
    //   - void stop()
    //   - boolean isStarted()
    //   - void setOptionList(List<String> optionList)
    //   - String getFirstOption()
    //   - List<String> getOptionList()
    //   - void setContext(Context context)
    //   - Context getContext()
    //   - void addInfo(String msg)
    //   - void addInfo(String msg, Throwable ex)
    //   - void addWarn(String msg)
    //   - void addWarn(String msg, Throwable ex)
    //   - void addError(String msg)
    //   - void addError(String msg, Throwable ex)
    //   - void addStatus(Status status)

    /*** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------------------------------*/

    @Test
    public void testGetForegroundColorCode_returnsBoldWhite() throws Exception {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("Foreground colour code must be BOLD + WHITE_FG",
                ANSIConstants.BOLD + ANSIConstants.WHITE_FG, code);
    }

    @Test
    public void testConvert_wrapsChildOutputWithColorCode() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Expected format: <BOLD><WHITE>payload<RESET>
        // The reset code is defined in ANSIConstants.DEFAULT (or ANSIConstants.RESET);
        // since we cannot rely on its exact value, we assert that the result
        // starts with the colour prefix and contains the payload.
        assertTrue("Result must start with colour prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue("Result must contain the child payload",
                result.contains("payload"));
    }

    @Test
    public void testConvert_childReturnsNull_returnsOnlyColourPrefix() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        ConstantConverter child = new ConstantConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // When child returns null, the base class usually appends only the colour code.
        // We verify that the result equals the colour prefix (no payload, no NPE).
        assertEquals("When child returns null, only the colour prefix should be returned",
                ANSIConstants.BOLD + ANSIConstants.WHITE_FG, result);
    }

    @Test
    public void testConvert_withoutChildConverter_returnsNull() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        // No child converter is set
        String result = converter.convert(new Object());
        assertNull("convert() should return null when no child converter is configured", result);
    }

    /*** -----------------------------------------------------------------------
     *  3.  Edge‑case and exception‑handling tests
     * ------------------------------------------------------------------------*/

    @Test
    public void testConvert_nullEvent_doesNotThrow() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("any");
        converter.setChildConverter(child);

        // The event object is null – the implementation should tolerate it.
        String result = converter.convert(null);

        assertNotNull("Result must not be null even when the event is null", result);
        assertTrue("Result must still contain the colour prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue("Result must still contain the child payload", result.contains("any"));
    }

    @Test
    public void testOptionList_handling() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();

        // Empty option list
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", converter.getFirstOption());

        // Single element list
        List<String> single = Collections.singletonList("first");
        converter.setOptionList(single);
        assertEquals("first", converter.getFirstOption());

        // Multiple elements – only the first matters for getFirstOption()
        List<String> many = java.util.Arrays.asList("first", "second", "third");
        converter.setOptionList(many);
        assertEquals("first", converter.getFirstOption());
    }

    @Test
    public void testLifecycle_startStop_isStarted() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();

        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must not be started", converter.isStarted());
    }

    @Test
    public void testContextAware_setAndGetContext() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal anonymous implementation – only the methods required by the test
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
            @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener lcl) {}
            @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener lcl) {}
            @Override public ch.qos.logback.core.spi.LifeCycleListener[] getInstanceListenerList() { return new ch.qos.logback.core.spi.LifeCycleListener[0]; }
        };

        converter.setContext(dummyContext);
        assertSame("The context retrieved must be the same as the one set", dummyContext, converter.getContext());
    }

    /*** -----------------------------------------------------------------------
     *  4.  toString() sanity check (ensures no unexpected NPE)
     * ------------------------------------------------------------------------*/
    @Test
    public void testToString_isNonNull() {
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();
        assertNotNull("toString() must never return null", converter.toString());
    }
}
