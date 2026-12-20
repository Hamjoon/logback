package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class AppenderRefModel_getRef_Test {

    /**
     * Instance under test.
     */
    private AppenderRefModel appenderRefModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appenderRefModel = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – not strictly necessary but keeps the pattern clear.
        appenderRefModel = null;
    }

    /**
     * Supplies test data for {@link #testGetRefAfterSettingVariousValues(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the argument
     *         for {@code setRef} and the second element is the expected return value.
     */
    private static Stream<Arguments> refProvider() {
        return Stream.of(// Non‑null case (matches the JSON "Getter after setting a non‑null reference")
        Arguments.of("myAppender", "myAppender"), // Explicit null case (matches the JSON "Getter after setting a null reference")
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getRef() returns the value previously set via setRef()")
    void testGetRefReturnsSetValue() {
        // GIVEN
        String expectedRef = "myAppender";
        appenderRefModel.setRef(expectedRef);
        // WHEN
        String actualRef = appenderRefModel.getRef();
        // THEN
        assertEquals(expectedRef, actualRef, "getRef() should return the value that was set with setRef()");
    }

    @Test
    @DisplayName("getRef() returns null when no value has been set")
    void testGetRefReturnsNullWhenUnset() {
        // GIVEN – appenderRefModel is freshly constructed and ref is unset (null)
        // WHEN
        String actualRef = appenderRefModel.getRef();
        // THEN
        assertNull(actualRef, "getRef() should return null when the ref field has not been initialized");
    }

    /**
     * Parameterized test that covers both a non‑null and a null assignment.
     *
     * <p>Each argument consists of the value passed to {@code setRef(...)} and the
     * expected result from {@code getRef()}.</p>
     */
    @ParameterizedTest(name = "{index} => setRef({0}) => expected getRef() = {1}")
    @MethodSource("refProvider")
    @DisplayName("getRef() reflects the value supplied to setRef(), including null")
    void testGetRefAfterSettingVariousValues(String inputRef, String expectedRef) {
        // GIVEN
        appenderRefModel.setRef(inputRef);
        // WHEN
        String actualRef = appenderRefModel.getRef();
        // THEN
        assertEquals(expectedRef, actualRef, () -> "After setRef(" + inputRef + "), getRef() should return " + expectedRef);
    }
}
