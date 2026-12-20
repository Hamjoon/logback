package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_shouldIgnoreForElementPath_Test {

    /**
     * Simple {@link Context} implementation used by the recorder.
     */
    private Context context;

    /**
     * Recorder instance created with the default {@link ElementPath}.
     */
    private TestRecorder defaultRecorder;

    /**
     * Recorder instance created with a custom {@link ElementPath}.
     */
    private TestRecorder customRecorder;

    /**
     * Helper subclass that exposes the protected {@code shouldIgnoreForElementPath}
     * method as a public one so that it can be exercised from the test code.
     */
    private static class TestRecorder extends SaxEventRecorder {

        TestRecorder(Context ctx) {
            super(ctx);
        }

        TestRecorder(Context ctx, ElementPath elementPath) {
            super(ctx, elementPath);
        }

        /**
         * Public wrapper for the protected method under test.
         */
        public boolean shouldIgnore(String tagName) {
            return super.shouldIgnoreForElementPath(tagName);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh context for every test to avoid cross‑test contamination.
        context = new ContextBase();
        // Recorder that uses the default (empty) ElementPath.
        defaultRecorder = new TestRecorder(context);
        // Recorder that uses a custom ElementPath containing a few dummy entries.
        ElementPath customPath = new ElementPath();
        // The actual content of the custom path is irrelevant for the current
        // implementation of shouldIgnoreForElementPath (it always returns false),
        // so we do not need to populate it.
        customRecorder = new TestRecorder(context, customPath);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify fields to help the garbage collector and to make
        // sure no state leaks between tests.
        context = null;
        defaultRecorder = null;
        customRecorder = null;
    }

    /**
     * Supplies the various tag name inputs described in the JSON test cases.
     * Each argument consists of:
     * <ul>
     *   <li>the tag name to pass to {@code shouldIgnore}</li>
     *   <li>the expected boolean result (always {@code false} in the current impl)</li>
     *   <li>a human‑readable description for the test report</li>
     * </ul>
     */
    private static Stream<Arguments> tagNameProvider() {
        return Stream.of(Arguments.of(null, false, "null tag name"), Arguments.of("", false, "empty string"), Arguments.of("configuration", false, "typical configuration element"), Arguments.of("   ", false, "whitespace‑only tag"), Arguments.of("veryLongTagNameWithMultipleSegmentsAndNumbers12345", false, "long, complex tag name"), Arguments.of("root/child/grandchild", false, "tag that looks like a path (contains slashes)"));
    }

    @Test
    void shouldIgnoreReturnsFalseForNullTag() {
        Assertions.assertFalse(defaultRecorder.shouldIgnore(null), "shouldIgnoreForElementPath should return false for a null tag name");
    }

    @Test
    void shouldIgnoreReturnsFalseForEmptyTag() {
        Assertions.assertFalse(defaultRecorder.shouldIgnore(""), "shouldIgnoreForElementPath should return false for an empty tag name");
    }

    @Test
    void shouldIgnoreReturnsFalseForArbitraryTag() {
        Assertions.assertFalse(defaultRecorder.shouldIgnore("anyTag"), "shouldIgnoreForElementPath should return false for any non‑null tag name");
        Assertions.assertFalse(defaultRecorder.shouldIgnore("configuration"), "shouldIgnoreForElementPath should return false for a tag that might appear in an ElementPath");
        Assertions.assertFalse(defaultRecorder.shouldIgnore("ignoreMe"), "shouldIgnoreForElementPath should return false even for a tag that matches a custom path entry");
    }

    @Test
    void customPathRecorderShouldIgnoreReturnsFalseForAllTags() {
        // Verify that the presence of a custom ElementPath does not affect the
        // current implementation (which always returns false).
        Assertions.assertFalse(customRecorder.shouldIgnore("configuration"));
        Assertions.assertFalse(customRecorder.shouldIgnore("appender"));
        Assertions.assertFalse(customRecorder.shouldIgnore("ignoreMe"));
        Assertions.assertFalse(customRecorder.shouldIgnore("someOtherTag"));
    }

    @Test
    void customPathRecorderShouldIgnoreHandlesNullAndEmptyGracefully() {
        Assertions.assertFalse(customRecorder.shouldIgnore(null));
        Assertions.assertFalse(customRecorder.shouldIgnore(""));
    }

    @ParameterizedTest(name = "[default] tag=''{2}'' → expected={1}")
    @MethodSource("tagNameProvider")
    void defaultRecorderShouldIgnoreReturnsFalse(String tagName, boolean expected, String description) {
        // Act
        boolean result = defaultRecorder.shouldIgnore(tagName);
        // Assert
        Assertions.assertEquals(expected, result, () -> "Default recorder: shouldIgnore returned %s for %s".formatted(result, description));
    }

    @ParameterizedTest(name = "[custom] tag=''{2}'' → expected={1}")
    @MethodSource("tagNameProvider")
    void customRecorderShouldIgnoreReturnsFalse(String tagName, boolean expected, String description) {
        // Act
        boolean result = customRecorder.shouldIgnore(tagName);
        // Assert
        Assertions.assertEquals(expected, result, () -> "Custom‑path recorder: shouldIgnore returned %s for %s".formatted(result, description));
    }

    @Test
    void explicitSanityChecksOnDefaultRecorder() {
        Assertions.assertFalse(defaultRecorder.shouldIgnore(null), "Explicit check: null tag should yield false");
        Assertions.assertFalse(defaultRecorder.shouldIgnore(""), "Explicit check: empty tag should yield false");
        Assertions.assertFalse(defaultRecorder.shouldIgnore("anyTag"), "Explicit check: arbitrary tag should yield false");
    }

    @Test
    void explicitSanityChecksOnCustomRecorder() {
        Assertions.assertFalse(customRecorder.shouldIgnore(null), "Explicit check: null tag should yield false even with custom path");
        Assertions.assertFalse(customRecorder.shouldIgnore(""), "Explicit check: empty tag should yield false even with custom path");
        Assertions.assertFalse(customRecorder.shouldIgnore("ignoreMe"), "Explicit check: tag matching a custom path entry should still yield false");
    }
}
