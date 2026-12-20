package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldMagentaCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API exposure (inheritance from {@code CompositeConverter})</li>
 *   <li>the concrete implementation of {@code getForegroundColorCode}</li>
 *   <li>normal conversion flow with a child {@link Converter}</li>
 *   <li>edge‑cases such as a missing child, a child returning {@code null},
 *       and a {@code null} event object</li>
 *   <li>basic lifecycle handling (start / isStarted)</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete classes that are
 * available in the supplied API.
 */
public class BoldMagentaCompositeConverterTest {

    private static final String EXPECTED_COLOR_CODE = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;

    private BoldMagentaCompositeConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new BoldMagentaCompositeConverter<>();
    }

    /**
     * Helper {@link Converter} that returns a pre‑configured string.
     */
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

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * exact ANSI sequence defined by {@link ANSIConstants}.
     *
     * The method is protected, therefore reflection is used to invoke it.
     */
    @Test
    public void testGetForegroundColorCode_Reflection() throws Exception {
        Method m = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(converter, new Object());
        assertEquals("Foreground color code must be BOLD + MAGENTA_FG",
                EXPECTED_COLOR_CODE, result);
    }

    /**
     * Normal usage: a child converter produces a non‑null string.
     * The resulting output must start with the color code, contain the child
     * payload and (according to Logback's implementation) end with the ANSI
     * reset code.  Because the reset code is not part of the public contract,
     * we only assert the prefix and the presence of the payload.
     */
    @Test
    public void testConvert_WithValidChild() {
        String childMessage = "hello‑world";
        StubConverter child = new StubConverter(childMessage);

        // The child and the parent must be started before conversion.
        child.start();
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null when a child is present", result);
        assertTrue("Result must start with the expected ANSI color code",
                result.startsWith(EXPECTED_COLOR_CODE));
        assertTrue("Result must contain the child payload",
                result.contains(childMessage));
    }

    /**
     * Edge case: the converter has no child set.
     * According to the contract of {@link CompositeConverter}, {@code convert}
     * should return {@code null} when there is no child to delegate to.
     */
    @Test
    public void testConvert_NoChild() {
        converter.start(); // only the parent is started
        String result = converter.convert(new Object());
        assertNull("Result must be null when no child converter is configured", result);
    }

    /**
     * Edge case: the child converter returns {@code null}.
     * The parent should gracefully handle the null payload and still return a
     * non‑null string that contains only the color prefix (and possibly the reset
     * suffix).  We assert that no {@link NullPointerException} is thrown and that
     * the returned value starts with the color code.
     */
    @Test
    public void testConvert_ChildReturnsNull() {
        StubConverter child = new StubConverter(null);
        child.start();
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null even if child returns null", result);
        assertTrue("Result must start with the expected ANSI color code",
                result.startsWith(EXPECTED_COLOR_CODE));
    }

    /**
     * Edge case: a {@code null} event is passed to {@code convert}.
     * The implementation should not throw an exception; the child (if any) will
     * receive the {@code null} event as well.  The test mirrors the normal case
     * with a non‑null child.
     */
    @Test
    public void testConvert_NullEvent() {
        StubConverter child = new StubConverter("payload");
        child.start();
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert(null);

        assertNotNull("Result must not be null when event is null", result);
        assertTrue("Result must start with the expected ANSI color code",
                result.startsWith(EXPECTED_COLOR_CODE));
        assertTrue("Result must contain the child payload even for null event",
                result.contains("payload"));
    }

    /**
     * Verify the lifecycle methods defined by {@link LifeCycle}.
     */
    @Test
    public void testLifecycle() {
        assertFalse("Converter must be stopped initially", converter.isStarted());
        converter.start();
        assertTrue("Converter must be started after start()", converter.isStarted());
        converter.stop();
        assertFalse("Converter must be stopped after stop()", converter.isStarted());
    }
}
