package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_isCaseSensitive_Test {

    private Context context;
    private Matcher matcher;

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

    private static Stream<Arguments> lifecycleProvider() {
        return Stream.of(
                Arguments.of(true),
                Arguments.of(false)
        );
    }

    @Test
    void defaultCaseSensitiveIsTrue() {
        assertTrue(matcher.isCaseSensitive(),
                "Matcher should be case‑sensitive by default");
    }

    @Test
    void setCaseSensitiveTrueReflectsInGetter() {
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive(),
                "Matcher should report case‑sensitive when set to true");
    }

    @Test
    void setCaseSensitiveFalseReflectsInGetter() {
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(),
                "Matcher should report case‑insensitive when set to false");
    }

    @Test
    void toggleCaseSensitivityBackToTrue() {
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(),
                "After setting false, isCaseSensitive() must return false");
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive(),
                "After toggling back to true, isCaseSensitive() must return true");
    }

    @ParameterizedTest(name = "[{index}] start/stop keep caseSensitive={0}")
    @MethodSource("lifecycleProvider")
    void lifecycleDoesNotChangeCaseSensitive(boolean initialSetting) {
        matcher.setCaseSensitive(initialSetting);
        assertEquals(initialSetting, matcher.isCaseSensitive(),
                "Pre‑condition failed: matcher should start with the expected flag");

        matcher.start();
        matcher.stop();

        assertEquals(initialSetting, matcher.isCaseSensitive(),
                "Lifecycle methods must not alter caseSensitive flag");
    }

    @Test
    void repeatedSetCaseSensitiveFalseKeepsFalse() {
        matcher.setCaseSensitive(false);
        matcher.setCaseSensitive(false);
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(),
                "Multiple setCaseSensitive(false) calls should leave flag false");
    }

    @Test
    void repeatedSetCaseSensitiveTrueKeepsTrue() {
        matcher.setCaseSensitive(true);
        matcher.setCaseSensitive(true);
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive(),
                "Multiple setCaseSensitive(true) calls should leave flag true");
    }
}