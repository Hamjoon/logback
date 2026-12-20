package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
import java.lang.reflect.Field;
import java.util.regex.Pattern;

public class Matcher_start_3_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- Scenario 1: name is null ----------
        Matcher matcherNoName = Mockito.spy(new Matcher());

        // set private fields via reflection
        setField(matcherNoName, "name", null);
        setField(matcherNoName, "regex", "any");
        setField(matcherNoName, "caseSensitive", true);
        setField(matcherNoName, "canonEq", false);
        setField(matcherNoName, "unicodeCase", false);

        // invoke start()
        matcherNoName.start();

        // verify that an error about missing name was added
        Mockito.verify(matcherNoName).addError(eq("All Matcher objects must be named"));
        // start flag must remain false
        assertFalse((Boolean) getField(matcherNoName, "start"));

        // ---------- Scenario 2: invalid regex ----------
        Matcher matcherBadRegex = Mockito.spy(new Matcher());

        setField(matcherBadRegex, "name", "badRegexMatcher");
        setField(matcherBadRegex, "regex", "["); // invalid regex
        setField(matcherBadRegex, "caseSensitive", true);
        setField(matcherBadRegex, "canonEq", false);
        setField(matcherBadRegex, "unicodeCase", false);

        matcherBadRegex.start();

        // verify that an error about failing to compile the regex was added
        Mockito.verify(matcherBadRegex).addError(contains("Failed to compile regex"));
        // start flag must remain false
        assertFalse((Boolean) getField(matcherBadRegex, "start"));

        // ---------- Scenario 3: valid configuration ----------
        Matcher matcherValid = new Matcher();

        setField(matcherValid, "name", "validMatcher");
        setField(matcherValid, "regex", "a.*b");
        setField(matcherValid, "caseSensitive", false);
        setField(matcherValid, "canonEq", true);
        setField(matcherValid, "unicodeCase", true);

        matcherValid.start();

        // start flag must be true and pattern must be compiled
        assertTrue((Boolean) getField(matcherValid, "start"));
        Object patternObj = getField(matcherValid, "pattern");
        assertNotNull(patternObj);
        assertTrue(patternObj instanceof Pattern);
    }

    // Helper to set a private field via reflection
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = Matcher.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    // Helper to get a private field via reflection
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = Matcher.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
