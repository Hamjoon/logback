package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ForegroundCompositeConverterBaseTest {

    /**
     * A concrete implementation of the abstract {@link ForegroundCompositeConverterBase}
     * used only for testing. The foreground colour code returned depends on the
     * supplied event string:
     * <ul>
     *   <li>"RED"  → returns {@code ANSIConstants.RED_FG} (if defined) otherwise "31"</li>
     *   <li>"EMPTY" → returns an empty string</li>
     *   <li>"NULL" → returns {@code null}</li>
     *   <li>any other value → returns a generic colour code "99"</li>
     * </ul>
     */
    private static class TestForegroundCompositeConverter extends ForegroundCompositeConverterBase<String> {

        @Override
        protected String getForegroundColorCode(String event) {
            if ("RED".equals(event)) {
                // Use a known colour code; if the constant does not exist we fall back to the literal.
                try {
                    return (String) ANSIConstants.class.getField("RED_FG").get(null);
                } catch (Exception e) {
                    return "31"; // standard ANSI red foreground
                }
            } else if ("EMPTY".equals(event)) {
                return "";
            } else if ("NULL".equals(event)) {
                return null;
            }
            return "99"; // a dummy colour code for all other cases
        }

        /** expose the protected {@code transform} method for the tests */
        public String applyTransform(String event, String in) {
            return transform(event, in);
        }
    }

    /** Helper to build the expected default‑reset suffix used by the class under test. */
    private static String defaultResetSuffix() {
        return ANSIConstants.ESC_START + ANSIConstants.RESET + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END;
    }

    /** Helper to build the full expected string given a colour code and the message. */
    private static String buildExpected(String colourCode, String message) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSIConstants.ESC_START);
        sb.append(colourCode);
        sb.append(ANSIConstants.ESC_END);
        sb.append(message);
        sb.append(defaultResetSuffix());
        return sb.toString();
    }

    /** --------------------------------------------------------------
     *  1️⃣  Basic functionality test – normal event and normal message
     *  --------------------------------------------------------------
     */
    @Test
    public void testTransform_basicCase() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String result = converter.applyTransform("RED", "Hello World");

        String expected = buildExpected("31", "Hello World");
        assertThat(result, is(expected));
    }

    /** --------------------------------------------------------------
     *  2️⃣  Empty input string – the colour codes and suffix must still be present
     *  --------------------------------------------------------------
     */
    @Test
    public void testTransform_emptyMessage() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String result = converter.applyTransform("RED", "");

        String expected = buildExpected("31", "");
        assertThat(result, is(expected));
    }

    /** --------------------------------------------------------------
     *  3️⃣  Null input string – {@link StringBuilder#append(Object)} converts null to
     *       the literal "null". The test verifies that behaviour.
     *  --------------------------------------------------------------
     */
    @Test
    public void testTransform_nullMessage() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String result = converter.applyTransform("RED", null);

        String expected = buildExpected("31", "null");
        assertThat(result, is(expected));
    }

    /** --------------------------------------------------------------
     *  4️⃣  getForegroundColorCode returns an empty string – the ESC sequences
     *       should still be emitted (i.e. ESC_START + ESC_END) and the message
     *       must follow directly.
     *  --------------------------------------------------------------
     */
    @Test
    public void testTransform_emptyColourCode() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String result = converter.applyTransform("EMPTY", "msg");

        String expected = buildExpected("", "msg");
        assertThat(result, is(expected));
    }

    /** --------------------------------------------------------------
     *  5️⃣  getForegroundColorCode returns {@code null} – the StringBuilder will
     *       append the literal "null". The test confirms this edge case.
     *  --------------------------------------------------------------
     */
    @Test
    public void testTransform_nullColourCode() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        String result = converter.applyTransform("NULL", "msg");

        String expected = buildExpected("null", "msg");
        assertThat(result, is(expected));
    }

    /** --------------------------------------------------------------
     *  6️⃣  Verify that the constant {@code SET_DEFAULT_COLOR} used internally
     *       matches the composition of the ANSI constants.
     *  --------------------------------------------------------------
     */
    @Test
    public void testSetDefaultColorConstant() throws Exception {
        // Use reflection to obtain the private static constant from the class under test
        java.lang.reflect.Field field = ForegroundCompositeConverterBase.class.getDeclaredField("SET_DEFAULT_COLOR");
        field.setAccessible(true);
        String actual = (String) field.get(null);
        assertThat(actual, is(defaultResetSuffix()));
    }

    /** --------------------------------------------------------------
     *  7️⃣  Ensure that the protected {@code transform} method never returns
     *       {@code null} regardless of the inputs.
     *  --------------------------------------------------------------
     */
    @Test
    public void testTransform_neverNull() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();
        assertNotNull(converter.applyTransform(null, null));
        assertNotNull(converter.applyTransform("ANY", null));
        assertNotNull(converter.applyTransform(null, "any"));
    }
}
