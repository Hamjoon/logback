package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_getRegex_Test{

    private Context context;
    private Matcher matcher;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void regexShouldBeNullWhenNotSet() {
        assertNull(matcher.getRegex(),
                "The regex field should be null before any setter is invoked.");
    }

    @Test
    void setRegexShouldBeReturnedByGetRegex() {
        String expected = "abc.*def";
        matcher.setRegex(expected);
        assertEquals(expected, matcher.getRegex(),
                "getRegex() should return the value previously set via setRegex().");
    }

    @Test
    void getRegexShouldReturnSameInstanceAfterStart() {
        String pattern = "^test\\d+$";
        matcher.setRegex(pattern);
        matcher.start(); // start may compile the pattern internally but should not alter the stored string
        assertEquals(pattern, matcher.getRegex(),
                "The regex string should remain unchanged after calling start().");
    }
}