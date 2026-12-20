package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.Converter;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link BlackCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct ANSI colour wrapping of the child converter output.</li>
 *   <li>Behaviour when no child converter is supplied.</li>
 *   <li>Verification that the protected {@code getForegroundColorCode} returns the expected constant.</li>
 *   <li>Direct invocation of the protected {@code transform} method to ensure it adds colour and reset codes.</li>
 *   <li>Basic {@link LifeCycle} contract (start / stop).</li>
 * </ul>
 *
 * No mocking frameworks are used – only real concrete classes created in the test.
 */
public class BlackCompositeConverterTest {

    /** ANSI escape sequence for black foreground (standard Logback constant). */
    private static final String BLACK_CODE = "\u001b[30m";

    /** ANSI escape sequence that resets all attributes (standard Logback constant). */
    private static final String RESET_CODE = "\u001b[0m";

    /** Simple concrete {@link Converter} that returns a deterministic string. */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    /**
     * The converter must wrap the child output with the black foreground code
     * followed by the reset code.
     */
    @Test
    public void testConvertWrapsOutputInBlack() {
        BlackCompositeConverter<Object> black = new BlackCompositeConverter<>();
        black.setChildConverter(new DummyConverter());
        black.start();                       // initialise LifeCycle

        String result = black.convert(null);
        assertEquals(BLACK_CODE + "dummy" + RESET_CODE, result);
    }

    /**
     * When no child converter is configured the {@code convert} method
     * should return {@code null} (the behaviour defined in {@link CompositeConverter}).
     */
    @Test
    public void testConvertReturnsNullWhenNoChild() {
        BlackCompositeConverter<Object> black = new BlackCompositeConverter<>();
        black.start();

        assertNull(black.convert(null));
    }

    /**
     * The protected {@code getForegroundColorCode} method must return the
     * black ANSI constant.  We reach it via reflection because it is
     * protected in the abstract base class.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBlackConstant() throws Exception {
        BlackCompositeConverter<Object> black = new BlackCompositeConverter<>();

        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(black, new Object());

        assertEquals(BLACK_CODE, code);
    }

    /**
     * Directly invoke {@code transform} (protected in the base class) and
     * verify that it prefixes the supplied string with the black code,
     * suffixes it with the reset code, and leaves the original payload untouched.
     */
    @Test
    public void testTransformAddsColorAndReset() throws Exception {
        BlackCompositeConverter<Object> black = new BlackCompositeConverter<>();

        Method transform = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String payload = "inner";
        String transformed = (String) transform.invoke(black, null, payload);

        MatcherAssert.assertThat(transformed, startsWith(BLACK_CODE));
        MatcherAssert.assertThat(transformed, endsWith(RESET_CODE));
        assertTrue("Transformed string must contain the original payload", transformed.contains(payload));
    }

    /**
     * Verify the {@link LifeCycle} contract – the converter should report the
     * correct started state after {@code start()} and {@code stop()}.
     */
    @Test
    public void testLifecycleStartStop() {
        BlackCompositeConverter<Object> black = new BlackCompositeConverter<>();

        assertFalse("Initially not started", black.isStarted());

        black.start();
        assertTrue("After start() it must be started", black.isStarted());

        black.stop();
        assertFalse("After stop() it must not be started", black.isStarted());
    }
}
