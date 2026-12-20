package ch.qos.logback.core.pattern;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests the {@link FormattingConverter#write(java.lang.Appendable, Object)} method.
 *
 * <p>The original test used the {@code FormattingInfo} class directly, but in the
 * version of Logback available in the execution environment that class is not
 * public.  To keep the test portable we create and configure {@code FormattingInfo}
 * instances via reflection and inject them into the converter.</p>
 */
public class FormattingConverter_write_3_SBTest {

    /** Simple concrete {@link FormattingConverter} that returns a pre‑configured string. */
    private static class TestConverter extends FormattingConverter<String> {
        private final String result;

        TestConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    /** Helper that creates a {@code FormattingInfo} instance via reflection. */
    private static Object newFormattingInfo(int min, int max) throws Exception {
        Class<?> fiClass = Class.forName("ch.qos.logback.core.pattern.parser.FormattingInfo");
        java.lang.reflect.Constructor<?> ctor = fiClass.getDeclaredConstructor(int.class, int.class);
        ctor.setAccessible(true);
        return ctor.newInstance(min, max);
    }

    /** Helper that invokes {@code setLeftTruncate(boolean)} on a {@code FormattingInfo}. */
    private static void setLeftTruncate(Object fi, boolean leftTruncate) throws Exception {
        java.lang.reflect.Method m = fi.getClass().getMethod("setLeftTruncate", boolean.class);
        m.invoke(fi, leftTruncate);
    }

    /** Helper that invokes {@code setLeftPad(boolean)} on a {@code FormattingInfo}. */
    private static void setLeftPad(Object fi, boolean leftPad) throws Exception {
        java.lang.reflect.Method m = fi.getClass().getMethod("setLeftPad", boolean.class);
        m.invoke(fi, leftPad);
    }

    /** Helper that injects a {@code FormattingInfo} instance into a {@code FormattingConverter}. */
    private static void injectFormattingInfo(FormattingConverter<?> converter, Object fi) throws Exception {
        java.lang.reflect.Field f = FormattingConverter.class.getDeclaredField("formattingInfo");
        f.setAccessible(true);
        f.set(converter, fi);
    }

    @Test
    public void testWrite() throws Exception {
        // 1. No FormattingInfo – should just append the converted string.
        {
            TestConverter c = new TestConverter("hello");
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("hello", sb.toString());
        }

        // 2. Converted value is null and a minimum width is set – should pad with spaces.
        {
            TestConverter c = new TestConverter(null);
            Object fi = newFormattingInfo(4, Integer.MAX_VALUE); // min=4, max=MAX
            injectFormattingInfo(c, fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("    ", sb.toString()); // four spaces
        }

        // 3. String longer than max, leftTruncate = false – keep leftmost characters.
        {
            TestConverter c = new TestConverter("abcdef");
            Object fi = newFormattingInfo(0, 3); // min=0, max=3
            setLeftTruncate(fi, false);
            injectFormattingInfo(c, fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("abc", sb.toString());
        }

        // 4. String longer than max, leftTruncate = true – keep rightmost characters.
        {
            TestConverter c = new TestConverter("abcdef");
            Object fi = newFormattingInfo(0, 3);
            setLeftTruncate(fi, true);
            injectFormattingInfo(c, fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("def", sb.toString());
        }

        // 5. String shorter than min, leftPad = true – pad on the left.
        {
            TestConverter c = new TestConverter("ab");
            Object fi = newFormattingInfo(5, Integer.MAX_VALUE); // min=5
            setLeftPad(fi, true);
            injectFormattingInfo(c, fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("   ab", sb.toString()); // three spaces before "ab"
        }

        // 6. String shorter than min, leftPad = false – pad on the right.
        {
            TestConverter c = new TestConverter("ab");
            Object fi = newFormattingInfo(5, Integer.MAX_VALUE);
            setLeftPad(fi, false);
            injectFormattingInfo(c, fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("ab   ", sb.toString()); // three spaces after "ab"
        }

        // 7. String length within min‑max bounds – should be appended unchanged.
        {
            TestConverter c = new TestConverter("abcd");
            Object fi = newFormattingInfo(2, 5); // min=2, max=5
            injectFormattingInfo(c, fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("abcd", sb.toString());
        }
    }
}
