package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito not used but kept to match the template
@ExtendWith(MockitoExtension.class)
class Matcher_isCaseSensitive_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references
        matcher = null;
        context = null;
    }

    @Test
    void defaultCaseSensitiveIsTrue() {
        // Given: a newly created Matcher (no explicit case‑sensitivity configuration)
        // When: we query its case‑sensitivity flag
        boolean result = matcher.isCaseSensitive();
        // Then: the default should be true
        assertTrue(result, "Matcher should be case‑sensitive by default");
    }

    @Test
    void setCaseSensitiveTrueReflectsInGetter() {
        // Given: a Matcher where case‑sensitivity is explicitly set to true
        matcher.setCaseSensitive(true);
        // When: we query the flag
        boolean result = matcher.isCaseSensitive();
        // Then: the getter must return true
        assertTrue(result, "Matcher should report case‑sensitive when set to true");
    }

    @Test
    void setCaseSensitiveFalseReflectsInGetter() {
        // Given: a Matcher where case‑sensitivity is explicitly set to false
        matcher.setCaseSensitive(false);
        // When: we query the flag
        boolean result = matcher.isCaseSensitive();
        // Then: the getter must return false
        assertFalse(result, "Matcher should report not case‑sensitive when set to false");
    }

    @Test
    void togglingCaseSensitiveMultipleTimesReflectsLastSetting() {
        // Given: a Matcher where case‑sensitivity is toggled multiple times
        // first set to true
        matcher.setCaseSensitive(true);
        // then set to false
        matcher.setCaseSensitive(false);
        // When: we query the flag after the last change
        boolean result = matcher.isCaseSensitive();
        // Then: the getter must reflect the most recent value (false)
        assertFalse(result, "After toggling true then false, Matcher should report not case‑sensitive");
    }
}
