package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;

/**
 * Tests the {@code start()} method of {@link ReplacingCompositeConverter}.
 */
public class ReplacingCompositeConverter_start_1_SBTest {

    /**
     * Concrete subclass that lets us inject an option list and capture error messages.
     */
    private static class TestReplacingCompositeConverter extends ReplacingCompositeConverter<Object> {
        private final List<String> optionList;
        private final List<String> errors = new ArrayList<>();

        TestReplacingCompositeConverter(List<String> optionList) {
            this.optionList = optionList;
        }

        @Override
        protected List<String> getOptionList() {
            return optionList;
        }

        @Override
        public void addError(String msg) {   // changed to public to match ContextAware's signature
            errors.add(msg);
        }

        /** expose captured errors for assertions */
        List<String> getErrors() {
            return errors;
        }

        /** expose the fields that start() initialises */
        String getRegex() {
            return regex;
        }

        Pattern getPattern() {
            return pattern;
        }

        String getReplacement() {
            return replacement;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. option list is null -> should add an error
        // -------------------------------------------------
        TestReplacingCompositeConverter cNull = new TestReplacingCompositeConverter(null);
        cNull.start();
        assertEquals(1, cNull.getErrors().size());
        assertTrue(cNull.getErrors().get(0).contains("at least two options are expected whereas you have declared none"));
        assertNull(cNull.getRegex());
        assertNull(cNull.getPattern());
        assertNull(cNull.getReplacement());

        // -------------------------------------------------
        // 2. option list has only one element -> should add an error
        // -------------------------------------------------
        List<String> oneOption = new ArrayList<>();
        oneOption.add("onlyOne");
        TestReplacingCompositeConverter cOne = new TestReplacingCompositeConverter(oneOption);
        cOne.start();
        assertEquals(1, cOne.getErrors().size());
        assertTrue(cOne.getErrors().get(0).contains("at least two options are expected whereas you have declared only 1"));
        assertNull(cOne.getRegex());
        assertNull(cOne.getPattern());
        assertNull(cOne.getReplacement());

        // -------------------------------------------------
        // 3. option list has two (or more) elements -> should initialise fields
        // -------------------------------------------------
        List<String> twoOptions = new ArrayList<>();
        twoOptions.add("\\d+");          // regex
        twoOptions.add("NUM");           // replacement
        TestReplacingCompositeConverter cTwo = new TestReplacingCompositeConverter(twoOptions);
        cTwo.start();

        // No errors should have been recorded
        assertTrue(cTwo.getErrors().isEmpty());

        // The fields must be correctly initialised
        assertEquals("\\d+", cTwo.getRegex());
        assertNotNull(cTwo.getPattern());
        assertEquals("\\d+", cTwo.getPattern().pattern());
        assertEquals("NUM", cTwo.getReplacement());

        // The converter should be started (the parent start() sets the started flag)
        assertTrue(cTwo.isStarted());
    }
}
