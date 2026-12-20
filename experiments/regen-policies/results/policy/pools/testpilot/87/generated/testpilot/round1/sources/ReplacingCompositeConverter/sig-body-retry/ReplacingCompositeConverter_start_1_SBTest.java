package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Tests the {@code start()} method of {@link ReplacingCompositeConverter}.
 * The test covers the three logical branches:
 * <ul>
 *   <li>no options (null)</li>
 *   <li>fewer than two options</li>
 *   <li>valid options (at least two)</li>
 * </ul>
 */
public class ReplacingCompositeConverter_start_1_SBTest {

    /**
     * A concrete subclass that exposes the protected state of
     * {@link ReplacingCompositeConverter} and captures error messages.
     */
    private static class TestReplacingCompositeConverter extends ReplacingCompositeConverter<Object> {
        List<String> optionList;
        final List<String> errors = new ArrayList<>();

        @Override
        public List<String> getOptionList() {
            return optionList;
        }

        @Override
        public void addError(String msg) {   // made public to match ContextAware signature
            errors.add(msg);
        }

        // accessors for verification
        String getRegex() { return regex; }
        Pattern getPattern() { return pattern; }
        String getReplacement() { return replacement; }
        List<String> getErrors() { return errors; }
    }

    @Test
    public void testStart() {
        // 1) No options (null)
        TestReplacingCompositeConverter c1 = new TestReplacingCompositeConverter();
        c1.optionList = null;
        c1.start();
        assertEquals(1, c1.getErrors().size());
        assertThat(c1.getErrors().get(0),
                org.hamcrest.Matchers.containsString("at least two options are expected whereas you have declared none"));
        assertNull(c1.getRegex());
        assertNull(c1.getPattern());
        assertNull(c1.getReplacement());
        assertFalse(c1.isStarted());

        // 2) Fewer than two options
        TestReplacingCompositeConverter c2 = new TestReplacingCompositeConverter();
        c2.optionList = Collections.singletonList("onlyOne");
        c2.start();
        assertEquals(1, c2.getErrors().size());
        assertThat(c2.getErrors().get(0),
                org.hamcrest.Matchers.containsString("at least two options are expected whereas you have declared only 1"));
        assertNull(c2.getRegex());
        assertNull(c2.getPattern());
        assertNull(c2.getReplacement());
        assertFalse(c2.isStarted());

        // 3) Valid options (two or more)
        TestReplacingCompositeConverter c3 = new TestReplacingCompositeConverter();
        c3.optionList = Arrays.asList("a(b)c", "XYZ");
        c3.start();
        // No errors should be recorded
        assertTrue(c3.getErrors().isEmpty());
        // Fields must be populated correctly
        assertEquals("a(b)c", c3.getRegex());
        assertNotNull(c3.getPattern());
        assertEquals("XYZ", c3.getReplacement());
        // The converter should be marked as started (super.start() was invoked)
        assertTrue(c3.isStarted());
    }
}
