package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class Matcher_start_3_SBTest {

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // 1) name is missing -> should add an error and not start
        // ------------------------------------------------------------
        Matcher matcherNoName = Mockito.spy(new Matcher());
        matcherNoName.setRegex(".*");               // any regex is fine
        matcherNoName.start();

        // verify that the proper error message was logged
        Mockito.verify(matcherNoName).addError("All Matcher objects must be named");
        // matcher must not be marked as started
        assertFalse(((LifeCycle) matcherNoName).isStarted());

        // ------------------------------------------------------------
        // 2) regex is syntactically invalid -> should add an error and not start
        // ------------------------------------------------------------
        Matcher matcherBadRegex = Mockito.spy(new Matcher());
        matcherBadRegex.setName("badRegex");
        matcherBadRegex.setRegex("[");               // illegal regex
        matcherBadRegex.start();

        // the error message contains the offending regex; we only check the prefix
        Mockito.verify(matcherBadRegex).addError(Mockito.matches(
                "Failed to compile regex \\[\\[\\]\\].*"));
        assertFalse(((LifeCycle) matcherBadRegex).isStarted());

        // ------------------------------------------------------------
        // 3) correct configuration -> matcher should start and compile pattern
        // ------------------------------------------------------------
        Matcher matcherOk = new Matcher();
        matcherOk.setName("okMatcher");
        matcherOk.setRegex("a*b");
        matcherOk.setCaseSensitive(false);
        matcherOk.setCanonEq(true);
        matcherOk.setUnicodeCase(true);
        matcherOk.start();

        // matcher must be started
        assertTrue(((LifeCycle) matcherOk).isStarted());

        // pattern field is private; obtain it via reflection
        Field patternField = Matcher.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Pattern compiledPattern = (Pattern) patternField.get(matcherOk);
        assertNotNull(compiledPattern);
        // verify that the flags correspond to the configuration
        int expectedFlags = 0;
        expectedFlags |= Pattern.CASE_INSENSITIVE; // caseSensitive == false
        expectedFlags |= Pattern.CANON_EQ;          // canonEq == true
        expectedFlags |= Pattern.UNICODE_CASE;      // unicodeCase == true
        assertEquals(expectedFlags, compiledPattern.flags());
    }
}
