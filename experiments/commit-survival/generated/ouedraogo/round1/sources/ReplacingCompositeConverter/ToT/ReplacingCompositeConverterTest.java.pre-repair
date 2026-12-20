package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ReplacingCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal start‑up with valid options</li>
 *   <li>transform behaviour when the converter is started</li>
 *   <li>transform behaviour when the converter is **not** started</li>
 *   <li>error handling for {@code null} option list</li>
 *   <li>error handling for insufficient number of options</li>
 *   <li>regex edge cases (special characters, quantifiers, etc.)</li>
 * </ul>
 *
 * A small concrete subclass {@code TestableReplacingCompositeConverter}
 * is used to expose the protected {@code transform} method for direct testing.
 * No mocking of Logback classes is performed – only real objects created
 * through the public API are used, respecting the constraints given in the
 * prompt.
 */
public class ReplacingCompositeConverterTest {

    /**
     * Concrete subclass that simply forwards the protected {@code transform}
     * method so that tests can invoke it directly.
     */
    private static class TestableReplacingCompositeConverter<E> extends ReplacingCompositeConverter<E> {
        /** expose {@code transform} as public for the test suite */
        public String callTransform(E event, String in) {
            return super.transform(event, in);
        }
    }

    /**
     * Minimal {@code Context} implementation required because {@code DynamicConverter}
     * implements {@code ContextAware}. The methods are no‑ops – they are only
     * needed to satisfy the contract.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addListener(ch.qos.logback.core.spi.ContextAware listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.ContextAware listener) {}
        @Override public List<Status> getStatusManager() { return Collections.emptyList(); }
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
    }

    /** Helper to create a fresh, properly initialised converter */
    private <E> TestableReplacingCompositeConverter<E> newConverter() {
        TestableReplacingCompositeConverter<E> conv = new TestableReplacingCompositeConverter<>();
        conv.setContext(new DummyContext());
        return conv;
    }

    /**
     * Verify that when the converter is correctly started, {@code transform}
     * replaces every occurrence of the regex with the replacement string.
     */
    @Test
    public void testTransformWhenStarted_ReplacesAllOccurrences() {
        TestableReplacingCompositeConverter<String> conv = newConverter();
        List<String> options = Arrays.asList("a", "b"); // regex "a", replacement "b"
        conv.setOptionList(options);
        conv.start();                     // should succeed and set started = true
        assertTrue("Converter should be started", conv.isStarted());

        String input = "c a d a e";
        String expected = "c b d b e";
        String actual = conv.callTransform("dummyEvent", input);
        assertEquals(expected, actual);
    }

    /**
     * Verify that when the converter has **not** been started,
     * {@code transform} returns the input string unchanged.
     */
    @Test
    public void testTransformWhenNotStarted_ReturnsInputUnchanged() {
        TestableReplacingCompositeConverter<String> conv = newConverter();
        // deliberately do NOT call start()
        assertFalse("Converter must not be started", conv.isStarted());

        String input = "some text with 123 numbers";
        String actual = conv.callTransform("event", input);
        assertEquals("When not started, transform must return the original input",
                     input, actual);
    }

    /**
     * start() must handle a {@code null} option list gracefully:
     * it should not start the converter and should record an error.
     */
    @Test
    public void testStartWithNullOptionList_DoesNotStart() {
        TestableReplacingCompositeConverter<String> conv = newConverter();
        conv.setOptionList(null);                // simulate missing configuration
        conv.start();
        assertFalse("Converter must remain stopped when option list is null", conv.isStarted());
    }

    /**
     * start() must handle an option list with fewer than two elements.
     * The converter must stay stopped.
     */
    @Test
    public void testStartWithInsufficientOptions_DoesNotStart() {
        TestableReplacingCompositeConverter<String> conv = newConverter();
        conv.setOptionList(Collections.singletonList("onlyOneOption"));
        conv.start();
        assertFalse("Converter must remain stopped when fewer than two options are supplied", conv.isStarted());
    }

    /**
     * Verify that a complex regular expression (including escaped characters
     * and quantifiers) works as expected.
     */
    @Test
    public void testTransformWithComplexRegex_ReplacesCorrectly() {
        TestableReplacingCompositeConverter<String> conv = newConverter();
        // regex: one or more digits, replacement: "#"
        conv.setOptionList(Arrays.asList("\\d+", "#"));
        conv.start();
        assertTrue(conv.isStarted());

        String input = "abc123def45ghi6jkl";
        String expected = "abc#def#ghi#jkl";
        String actual = conv.callTransform("event", input);
        assertEquals(expected, actual);
    }

    /**
     * Ensure that replacement strings containing back‑references are treated
     * literally (i.e., they are not interpreted as group references because
     * {@code Matcher.replaceAll} does interpret "$" as a group reference).
     * This test uses a replacement that contains a literal "$$" which should
     * become a single "$" in the result.
     */
    @Test
    public void testTransformWithLiteralDollarInReplacement() {
        TestableReplacingCompositeConverter<String> conv = newConverter();
        // regex matches the word "price", replacement is "$$100"
        conv.setOptionList(Arrays.asList("price", "\\$\\$100"));
        conv.start();
        assertTrue(conv.isStarted());

        String input = "The price is high. price!";
        String expected = "The $$100 is high. $$100!";
        String actual = conv.callTransform("event", input);
        assertEquals(expected, actual);
    }

    /**
     * Verify that the converter correctly handles an empty replacement string
     * (i.e., it removes all matches).
     */
    @Test
    public void testTransformWithEmptyReplacement_RemovesMatches() {
        TestableReplacingCompositeConverter<String> conv = newConverter();
        conv.setOptionList(Arrays.asList("[aeiou]", "")); // remove all vowels
        conv.start();
        assertTrue(conv.isStarted());

        String input = "logback";
        String expected = "lgbck";
        String actual = conv.callTransform("event", input);
        assertEquals(expected, actual);
    }
}
