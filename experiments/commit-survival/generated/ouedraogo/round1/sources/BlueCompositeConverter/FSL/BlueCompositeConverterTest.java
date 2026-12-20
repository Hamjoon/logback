package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.junit.Before;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive tests for {@link BlueCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct ANSI colour code is used (BLUE_FG).</li>
 *   <li>Behaviour of {@code convert(..)} when a child converter is present.</li>
 *   <li>Behaviour of {@code convert(..)} when no child converter is set.</li>
 *   <li>Visibility of the protected {@code getForegroundColorCode(..)} method via reflection.</li>
 *   <li>Visibility and correctness of the protected {@code transform(..)} method via reflection.</li>
 * </ul>
 *
 * The generic type {@code <E>} is exercised with {@code Object} – any
 * object can be used because the converter does not depend on the concrete
 * event type.
 */
public class BlueCompositeConverterTest {

    private static final String PAYLOAD = "payload";

    /** Simple concrete {@link Converter} that always returns {@value #PAYLOAD}. */
    private static class StubConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return PAYLOAD;
        }
    }

    private BlueCompositeConverter<Object> blueConverter;
    private StubConverter stubChild;

    @Before
    public void setUp() {
        blueConverter = new BlueCompositeConverter<>();
        stubChild = new StubConverter();
        // attach the child converter
        blueConverter.setChildConverter(stubChild);
        // start the converter (required by the LifeCycle contract)
        if (blueConverter instanceof LifeCycle) {
            ((LifeCycle) blueConverter).start();
        }
    }

    /**
     * Verify that the concrete implementation returns the expected ANSI blue
     * foreground code. The method is {@code protected}, therefore we invoke it
     * via reflection.
     */
    @Test
    public void getForegroundColorCode_returnsBlueCode() throws Exception {
        Method m = BlueCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(blueConverter, new Object());
        assertThat(result, is(equalTo(ANSIConstants.BLUE_FG)));
    }

    /**
     * When a child converter is present, {@code convert(..)} must wrap the
     * child's output with the blue foreground code and a reset code.
     */
    @Test
    public void convert_withChild_returnsBlueWrappedString() {
        // The expected reset code is defined in ANSIConstants; if it is not
        // present we fall back to the default foreground reset.
        String reset = (ANSIConstants.DEFAULT_FG != null)
                ? ANSIConstants.DEFAULT_FG
                : "\u001b[39m";

        String result = blueConverter.convert(new Object());

        // The result must start with the blue code, contain the payload and
        // end with the reset code.
        assertThat(result, startsWith(ANSIConstants.BLUE_FG));
        assertThat(result, containsString(PAYLOAD));
        assertThat(result, endsWith(reset));
    }

    /**
     * The protected {@code transform(..)} method is the hook used by the
     * parent class to colourise the text.  The contract is that it prefixes
     * the input with the colour code and suffixes it with the reset code.
     * We validate this directly via reflection.
     */
    @Test
    public void transform_wrapsInputWithBlueAndReset() throws Exception {
        Method transformMethod = BlueCompositeConverter.class.getDeclaredMethod(
                "transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "inner-output";
        String transformed = (String) transformMethod.invoke(blueConverter, new Object(), input);

        String reset = (ANSIConstants.DEFAULT_FG != null)
                ? ANSIConstants.DEFAULT_FG
                : "\u001b[39m";

        assertThat(transformed, is(equalTo(ANSIConstants.BLUE_FG + input + reset)));
    }

    /**
     * If no child converter is set, {@code convert(..)} should return {@code null}
     * (the behaviour defined by {@link CompositeConverter} when the child is
     * missing). This test ensures the class does not throw NPEs in that scenario.
     */
    @Test
    public void convert_withoutChild_returnsNull() {
        BlueCompositeConverter<Object> converterWithoutChild = new BlueCompositeConverter<>();
        if (converterWithoutChild instanceof LifeCycle) {
            ((LifeCycle) converterWithoutChild).start();
        }
        assertNull(converterWithoutChild.convert(new Object()));
    }

    /**
     * Verify that the converter correctly implements the {@link LifeCycle}
     * contract – after {@code start()} the {@code isStarted()} flag must be true.
     */
    @Test
    public void lifeCycle_start_setsStartedFlag() {
        assertTrue("Converter should be started after setUp()", blueConverter.isStarted());
    }

    /**
     * The {@code toString()} method of the base class is expected to contain
     * the simple class name. This is a lightweight sanity check that the
     * inheritance chain does not break {@code Object#toString()}.
     */
    @Test
    public void toString_containsClassName() {
        String description = blueConverter.toString();
        assertThat(description, containsString(BlueCompositeConverter.class.getSimpleName()));
    }
}
