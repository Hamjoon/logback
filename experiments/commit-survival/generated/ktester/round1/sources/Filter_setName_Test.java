package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class Filter_setName_Test {

    private TestFilter filter;

    /**
     * A simple concrete subclass of {@link Filter} used only for testing.
     */
    private static class TestFilter extends Filter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // The decision is irrelevant for the setName tests.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps GC in larger test suites.
        filter = null;
    }

    @Test
    void setName_ShouldStoreGivenName() {
        // given
        String expectedName = "myFilter";
        // when
        filter.setName(expectedName);
        // then
        assertEquals(expectedName, filter.getName(), "The name set via setName should be returned by getName");
    }

    @Test
    void setName_WithNull_ShouldAllowNullName() {
        // given
        String expectedName = null;
        // when
        filter.setName(expectedName);
        // then
        assertNull(filter.getName(), "getName should return null when setName is invoked with null");
    }

    /**
     * Parameterized test covering the normal‑case scenarios described in the
     * JSON test specification:
     * <ul>
     *   <li>non‑empty string</li>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     *   <li>null (already covered above but exercised again for completeness)</li>
     * </ul>
     *
     * The {@code expected} column mirrors the value that {@code getName()}
     * should return after invoking {@code setName}.
     */
    @ParameterizedTest(name = "[{index}] setName({0}) → expected getName() = {1}")
    @CsvSource({ // name            , expected
    "'myFilter'        , 'myFilter'", // empty string
    "'',               ''", // whitespace only
    "'   '             , '   '", // null literal (handled specially by JUnit)
    "null              , null" })
    void setName_normal(String name, String expected) {
        // when
        filter.setName(name);
        // then
        if (expected == null) {
            assertNull(filter.getName(), "When setName(null) is called, getName() must return null");
        } else {
            assertEquals(expected, filter.getName(), "The name returned by getName() should match the value passed to setName()");
        }
    }
}
