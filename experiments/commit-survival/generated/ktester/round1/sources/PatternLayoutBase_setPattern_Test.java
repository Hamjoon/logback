package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_setPattern_Test {

    private TestPatternLayout layout;

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /**
         * Returns an empty converter map – not needed for the current tests.
         */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /**
         * {@link LayoutBase} declares {@code doLayout(E)} as abstract.
         * For the purpose of these tests the actual layout logic is irrelevant,
         * so we simply return an empty string.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the GC in long test suites.
        layout = null;
    }

    @Test
    void setPattern_assignsGivenString() {
        // GIVEN
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        // WHEN
        layout.setPattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, layout.getPattern(), "The pattern set via setPattern should be returned by getPattern");
    }

    @Test
    void setPattern_allowsNullValue() {
        // GIVEN
        String expectedPattern = null;
        // WHEN
        layout.setPattern(expectedPattern);
        // THEN
        assertNull(layout.getPattern(), "Setting a null pattern should result in getPattern returning null");
    }
}
