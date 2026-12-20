package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Tests for {@link ReplacingCompositeConverter#start()}.
 */
public class ReplacingCompositeConverter_start_1_SBTest {

    /**
     * Concrete subclass that lets the test control the option list.
     */
    static class TestConverter extends ReplacingCompositeConverter<Object> {
        // test‑controlled option list
        List<String> options;

        @Override
        protected List<String> getOptionList() {
            return options;
        }

        @Override
        protected String transform(Object event, String in) {
            // trivial implementation – not relevant for the start() tests
            return in;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) No options (null) → error about “none”
        // -------------------------------------------------
        TestConverter convNoOpts = new TestConverter();
        convNoOpts.options = null;
        TestConverter spyNoOpts = Mockito.spy(convNoOpts);
        spyNoOpts.start();

        Mockito.verify(spyNoOpts).addError(Mockito.contains("none"));
        assertFalse("Converter should not be started when options are null", spyNoOpts.isStarted());

        // -------------------------------------------------
        // 2) Only one option → error about “only 1”
        // -------------------------------------------------
        TestConverter convOneOpt = new TestConverter();
        convOneOpt.options = Collections.singletonList("onlyOne");
        TestConverter spyOneOpt = Mockito.spy(convOneOpt);
        spyOneOpt.start();

        Mockito.verify(spyOneOpt).addError(Mockito.contains("only 1"));
        assertFalse("Converter should not be started when fewer than two options are supplied",
                spyOneOpt.isStarted());

        // -------------------------------------------------
        // 3) Two or more options → proper initialisation
        // -------------------------------------------------
        TestConverter convValid = new TestConverter();
        convValid.options = Arrays.asList("a(b)c", "XYZ");
        TestConverter spyValid = Mockito.spy(convValid);
        spyValid.start();

        // No error should have been reported
        Mockito.verify(spyValid, Mockito.never()).addError(Mockito.anyString());

        // Converter must be started
        assertTrue("Converter should be started when valid options are supplied", spyValid.isStarted());

        // Fields must be populated correctly
        assertEquals("a(b)c", spyValid.regex);
        assertNotNull("Pattern must be compiled from the supplied regex", spyValid.pattern);
        // sanity‑check that the compiled pattern matches the regex string
        assertEquals(Pattern.compile("a(b)c").pattern(), spyValid.pattern.pattern());
        assertEquals("XYZ", spyValid.replacement);
    }
}
