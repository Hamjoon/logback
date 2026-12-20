package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldCyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link BoldCyanCompositeConverter}.
 *
 * <p>The suite covers:</p>
 * <ul>
 *   <li>Extraction of the public API (only {@code convert(E)} is inherited as public).</li>
 *   <li>Basic functionality – the ANSI colour code returned by the protected
 *       {@code getForegroundColorCode(E)} method.</li>
 *   <li>Integration with the {@link CompositeConverter} machinery – i.e. that the
 *       converter correctly wraps the output of its child converter.</li>
 *   <li>Edge‑case handling:
 *       <ul>
 *         <li>converter invoked before {@link #start()} is called;</li>
 *         <li>no child converter set;</li>
 *         <li>null event argument;</li>
 *         <li>child converter returning {@code null} or an empty string.</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>All tests use real objects – no mocking – as required by the task.</p>
 */
public class BoldCyanCompositeConverterTest<E> {

    /** Instance of the class under test. */
    private BoldCyanCompositeConverter<Object> converter;

    /** Simple child converter that returns a pre‑defined string. */
    private static class StubConverter extends Converter<Object> {
        private final String payload;
        StubConverter(String payload) {
            this.payload = payload;
        }
        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    @Before
    public void setUp() {
        converter = new BoldCyanCompositeConverter<>();
        // The converter must be started before it is used – this mirrors the
        // lifecycle used by Logback itself.
        converter.start();
    }

    /**
     * Helper that invokes the protected {@code getForegroundColorCode} method
     * via reflection.
     */
    private String invokeGetForegroundColorCode(Object event) throws Exception {
        Method m = BoldCyanCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    // -------------------------------------------------------------------------
    // 1. Public API extraction (the only public method is inherited ``convert``)
    // -------------------------------------------------------------------------

    @Test
    public void testPublicConvertMethodIsAvailable() {
        // ``convert`` is declared in CompositeConverter and is public.
        // We simply verify that the method can be called without throwing.
        assertNull("convert(null) should return null when no child is set", converter.convert(null));
    }

    // -------------------------------------------------------------------------
    // 2. Basic test for the protected colour‑code method
    // -------------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsBoldCyan() throws Exception {
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        String actual = invokeGetForegroundColorCode(new Object());
        assertEquals("The colour code must be BOLD + CYAN_FG", expected, actual);
    }

    // -------------------------------------------------------------------------
    // 3. Integration tests – verify that child output is wrapped correctly
    // -------------------------------------------------------------------------

    @Test
    public void testConvertWrapsChildOutput() {
        String childMessage = "Hello‑World";
        converter.setChildConverter(new StubConverter(childMessage));

        String result = converter.convert(new Object());

        // The result must contain the child payload.
        assertNotNull("Result must not be null", result);
        assertTrue("Result must contain the child output", result.contains(childMessage));

        // It must start with the expected colour code.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertTrue("Result must start with the bold‑cyan prefix",
                result.startsWith(expectedPrefix));
    }

    // -------------------------------------------------------------------------
    // 4. Edge‑case and error‑scenario tests
    // -------------------------------------------------------------------------

    @Test
    public void testConvertBeforeStartReturnsNull() {
        BoldCyanCompositeConverter<Object> notStarted = new BoldCyanCompositeConverter<>();
        notStarted.setChildConverter(new StubConverter("msg"));
        // Do NOT call start()
        assertNull("convert() should return null if the converter is not started",
                notStarted.convert(new Object()));
    }

    @Test
    public void testConvertWithNoChildConverterReturnsNull() {
        // No child set – the base class typically returns null.
        assertNull("convert() should return null when child converter is absent",
                converter.convert(new Object()));
    }

    @Test
    public void testConvertWithNullEventDelegatesToChild() {
        String childMessage = "null‑event‑test";
        converter.setChildConverter(new StubConverter(childMessage));

        String result = converter.convert(null);

        assertNotNull("Result must not be null even when event is null", result);
        assertTrue("Result must contain the child payload", result.contains(childMessage));
        assertTrue("Result must start with the colour prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        // Child that deliberately returns null.
        converter.setChildConverter(new StubConverter(null));

        String result = converter.convert(new Object());

        // According to the contract of CompositeConverter, a null child
        // conversion yields null for the whole conversion.
        assertNull("Result should be null when child conversion yields null", result);
    }

    @Test
    public void testConvertWhenChildReturnsEmptyString() {
        converter.setChildConverter(new StubConverter(""));

        String result = converter.convert(new Object());

        // The colour code should still be present even if the payload is empty.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with the colour prefix", result.startsWith(expectedPrefix));
        // The rest of the string (after the prefix) may be empty or contain a reset code;
        // we simply ensure it does not contain the payload.
        assertEquals("Result should equal the prefix when payload is empty", expectedPrefix, result);
    }
}
