package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit 4 test cases for {@link BoldGreenCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Basic functionality of {@code getForegroundColorCode}</li>
 *   <li>Behaviour of the protected {@code transform} method (via reflection)</li>
 *   <li>Behaviour of {@code convert} with and without a child converter</li>
 *   <li>Edge‑case handling such as {@code null} inputs</li>
 * </ul>
 */
public class BoldGreenCompositeConverterTest {

    /**
     * Helper converter that simply returns a pre‑defined string.
     */
    private static class FixedStringConverter<E> extends Converter<E> {
        private final String fixedResult;

        FixedStringConverter(String fixedResult) {
            this.fixedResult = fixedResult;
        }

        @Override
        public String convert(E event) {
            return fixedResult;
        }
    }

    /**
     * -----------------------------------------------------------------
     * 1. List of public methods (including inherited ones) of
     *    BoldGreenCompositeConverter<E>.
     * -----------------------------------------------------------------
     *
     * Inherited from {@link CompositeConverter}:
     *   - public String convert(E event)
     *   - public Converter<E> getChildConverter()
     *   - public void setChildConverter(Converter<E> child)
     *   - public String toString()
     *
     * Inherited from {@link DynamicConverter} (via FormattingConverter):
     *   - public void start()
     *   - public void stop()
     *   - public boolean isStarted()
     *   - public void setOptionList(java.util.List<String> optionList)
     *   - public String getFirstOption()
     *
     * Inherited from {@link LifeCycle} / {@link ContextAware}:
     *   - public void setContext(ch.qos.logback.core.Context context)
     *   - public ch.qos.logback.core.Context getContext()
     *   - public void addStatus(ch.qos.logback.core.status.Status status)
     *   - public void addInfo(String msg)
     *   - public void addInfo(String msg, Throwable ex)
     *   - public void addWarn(String msg)
     *   - public void addWarn(String msg, Throwable ex)
     *   - public void addError(String msg)
     *   - public void addError(String msg, Throwable ex)
     *
     * Declared/overridden in this class:
     *   - protected String getForegroundColorCode(E event)
     */

    /**
     * -----------------------------------------------------------------
     * 2. Basic test for the overridden method {@code getForegroundColorCode}
     * -----------------------------------------------------------------
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldGreen() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // The method is protected, but we can call it through reflection for a direct test.
        try {
            Method m = BoldGreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            String result = (String) m.invoke(converter, (Object) null);
            assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * -----------------------------------------------------------------
     * 3. Test the protected {@code transform} method (via reflection) with
     *    a normal non‑null input string.
     * -----------------------------------------------------------------
     */
    @Test
    public void testTransform_wrapsInputWithBoldGreenAndReset() throws Exception {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        Method transformMethod = BoldGreenCompositeConverter.class
                .getSuperclass() // ForegroundCompositeConverterBase
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "payload";
        String transformed = (String) transformMethod.invoke(converter, null, input);

        // Expected format: BOLD + GREEN_FG + input + ANSIConstants.DEFAULT
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + input + ANSIConstants.DEFAULT;
        assertEquals(expected, transformed);
    }

    /**
     * -----------------------------------------------------------------
     * 4. Edge‑case: {@code transform} with a {@code null} input string.
     *    The implementation should treat {@code null} as an empty string
     *    and still append the reset code.
     * -----------------------------------------------------------------
     */
    @Test
    public void testTransform_withNullInput_returnsOnlyColorCodes() throws Exception {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        Method transformMethod = BoldGreenCompositeConverter.class
                .getSuperclass()
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String transformed = (String) transformMethod.invoke(converter, null, null);

        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + ANSIConstants.DEFAULT;
        assertEquals(expected, transformed);
    }

    /**
     * -----------------------------------------------------------------
     * 5. Verify that {@code convert} correctly delegates to the child
     *    converter and wraps the result with the colour codes.
     * -----------------------------------------------------------------
     */
    @Test
    public void testConvert_withChildConverter_wrapsResult() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        // Child that simply returns the string "child-output"
        FixedStringConverter<Object> child = new FixedStringConverter<>("child-output");
        converter.setChildConverter(child);

        String result = converter.convert(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + "child-output" + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    /**
     * -----------------------------------------------------------------
     * 6. Edge‑case: {@code convert} when no child converter has been set.
     *    According to the contract of {@link CompositeConverter},
     *    a missing child should result in {@code null}.
     * -----------------------------------------------------------------
     */
    @Test
    public void testConvert_withoutChildConverter_returnsNull() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // Ensure no child is attached
        converter.setChildConverter(null);

        String result = converter.convert(null);
        assertNull("When no child converter is present, convert() should return null.", result);
    }

    /**
     * -----------------------------------------------------------------
     * 7. Edge‑case: Child converter returns {@code null}. The colour codes
     *    should still be applied, resulting in only the opening and reset
     *    codes concatenated.
     * -----------------------------------------------------------------
     */
    @Test
    public void testConvert_childReturnsNull_wrapsOnlyColorCodes() {
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();

        FixedStringConverter<Object> childReturningNull = new FixedStringConverter<>(null);
        converter.setChildConverter(childReturningNull);

        String result = converter.convert(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    /**
     * -----------------------------------------------------------------
     * 8. Verify that the public API signatures are as expected.
     *    This test uses reflection only to confirm method existence; it
     *    does not execute the methods.
     * -----------------------------------------------------------------
     */
    @Test
    public void testPublicMethodSignaturesExist() throws Exception {
        Class<?> cls = BoldGreenCompositeConverter.class;

        // convert(E)
        assertNotNull(cls.getMethod("convert", Object.class));

        // getChildConverter()
        assertNotNull(cls.getMethod("getChildConverter"));

        // setChildConverter(Converter<E>)
        assertNotNull(cls.getMethod("setChildConverter", Converter.class));

        // toString()
        assertNotNull(cls.getMethod("toString"));

        // LifeCycle methods
        assertNotNull(cls.getMethod("start"));
        assertNotNull(cls.getMethod("stop"));
        assertNotNull(cls.getMethod("isStarted"));

        // ContextAware methods
        assertNotNull(cls.getMethod("setContext", Context.class));
        assertNotNull(cls.getMethod("getContext"));
        assertNotNull(cls.getMethod("addStatus", Status.class));
        assertNotNull(cls.getMethod("addInfo", String.class));
        assertNotNull(cls.getMethod("addInfo", String.class, Throwable.class));
        assertNotNull(cls.getMethod("addWarn", String.class));
        assertNotNull(cls.getMethod("addWarn", String.class, Throwable.class));
        assertNotNull(cls.getMethod("addError", String.class));
        assertNotNull(cls.getMethod("addError", String.class, Throwable.class));

        // Option handling
        assertNotNull(cls.getMethod("setOptionList", java.util.List.class));
        assertNotNull(cls.getMethod("getFirstOption"));
    }
}
