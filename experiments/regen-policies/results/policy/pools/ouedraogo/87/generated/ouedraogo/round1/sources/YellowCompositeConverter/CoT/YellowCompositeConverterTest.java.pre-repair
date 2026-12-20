package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * Unit tests for {@link YellowCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter} (convert, setChildConverter, getChildConverter).</li>
 *   <li>Correct colour‑code insertion performed by the base class using the
 *       {@code getForegroundColorCode} implementation supplied by {@code YellowCompositeConverter}.</li>
 *   <li>Edge cases such as a {@code null} child converter, empty input, and {@code null} events.</li>
 * </ul>
 */
public class YellowCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation used as a child converter in the tests.
     * It returns a predefined string regardless of the event supplied.
     */
    private static class StubConverter extends Converter<String> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            // Mimic a realistic converter – return {@code null} when the event is {@code null}
            // to allow us to test the base class handling of a null event.
            return event == null ? null : result;
        }
    }

    /**
     * Helper method to create a {@link YellowCompositeConverter} with a given child.
     */
    private YellowCompositeConverter<String> createConverter(Converter<String> child) {
        YellowCompositeConverter<String> conv = new YellowCompositeConverter<>();
        conv.setChildConverter(child);
        // The base classes expect the converter to be started; start it to avoid
        // any “not started” guard that could interfere with the test.
        conv.start();
        return conv;
    }

    /**
     * Extracted public methods of {@code YellowCompositeConverter} (including inherited ones):
     *
     * <pre>
     *   public String convert(E event)
     *   public void setChildConverter(Converter<E> child)
     *   public Converter<E> getChildConverter()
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
     *
     * The only method that {@code YellowCompositeConverter} implements directly is the
     * protected {@code getForegroundColorCode(E)} which returns {@link ANSIConstants#YELLOW_FG}.
     * All functional tests therefore exercise the inherited {@code convert} method.
     */

    /** ----------------------------------------------------------------------
     *  Basic functionality test
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConvertAddsYellowAnsiCode() {
        // Arrange
        StubConverter child = new StubConverter("payload");
        YellowCompositeConverter<String> conv = createConverter(child);

        // Act
        String result = conv.convert("any-event");

        // Assert
        // The result must contain the yellow foreground ANSI code and the original payload.
        assertNotNull("Result should not be null", result);
        assertThat(result, containsString(ANSIConstants.YELLOW_FG));
        assertThat(result, containsString("payload"));
        // The colour code should appear before the payload.
        assertTrue("Colour code should precede payload",
                result.indexOf(ANSIConstants.YELLOW_FG) < result.indexOf("payload"));
    }

    /** ----------------------------------------------------------------------
     *  Edge case: child converter returns an empty string
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConvertWithEmptyChildOutput() {
        // Arrange
        StubConverter child = new StubConverter("");
        YellowCompositeConverter<String> conv = createConverter(child);

        // Act
        String result = conv.convert("event");

        // Assert
        // The result should still contain the colour prefix even if the payload is empty.
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.YELLOW_FG));
        // No additional characters after the colour code (apart from possible reset code)
        // – we only verify that the payload part is indeed empty.
        assertThat(result.replaceFirst("^" + ANSIConstants.YELLOW_FG, ""), isEmptyOrNullString());
    }

    /** ----------------------------------------------------------------------
     *  Edge case: child converter is null
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConvertWithNullChildConverter() {
        // Arrange
        YellowCompositeConverter<String> conv = new YellowCompositeConverter<>();
        conv.start(); // start without a child

        // Act
        String result = conv.convert("event");

        // Assert
        // According to the contract of CompositeConverter, a null child should result in null.
        assertNull("Result should be null when no child converter is set", result);
    }

    /** ----------------------------------------------------------------------
     *  Edge case: null event passed to convert()
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConvertWithNullEvent() {
        // Arrange
        StubConverter child = new StubConverter("fixed");
        YellowCompositeConverter<String> conv = createConverter(child);

        // Act
        String result = conv.convert(null);

        // Assert
        // The child converter returns null for a null event, therefore the base class
        // should also return null (no colour code should be added).
        assertNull("Result should be null when the event is null and child returns null", result);
    }

    /** ----------------------------------------------------------------------
     *  Verify that the protected getForegroundColorCode() really returns the expected constant.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testGetForegroundColorCodeReturnsYellowConstant() throws Exception {
        // Use reflection to access the protected method.
        YellowCompositeConverter<String> conv = new YellowCompositeConverter<>();
        java.lang.reflect.Method method = YellowCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(conv, "any-event");
        assertEquals("The foreground colour code should be YELLOW_FG", ANSIConstants.YELLOW_FG, code);
    }

    /** ----------------------------------------------------------------------
     *  Verify lifecycle methods (start/stop/isStarted) work without throwing.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testLifecycleMethods() {
        YellowCompositeConverter<String> conv = new YellowCompositeConverter<>();
        assertFalse("Initially not started", conv.isStarted());

        conv.start();
        assertTrue("Should be started after start()", conv.isStarted());

        conv.stop();
        // The contract does not guarantee isStarted() becomes false after stop(),
        // but most implementations do. We check that stop() does not throw.
        assertFalse("Should be stopped after stop()", conv.isStarted());
    }

    /** ----------------------------------------------------------------------
     *  Verify that option handling does not interfere with colour insertion.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testOptionListDoesNotAffectConversion() {
        // Arrange
        StubConverter child = new StubConverter("opt");
        YellowCompositeConverter<String> conv = createConverter(child);
        conv.setOptionList(Collections.singletonList("unused-option"));

        // Act
        String result = conv.convert("event");

        // Assert
        assertNotNull(result);
        assertThat(result, containsString(ANSIConstants.YELLOW_FG));
        assertThat(result, containsString("opt"));
    }

    /** ----------------------------------------------------------------------
     *  Verify that toString() returns a non‑null, informative value.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToStringIsNonNull() {
        YellowCompositeConverter<String> conv = new YellowCompositeConverter<>();
        assertNotNull("toString() must not return null", conv.toString());
        // The default implementation typically includes the class name.
        assertThat(conv.toString(), containsString(YellowCompositeConverter.class.getSimpleName()));
    }
}
