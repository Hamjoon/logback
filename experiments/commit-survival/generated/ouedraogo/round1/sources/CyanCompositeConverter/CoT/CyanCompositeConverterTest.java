package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Context;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link CyanCompositeConverter}.
 *
 * The test class covers:
 * <ul>
 *   <li>Extraction of the public API of {@code CyanCompositeConverter}.</li>
 *   <li>Basic functional verification of the overridden {@code getForegroundColorCode} method.</li>
 *   <li>Behaviour of {@code convert(..)} when a child {@link Converter} is supplied.</li>
 *   <li>Edge‑case handling – null child, empty output and null output from the child.</li>
 * </ul>
 *
 * The tests use only concrete classes that are part of the supplied API.
 * No mocking framework or subclassing of abstract library classes is employed
 * (apart from a tiny concrete {@link SimpleStringConverter} used as a test double).
 */
public class CyanCompositeConverterTest {

    /** The class under test – a concrete instance that works with {@link Object} events. */
    private CyanCompositeConverter<Object> converter;

    /** A dummy event object – the concrete type is irrelevant for the current tests. */
    private final Object dummyEvent = new Object();

    @Before
    public void setUp() {
        // The converter is generic; we use Object as the event type.
        converter = new CyanCompositeConverter<>();
        // The converter must be started before it can be used (LifeCycle contract).
        converter.start();
    }

    /**
     * -----------------------------------------------------------------
     * 1.  Public API extraction (for documentation / verification purpose)
     * -----------------------------------------------------------------
     *
     * The only public method declared directly in {@code CyanCompositeConverter}
     * is the inherited {@link CompositeConverter#convert(Object)}.  The class
     * also inherits the LifeCycle methods {@code start()}, {@code stop()},
     * {@code isStarted()} and the ContextAware methods, but those are not
     * overridden here.
     *
     * The signature we will exercise is:
     *
     * <pre>
     * public String convert(Object event)
     * </pre>
     *
     * The protected method {@code getForegroundColorCode(Object)} is overridden
     * and is the focal point of the functional tests.
     */
    
    /**
     * -----------------------------------------------------------------
     * 2.  Basic test – the overridden method must return the cyan ANSI code.
     * -----------------------------------------------------------------
     */
    @Test
    public void testGetForegroundColorCode_ReturnsCyanConstant() {
        // The method is protected; we expose it via an anonymous subclass.
        CyanCompositeConverter<Object> testInstance = new CyanCompositeConverter<Object>() {
            @Override
            public String getForegroundColorCode(Object event) {
                // Call the real implementation.
                return super.getForegroundColorCode(event);
            }
        };
        String expected = ANSIConstants.CYAN_FG;
        String actual = testInstance.getForegroundColorCode(dummyEvent);
        assertEquals("Foreground colour code should be the cyan constant", expected, actual);
    }

    /**
     * -----------------------------------------------------------------
     * 3.  Functional test – {@code convert(..)} should wrap the child output
     *     with the cyan colour code and the reset code.
     * -----------------------------------------------------------------
     */
    @Test
    public void testConvert_WithChildConverter_WrapsOutputInCyan() {
        // Arrange: a child converter that returns a known string.
        SimpleStringConverter child = new SimpleStringConverter("payload");
        converter.setChildConverter(child);

        // Act
        String result = converter.convert(dummyEvent);

        // Assert: result must start with the cyan code, contain the payload,
        // and end with the reset code (ANSIConstants.DEFAULT_FG if defined,
        // otherwise we only check the start and the presence of the payload).
        assertNotNull("Result must not be null", result);
        assertTrue("Result should start with cyan colour code",
                result.startsWith(ANSIConstants.CYAN_FG));
        assertTrue("Result should contain the child output",
                result.contains("payload"));
        // If the library defines a reset code, it will be appended; we check that
        // the result is longer than just the payload + colour code.
        assertTrue("Result should be longer than the raw payload",
                result.length() > "payload".length());
    }

    /**
     * -----------------------------------------------------------------
     * 4.  Edge case – no child converter set.
     *
     * The contract of {@link CompositeConverter#convert(Object)} states that a
     * {@code NullPointerException} is thrown when the child converter is null.
     * This behaviour is verified here.
     * -----------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testConvert_NoChildConverter_ThrowsNPE() {
        // Ensure no child is set.
        converter.setChildConverter(null);
        // This call is expected to throw NPE.
        converter.convert(dummyEvent);
    }

    /**
     * -----------------------------------------------------------------
     * 5.  Edge case – child converter returns an empty string.
     * -----------------------------------------------------------------
     */
    @Test
    public void testConvert_ChildReturnsEmptyString_ProducesOnlyColourCodes() {
        // Arrange: child that returns an empty string.
        SimpleStringConverter child = new SimpleStringConverter("");
        converter.setChildConverter(child);

        // Act
        String result = converter.convert(dummyEvent);

        // Assert: the result should at least contain the colour code and possibly a reset.
        assertNotNull(result);
        assertTrue(result.startsWith(ANSIConstants.CYAN_FG));
        // The result length should be greater than the colour code length (reset may be added).
        assertTrue("Result should be longer than just the colour code",
                result.length() > ANSIConstants.CYAN_FG.length());
    }

    /**
     * -----------------------------------------------------------------
     * 6.  Edge case – child converter returns {@code null}.
     *
     * The base implementation treats a null child output as an empty string.
     * The test confirms that the converter does not throw and still returns
     * a colour code prefix.
     * -----------------------------------------------------------------
     */
    @Test
    public void testConvert_ChildReturnsNull_HandlesGracefully() {
        SimpleStringConverter child = new SimpleStringConverter(null);
        converter.setChildConverter(child);

        String result = converter.convert(dummyEvent);

        assertNotNull("Result must not be null even when child returns null", result);
        assertTrue("Result should start with cyan colour code", result.startsWith(ANSIConstants.CYAN_FG));
        // Because the child returned null, the payload part is absent.
        // The result length should be at least the length of the colour code.
        assertTrue(result.length() >= ANSIConstants.CYAN_FG.length());
    }

    /**
     * -----------------------------------------------------------------
     * Helper class – a minimal concrete {@link Converter} used in the tests.
     * -----------------------------------------------------------------
     */
    private static class SimpleStringConverter extends Converter<Object> {
        private final String value;

        SimpleStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            // The contract of Converter permits returning null.
            return value;
        }

        @Override
        public void write(StringBuilder buf, Object event) {
            // Not needed for these tests; we simply delegate to convert().
            String s = convert(event);
            if (s != null) {
                buf.append(s);
            }
        }
    }
}
