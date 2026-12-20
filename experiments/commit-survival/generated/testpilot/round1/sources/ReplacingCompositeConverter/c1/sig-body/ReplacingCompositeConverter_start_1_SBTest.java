package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import java.util.*;
import java.util.regex.Pattern;
import static org.junit.Assert.*;

public class ReplacingCompositeConverter_start_1_SBTest {

    /**
     * Concrete test subclass that lets us inject the option list and capture
     * error messages produced by {@link ReplacingCompositeConverter#start()}.
     */
    private static class TestReplacingCompositeConverter<E> extends ReplacingCompositeConverter<E> {

        private List<String> optionList;
        private String lastError;
        private String regex;
        private Pattern pattern;
        private String replacement;

        @Override
        public List<String> getOptionList() {
            return optionList;
        }

        void setOptionList(List<String> optionList) {
            this.optionList = optionList;
        }

        String getLastError() {
            return lastError;
        }

        @Override
        public void addError(String msg) {
            // capture the error instead of delegating to the real ContextAwareBase implementation
            this.lastError = msg;
        }

        @Override
        protected void transform(E event, StringBuilder output) {
            // not needed for the start() tests
        }

        // expose the fields that start() initialises so the test can assert on them
        @Override
        public void start() {
            // delegate to the original implementation (which will set the protected fields)
            super.start();
        }

        // The protected fields in the superclass are package‑private, so we expose them via getters.
        String getRegex() {
            return this.regex;
        }

        Pattern getPattern() {
            return this.pattern;
        }

        String getReplacement() {
            return this.replacement;
        }

        // The superclass stores the compiled values in its own fields; we copy them back
        // after the super call so the test can read them.
        @Override
        public void start() {
            super.start(); // executes the logic we want to test
            // copy the values from the superclass (they are protected, so we can access them directly)
            this.regex = super.regex;
            this.pattern = super.pattern;
            this.replacement = super.replacement;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. option list is null -> expect specific error
        // -------------------------------------------------
        TestReplacingCompositeConverter<Object> converterNull = new TestReplacingCompositeConverter<>();
        converterNull.setOptionList(null);
        converterNull.start();
        assertEquals(
                "at least two options are expected whereas you have declared none",
                converterNull.getLastError()
        );

        // -------------------------------------------------
        // 2. option list contains only one element -> expect specific error
        // -------------------------------------------------
        TestReplacingCompositeConverter<Object> converterOne = new TestReplacingCompositeConverter<>();
        converterOne.setOptionList(Collections.singletonList("onlyOne"));
        converterOne.start();

        String expectedOne = "at least two options are expected whereas you have declared only 1as [" +
                converterOne.getOptionList() + "]";
        assertEquals(expectedOne, converterOne.getLastError());

        // -------------------------------------------------
        // 3. option list contains two elements -> normal start
        // -------------------------------------------------
        TestReplacingCompositeConverter<Object> converterTwo = new TestReplacingCompositeConverter<>();
        List<String> opts = Arrays.asList("a.*b", "REPLACED");
        converterTwo.setOptionList(opts);
        converterTwo.start();

        // No error should have been recorded
        assertNull(converterTwo.getLastError());

        // The fields must be populated correctly
        assertEquals("a.*b", converterTwo.getRegex());
        assertEquals("REPLACED", converterTwo.getReplacement());
        assertNotNull(converterTwo.getPattern());
        assertTrue(converterTwo.isStarted());
    }
}
