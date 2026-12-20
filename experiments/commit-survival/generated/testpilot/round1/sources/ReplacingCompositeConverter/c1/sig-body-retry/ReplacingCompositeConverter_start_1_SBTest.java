package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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

        /* -----------------------------------------------------------------
         *  Overridden infrastructure
         * ----------------------------------------------------------------- */

        @Override
        protected List<String> getOptionList() {
            return optionList;
        }

        /** Must be public to correctly override the method in {@link DynamicConverter}. */
        @Override
        public void setOptionList(List<String> optionList) {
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

        /* -----------------------------------------------------------------
         *  Accessors for the fields that {@code start()} initialises
         * ----------------------------------------------------------------- */

        String getRegex() {
            return this.regex;
        }

        Pattern getPattern() {
            return this.pattern;
        }

        String getReplacement() {
            return this.replacement;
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
