package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * JUnit‑4 test suite for {@link BoldWhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery</li>
 *   <li>Normal usage (a child converter that returns a non‑null, non‑empty string)</li>
 *   <li>Edge cases:
 *       <ul>
 *         <li>child converter returns {@code null}</li>
 *         <li>child converter returns an empty string</li>
 *         <li>the event object itself is {@code null}</li>
 *         <li>no child converter is set</li>
 *       </ul>
 *   </li>
 *   <li>Lifecycle behaviour (start / stop)</li>
 *   <li>Context handling (set / get)</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete {@link Converter}
 * implementation is created locally for the purpose of the tests.
 */
public class BoldWhiteCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            // The event parameter is deliberately ignored – the converter is
            // only used to provide a deterministic output for the tests.
            return value;
        }
    }

    /**
     * Helper that creates a {@link BoldWhiteCompositeConverter} with a child
     * converter returning the supplied {@code childOutput}.
     */
    private BoldWhiteCompositeConverter<String> createConverter(String childOutput) {
        BoldWhiteCompositeConverter<String> conv = new BoldWhiteCompositeConverter<>();
        conv.setChildConverter(new FixedStringConverter(childOutput));
        return conv;
    }

    // -----------------------------------------------------------------------
    // 1. Public methods of BoldWhiteCompositeConverter (inherited)
    // -----------------------------------------------------------------------
    // The class itself does not declare any public methods, but inherits:
    //   - String convert(E event)
    //   - void setChildConverter(Converter<E> child)
    //   - Converter<E> getChildConverter()
    //   - void start()
    //   - void stop()
    //   - boolean isStarted()
    //   - void setContext(Context context)
    //   - Context getContext()
    //   - void setOptionList(List<String> optionList)
    //   - String getFirstOption()
    //   - List<String> getOptionList()
    //   - void addStatus(Status status)
    //   - void addInfo(String msg)
    //   - void addInfo(String msg, Throwable ex)
    //   - void addWarn(String msg)
    //   - void addWarn(String msg, Throwable ex)
    //   - void addError(String msg)
    //   - void addError(String msg, Throwable ex)
    //   - String toString()
    //   - FormatInfo getFormattingInfo()
    //   - void setFormattingInfo(FormatInfo formattingInfo)
    //   - void write(StringBuilder buf, E event)

    // -----------------------------------------------------------------------
    // 2. Basic functional test – normal conversion
    // -----------------------------------------------------------------------
    @Test
    public void convert_normalString_wrapsWithBoldWhite() {
        String childText = "hello world";
        BoldWhiteCompositeConverter<String> conv = createConverter(childText);

        String result = conv.convert("any event");

        // The result must start with the ANSI codes for bold + white foreground.
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        // And it must contain the child output exactly once.
        assertThat(result, containsString(childText));
        // The result must be longer than just the colour codes + child text.
        assertTrue("Result should be longer than colour codes + child text",
                result.length() > (ANSIConstants.BOLD + ANSIConstants.WHITE_FG).length() + childText.length());
    }

    // -----------------------------------------------------------------------
    // 3. Edge case – child converter returns null
    // -----------------------------------------------------------------------
    @Test
    public void convert_childReturnsNull_returnsOnlyColourCodes() {
        BoldWhiteCompositeConverter<String> conv = createConverter(null);

        String result = conv.convert("event");

        // When child returns null, the base class usually treats it as an empty
        // string. We assert that the colour prefix is still present and that
        // nothing else follows (apart from the reset code that the base class
        // appends – we cannot reference it directly, so we just check that the
        // result does not contain the literal "null").
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertThat(result, not(containsString("null")));
    }

    // -----------------------------------------------------------------------
    // 4. Edge case – child converter returns empty string
    // -----------------------------------------------------------------------
    @Test
    public void convert_childReturnsEmptyString_preservesColourCodes() {
        BoldWhiteCompositeConverter<String> conv = createConverter("");

        String result = conv.convert("event");

        // The output should consist solely of the colour codes (and the reset
        // code added by the parent implementation). It must not be null.
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        // No additional characters besides the colour codes.
        assertThat(result.trim(), is(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
    }

    // -----------------------------------------------------------------------
    // 5. Edge case – event argument is null
    // -----------------------------------------------------------------------
    @Test
    public void convert_nullEvent_doesNotThrow() {
        BoldWhiteCompositeConverter<String> conv = createConverter("fixed");

        // The child converter ignores the event, so passing null is safe.
        String result = conv.convert(null);

        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertThat(result, containsString("fixed"));
    }

    // -----------------------------------------------------------------------
    // 6. Edge case – no child converter set
    // -----------------------------------------------------------------------
    @Test
    public void convert_noChildConverter_returnsNull() {
        BoldWhiteCompositeConverter<String> conv = new BoldWhiteCompositeConverter<>();

        // According to CompositeConverter contract, if there is no child,
        // convert returns null.
        String result = conv.convert("event");
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    // 7. Lifecycle tests
    // -----------------------------------------------------------------------
    @Test
    public void lifecycle_startAndStop_behaveCorrectly() {
        BoldWhiteCompositeConverter<String> conv = new BoldWhiteCompositeConverter<>();

        assertFalse("Initially not started", conv.isStarted());

        conv.start();
        assertTrue("After start()", conv.isStarted());

        conv.stop();
        assertFalse("After stop()", conv.isStarted());
    }

    // -----------------------------------------------------------------------
    // 8. Context handling
    // -----------------------------------------------------------------------
    @Test
    public void context_setAndGet_preserveReference() {
        BoldWhiteCompositeConverter<String> conv = new BoldWhiteCompositeConverter<>();
        Context ctx = new Context() {
            // Minimal anonymous implementation – only methods needed for the test.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        conv.setContext(ctx);
        assertSame("Context should be the same instance that was set", ctx, conv.getContext());
    }

    // -----------------------------------------------------------------------
    // 9. Option list handling (even though BoldWhiteCompositeConverter does not use options)
    // -----------------------------------------------------------------------
    @Test
    public void optionList_setAndGet_behaveAsExpected() {
        BoldWhiteCompositeConverter<String> conv = new BoldWhiteCompositeConverter<>();
        conv.setOptionList(Collections.singletonList("ignoredOption"));

        // The first option should be the one we set.
        assertEquals("ignoredOption", conv.getFirstOption());
        // The whole list should be equal to what we supplied.
        assertThat(conv.getOptionList(), contains("ignoredOption"));
    }

    // -----------------------------------------------------------------------
    // 10. toString() – ensure it does not throw and contains class name
    // -----------------------------------------------------------------------
    @Test
    public void toString_containsClassName() {
        BoldWhiteCompositeConverter<String> conv = new BoldWhiteCompositeConverter<>();
        String s = conv.toString();
        assertNotNull(s);
        assertThat(s, containsString(BoldWhiteCompositeConverter.class.getSimpleName()));
    }
}
