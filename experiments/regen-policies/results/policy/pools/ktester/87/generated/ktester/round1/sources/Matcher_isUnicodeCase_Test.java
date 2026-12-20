package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Matcher_isUnicodeCase_Test {

    private static Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and Matcher for each test case
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("unicodeCaseMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        matcher = null;
        context = null;
    }

    @Test
    void defaultUnicodeCaseIsFalse() {
        // GIVEN a freshly created Matcher (unicodeCase defaults to false)
        // WHEN we query the flag
        boolean result = matcher.isUnicodeCase();
        // THEN it should be false
        assertFalse(result, "unicodeCase should be false by default");
    }

    @Test
    void setUnicodeCaseToTrue() {
        // GIVEN a Matcher with unicodeCase explicitly set to true
        matcher.setUnicodeCase(true);
        // WHEN we query the flag
        boolean result = matcher.isUnicodeCase();
        // THEN it should reflect the new value
        assertTrue(result, "unicodeCase should be true after setUnicodeCase(true)");
    }

    @Test
    void toggleUnicodeCase() {
        // GIVEN a Matcher where we first enable and then disable unicodeCase
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "unicodeCase should be true after first set");
        matcher.setUnicodeCase(false);
        // WHEN we query again
        boolean result = matcher.isUnicodeCase();
        // THEN it should be false
        assertFalse(result, "unicodeCase should be false after setUnicodeCase(false)");
    }
}
