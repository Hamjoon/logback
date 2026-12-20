package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link BoldRedCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from the super‑classes.</li>
 *   <li>The protected {@code getForegroundColorCode} implementation.</li>
 *   <li>Behaviour of {@code convert(..)} with various child converters and inputs.</li>
 *   <li>Basic LifeCycle handling (start/stop).</li>
 *   <li>Edge cases such as {@code null} events or missing child converters.</li>
 * </ul>
 */
public class BoldRedCompositeConverterTest {

    /**
     * Helper {@link Converter} that always returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(Object event) {
            return fixed;
        }
    }

    /**
     * 1. List of public methods inherited by {@link BoldRedCompositeConverter}.
     *
     * <pre>
     *   public String convert(E event)
     *   public Converter<E> getChildConverter()
     *   public void setChildConverter(Converter<E> child)
     *   public String toString()
     *   public void start()
     *   public void stop()
     *   public boolean isStarted()
     *   public void setOptionList(List<String> optionList)
     *   public String getFirstOption()
     *   public List<String> getOptionList()
     *   public void setContext(Context context)
     *   public Context getContext()
     *   public void addStatus(Status status)
     *   public void addInfo(String msg)
     *   public void addInfo(String msg, Throwable ex)
     *   public void addWarn(String msg)
     *   public void addWarn(String msg, Throwable ex)
     *   public void addError(String msg)
     *   public void addError(String msg, Throwable ex)
     * </pre>
     */

    /**
     * 2. Basic test that the overridden protected method returns the
     * expected ANSI colour code (BOLD + RED_FG).
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The method is protected; use reflection to invoke it.
        Method m = BoldRedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(converter, new Object());

        assertEquals("Foreground colour code must be BOLD + RED_FG",
                ANSIConstants.BOLD + ANSIConstants.RED_FG, result);
    }

    /**
     * 3. Verify that {@code convert(..)} wraps the child converter output
     * with the colour prefix and that the original payload is present.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // child that returns a known payload
        FixedStringConverter child = new FixedStringConverter("payload");
        converter.setChildConverter(child);

        String out = converter.convert(new Object());

        // The output must contain the payload
        assertThat(out, containsString("payload"));

        // It must start with the colour prefix (BOLD + RED_FG)
        assertThat(out, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));

        // The implementation in the base class appends the reset code.
        // We cannot rely on the exact constant name, but we can assert that
        // the output ends with the ANSI reset sequence (ESC[0m) which is defined
        // in ANSIConstants as RESET.
        assertThat(out, endsWith(ANSIConstants.DEFAULT));
    }

    /**
     * 4. Edge case – child converter is {@code null}.
     * The base class should handle a missing child gracefully (no NPE).
     */
    @Test
    public void testConvertWithNullChild() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        converter.setChildConverter(null); // explicitly remove any child

        // The contract of CompositeConverter is to return {@code null}
        // when there is no child. We assert that we do not get an exception
        // and that the result is {@code null}.
        assertNull("convert() should return null when no child converter is set",
                converter.convert(new Object()));
    }

    /**
     * 5. Edge case – the event supplied to {@code convert(..)} is {@code null}.
     * The method should still delegate to the child without throwing NPE.
     */
    @Test
    public void testConvertWithNullEvent() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("nullEvent");
        converter.setChildConverter(child);

        String out = converter.convert(null); // pass null event

        // Payload must still be present
        assertThat(out, containsString("nullEvent"));
        // Prefix must still be added
        assertThat(out, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
    }

    /**
     * 6. Verify LifeCycle behaviour: after {@code start()} the converter reports
     * {@code isStarted()==true}, and after {@code stop()} it reports false.
     */
    @Test
    public void testLifeCycleStartStop() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // initially not started
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * 7. Verify that option handling does not interfere with colour code generation.
     * We set an empty option list and ensure normal operation.
     */
    @Test
    public void testOptionHandlingDoesNotAffectOutput() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        converter.setOptionList(Collections.emptyList()); // no options

        FixedStringConverter child = new FixedStringConverter("optTest");
        converter.setChildConverter(child);

        String out = converter.convert(new Object());

        // Output must still contain colour prefix and payload
        assertThat(out, startsWith(ANSIConstants.BOLD + ANSIConstants.RED_FG));
        assertThat(out, containsString("optTest"));
    }

    /**
     * 8. Verify that {@code toString()} returns a non‑null, informative string.
     */
    @Test
    public void testToStringNotNull() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        // The default implementation usually contains the class name
        assertThat(s, containsString(BoldRedCompositeConverter.class.getSimpleName()));
    }

    /**
     * 9. Verify that {@code getFirstOption()} returns {@code null}
     * when no options have been set (the default state).
     */
    @Test
    public void testGetFirstOptionWhenNoneSet() {
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        assertNull("First option should be null when no options are supplied",
                converter.getFirstOption());
    }
}
