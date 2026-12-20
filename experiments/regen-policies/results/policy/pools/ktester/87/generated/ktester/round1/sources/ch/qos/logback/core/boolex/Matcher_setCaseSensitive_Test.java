package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_setCaseSensitive_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialize a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        matcher = null;
        context = null;
    }

    /**
     * Verify that when case‑sensitivity is turned off, the matcher
     * treats upper‑case and lower‑case characters as equivalent.
     */
    @Test
    void caseInsensitiveMatching() throws Exception {
        // given
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.start();
        // then
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("tEst"));
        assertTrue(matcher.matches("tESt"));
        assertTrue(matcher.matches("TesT"));
    }

    /**
     * Verify that when case‑sensitivity is explicitly enabled,
     * the matcher respects the case of the input string.
     */
    @Test
    void caseSensitiveMatching() throws Exception {
        // given
        matcher.setRegex("test");
        matcher.setCaseSensitive(true);
        matcher.start();
        // then
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("tEst"));
        assertFalse(matcher.matches("tESt"));
        assertFalse(matcher.matches("TesT"));
        // Positive control – exact case should match
        assertTrue(matcher.matches("test"));
    }

    /**
     * Verify the default behaviour (case‑sensitive) when the setter
     * is never called.
     */
    @Test
    void defaultCaseSensitiveBehaviour() throws Exception {
        // given
        matcher.setRegex("test");
        // do NOT call setCaseSensitive – default is true
        matcher.start();
        // then
        assertFalse(matcher.matches("TEST"));
        assertTrue(matcher.matches("test"));
    }

    /**
     * The default value of {@code caseSensitive} must be {@code true}
     * before any call to {@link Matcher#setCaseSensitive(boolean)}.
     */
    @Test
    void defaultCaseSensitiveIsTrueWhenNeverSet() {
        // No setter invoked – we expect the default to be true
        assertTrue(matcher.isCaseSensitive(), "Default caseSensitive should be true before any setter call");
    }

    /**
     * Parameterised test that covers the various state‑transition scenarios
     * described in the JSON test cases.
     *
     * <p>Each row defines:
     * <ul>
     *   <li>pre – the value to set *before* the main operation;
     *       use {@code none} to indicate that no prior setter call is made.</li>
     *   <li>set – the value passed to {@code setCaseSensitive}</li>
     *   <li>expected – the value we expect {@code isCaseSensitive()} to return</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] pre={0}, set={1} → expected={2}")
    @CsvSource({ // Verify default (no prior call) → true (handled by separate test)
    // 1. Set false from default true, expect false
    "'none',false,false", // 2. Set true after having set false, expect true
    "false,true,true", // 3. Set true when already true, expect true (no side‑effects)
    "true,true,true", // 4. Set false when already false, expect false (no side‑effects)
    "false,false,false" })
    void setCaseSensitiveReflectsInGetter(String pre, boolean set, boolean expected) {
        // Arrange: optionally establish a pre‑condition
        if (!"none".equals(pre)) {
            matcher.setCaseSensitive(Boolean.parseBoolean(pre));
        }
        // Act: apply the value under test
        matcher.setCaseSensitive(set);
        // Assert: getter must reflect the most recent value
        assertEquals(expected, matcher.isCaseSensitive(), () -> String.format("After pre=%s and set=%s, isCaseSensitive() should be %s", pre, set, expected));
    }
}