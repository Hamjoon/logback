package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.spi.ContextAware;


import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link MagentaCompositeConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Correct foreground colour code returned by {@code getForegroundColorCode}</li>
 *   <li>Proper wrapping of child converter output with ANSI escape codes</li>
 *   <li>Behaviour when the child converter returns {@code null}</li>
 *   <li>Lifecycle handling (start/stop) does not affect colour wrapping</li>
 * </ul>
 */
public class MagentaCompositeConverterTest {

    /**
     * Simple event class used as the generic type parameter.
     */
    private static class SimpleEvent {
        // no state needed for these tests
    }

    /**
     * Helper concrete {@link Converter} that returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<SimpleEvent> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(SimpleEvent event) {
            return value;
        }
    }

    /**
     * Exposes the protected {@code getForegroundColorCode} method for direct testing.
     */
    private static class ExposedMagentaCompositeConverter extends MagentaCompositeConverter<SimpleEvent> {
        @Override
        public String exposeGetForegroundColorCode(SimpleEvent event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Verifies that the overridden {@code getForegroundColorCode} returns the magenta
     * ANSI constant defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCodeReturnsMagenta() {
        ExposedMagentaCompositeConverter converter = new ExposedMagentaCompositeConverter();
        String code = converter.exposeGetForegroundColorCode(new SimpleEvent());
        assertEquals("Foreground colour code should be magenta", ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * Ensures that when a child converter is present, the output of {@code convert}
     * is wrapped with the magenta foreground code and the default reset code.
     */
    @Test
    public void testConvertWrapsChildOutputWithMagenta() {
        // child that returns a known payload
        FixedStringConverter child = new FixedStringConverter("payload");

        MagentaCompositeConverter<SimpleEvent> converter = new MagentaCompositeConverter<>();
        converter.setChildConverter(child);
        // start the converter to satisfy the LifeCycle contract
        converter.start();

        String result = converter.convert(new SimpleEvent());

        String expected = ANSIConstants.MAGENTA_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("Result should be colour‑wrapped payload", expected, result);
    }

    /**
     * Checks the behaviour when the child converter returns {@code null}.
     * The implementation should still emit the opening and closing colour codes
     * without throwing a {@link NullPointerException}.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        FixedStringConverter child = new FixedStringConverter(null);

        MagentaCompositeConverter<SimpleEvent> converter = new MagentaCompositeConverter<>();
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new SimpleEvent());

        // The base implementation concatenates the colour codes even if the inner text is null.
        String expected = ANSIConstants.MAGENTA_FG + "null" + ANSIConstants.DEFAULT_FG;
        assertEquals("When child returns null, the string \"null\" should be wrapped", expected, result);
    }

    /**
     * Verifies that the converter works correctly even if it is not explicitly started.
     * According to the contract of {@link DynamicConverter}, {@code convert} should still
     * produce a result (the base class does not guard against the started flag).
     */
    @Test
    public void testConvertWithoutExplicitStart() {
        FixedStringConverter child = new FixedStringConverter("unstarted");

        MagentaCompositeConverter<SimpleEvent> converter = new MagentaCompositeConverter<>();
        converter.setChildConverter(child);
        // do NOT call start()

        String result = converter.convert(new SimpleEvent());

        String expected = ANSIConstants.MAGENTA_FG + "unstarted" + ANSIConstants.DEFAULT_FG;
        assertEquals("Converter should work even without start()", expected, result);
    }

    /**
     * Ensures that the option list handling of the superclass does not interfere
     * with colour wrapping. The option list is irrelevant for colour converters,
     * but we test that setting it does not change the output.
     */
    @Test
    public void testOptionListHasNoEffectOnOutput() {
        FixedStringConverter child = new FixedStringConverter("optionTest");

        MagentaCompositeConverter<SimpleEvent> converter = new MagentaCompositeConverter<>();
        converter.setChildConverter(child);
        converter.setOptionList(Collections.singletonList("ignoredOption"));
        converter.start();

        String result = converter.convert(new SimpleEvent());

        String expected = ANSIConstants.MAGENTA_FG + "optionTest" + ANSIConstants.DEFAULT_FG;
        assertEquals("Option list should not affect colour wrapping", expected, result);
    }

    /**
     * Verifies that the {@code toString} implementation (inherited from {@link CompositeConverter})
     * does not throw and returns a non‑null, informative string.
     */
    @Test
    public void testToStringIsNonNull() {
        MagentaCompositeConverter<SimpleEvent> converter = new MagentaCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString should never return null", s);
        assertTrue("toString should contain class name", s.contains(MagentaCompositeConverter.class.getSimpleName()));
    }

    /**
     * Checks that the converter correctly propagates the {@code Context} to the child
     * converter, as required by the {@link ContextAware} contract.
     */
    @Test
    public void testContextPropagation() {
        // child that records the context it receives
        class ContextRecordingConverter extends Converter<SimpleEvent> implements ContextAware {
            private Context receivedContext;

            @Override
            public String convert(SimpleEvent event) {
                return "ctx";
            }

            @Override
            public void setContext(Context context) {
                this.receivedContext = context;
            }

            @Override
            public Context getContext() {
                return receivedContext;
            }

            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        }

        ContextRecordingConverter child = new ContextRecordingConverter();
        MagentaCompositeConverter<SimpleEvent> converter = new MagentaCompositeConverter<>();
        converter.setChildConverter(child);

        // create a dummy context (the concrete class is not part of the public API,
        // but we can use a simple mock because Context is an interface)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
        };

        converter.setContext(dummyContext);
        converter.start();

        // after start, the child should have received the same context
        assertSame("Child converter must receive the same Context", dummyContext, child.getContext());
    }
}
