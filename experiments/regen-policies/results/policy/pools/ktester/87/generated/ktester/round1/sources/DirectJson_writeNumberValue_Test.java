package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberValue_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance with its own direct buffer
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the buffer is cleared for the next test (a new instance is created anyway)
        directJson = null;
    }

    private static Stream<Arguments> provideNormalScenarios() {
        return Stream.of(Arguments.of("age", 30L, "\"age\":30", "Writes a simple key/value pair with a positive long value."), Arguments.of("counter", 0L, "\"counter\":0", "Zero long value should be written correctly without sign or extra characters."), Arguments.of("balance", -1234567890L, "\"balance\":-1234567890", "Negative long value must retain the minus sign in the JSON output."), Arguments.of("maxLong", Long.MAX_VALUE, "\"maxLong\":9223372036854775807", "The maximum long value should be serialized without overflow or truncation."), Arguments.of("", 42L, "\"\":42", "An empty string as a key is allowed; it should be written as \"\":42."));
    }

    private static Stream<Arguments> provideBoundaryScenarios() {
        return Stream.of(Arguments.of("minLong", Long.MIN_VALUE, "\"minLong\":-9223372036854775808", "Serializes Long.MIN_VALUE correctly, ensuring the full negative range is handled without overflow."), Arguments.of("maxMinusOne", Long.MAX_VALUE - 1, "\"maxMinusOne\":9223372036854775806", "Serializes a value one less than Long.MAX_VALUE to verify off‑by‑one handling at the upper bound."), Arguments.of("largePositive", 4611686018427387904L, "\"largePositive\":4611686018427387904", "Writes a large positive long (2^62) to confirm correct handling of high‑order bits."), Arguments.of("largeNegative", -4611686018427387904L, "\"largeNegative\":-4611686018427387904", "Writes a large negative long (‑2^62) to verify sign handling for big magnitude negatives."));
    }

    private static Stream<Arguments> provideSpecialKeyScenarios() {
        return Stream.of(Arguments.of("key with spaces", 123L, "\"key with spaces\":123", "Key contains spaces; ensure they are preserved inside the JSON string."), Arguments.of("quote\"inside", 456L, "\"quote\\\"inside\":456", "Key includes a double‑quote character; verify proper escaping in the output."), Arguments.of("backslash\\test", 789L, "\"backslash\\\\test\":789", "Key contains a backslash; check that it is escaped correctly."), Arguments.of("unicode-ß-λ-Ω", 101112L, "\"unicode-ß-λ-Ω\":101112", "Key includes Unicode characters; ensure they are emitted unchanged."), Arguments.of("control\u0001char", 131415L, "\"control\\u0001char\":131415", "Key contains a control character (U+0001); verify it is escaped using the \\uXXXX notation."));
    }

    @Test
    void writeNumberValue_writesKeyAndLongValue_correctJson() {
        // given
        String key = "age";
        long value = 30L;
        String expectedJson = "\"age\":30";
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson);
    }

    @Test
    void writeNumberValue_writesNegativeLong_correctJson() {
        // given
        String key = "temperature";
        long value = -15L;
        String expectedJson = "\"temperature\":-15";
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideNormalScenarios")
    void writeNumberValue_normalScenarios(String key, long value, String expectedJson, String description) {
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideBoundaryScenarios")
    void writeNumberValue_boundaryScenarios(String key, long value, String expectedJson, String description) {
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideSpecialKeyScenarios")
    void writeNumberValue_specialKeyScenarios(String key, long value, String expectedJson, String description) {
        // when
        directJson.writeNumberValue(key, value);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        // then
        assertEquals(expectedJson, actualJson, description);
    }

    @Test
    void writeNumberValue_nullKey_throwsNullPointerException() {
        // given
        String key = null;
        long value = 42L;
        // then
        assertThrows(NullPointerException.class, () -> directJson.writeNumberValue(key, value), "Passing a null key should raise NullPointerException");
    }

    @Test
    void writeNumberValue_afterCloseObject_throwsIllegalStateException() {
        // given
        // start an object
        directJson.openObject();
        // close it – writer is now in a finished state
        directJson.closeObject();
        // then
        assertThrows(IllegalStateException.class, () -> directJson.writeNumberValue("afterClose", 123L), "Calling writeNumberValue after closeObject should raise IllegalStateException");
    }

    @Test
    void writeNumberValue_repeatedCalls_sequentialOutput() {
        // first call
        directJson.writeNumberValue("first", 1L);
        // second call – DirectJson does not automatically insert a comma,
        // so the expected output is the concatenation of the two fragments.
        directJson.writeNumberValue("second", 2L);
        byte[] resultBytes = directJson.flush();
        String actualJson = new String(resultBytes, StandardCharsets.UTF_8);
        String expectedJson = "\"first\":1\"second\":2";
        assertEquals(expectedJson, actualJson, "Two consecutive writeNumberValue calls should produce concatenated fragments");
    }
}
