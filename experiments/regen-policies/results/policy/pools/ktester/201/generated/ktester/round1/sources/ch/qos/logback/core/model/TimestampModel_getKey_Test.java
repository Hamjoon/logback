package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_getKey_Test {

    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        timestampModel = null;
    }

    /**
     * Supplies the arguments for {@link #getKey_VariousInputs(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the
     *         value passed to {@code setKey} and the second element is the
     *         expected result from {@code getKey()}.
     */
    private static Stream<Arguments> provideKeyValues() {
        return Stream.of(// regular non‑null string
        Arguments.of("session-123", "session-123"), // empty string (should be returned unchanged)
        Arguments.of("", ""), // explicit null (propagated)
        Arguments.of(null, null));
    }

    @Test
    void getKey_ShouldReturnSetKey() {
        // given
        String expectedKey = "myTimestampKey";
        timestampModel.setKey(expectedKey);
        // when
        String actualKey = timestampModel.getKey();
        // then
        assertEquals(expectedKey, actualKey, "getKey() should return the value previously set via setKey()");
    }

    @Test
    void getKey_WhenKeyNotSet_ShouldReturnNull() {
        // given – no key is set on the model
        // when
        String actualKey = timestampModel.getKey();
        // then
        assertNull(actualKey, "If no key (name) has been set, getKey() should return null");
    }

    /**
     * Parameterized test covering the three scenarios described in the JSON
     * test cases:
     * <ul>
     *   <li>regular non‑null string ("session-123")</li>
     *   <li>empty string ("")</li>
     *   <li>explicit {@code null}</li>
     * </ul>
     *
     * The test sets the key, invokes {@code getKey()}, and asserts that the
     * returned value matches the expectation.
     */
    @ParameterizedTest(name = "[{index}] setKey={0} → expected={1}")
    @MethodSource("provideKeyValues")
    void getKey_VariousInputs(String setKey, String expected) {
        // given
        timestampModel.setKey(setKey);
        // when
        String actual = timestampModel.getKey();
        // then
        if (expected == null) {
            assertNull(actual, "Expected null when key is set to null");
        } else {
            assertEquals(expected, actual, "getKey() should return exactly the value that was set");
        }
    }
}