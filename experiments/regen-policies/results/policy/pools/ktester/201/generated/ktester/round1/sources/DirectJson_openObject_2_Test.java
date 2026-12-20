package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DirectJson_openObject_2_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        directJson = null;
    }

    /**
     * Supplies normal key test data.
     *
     * @return a stream of {@link Arguments} containing the key and the expected JSON fragment.
     */
    private static Stream<Arguments> normalKeyProvider() {
        return Stream.of(Arguments.of("name", "\"name\":{"), Arguments.of("userId", "\"userId\":{"));
    }

    @Test
    void openObject_writesKeyAndOpeningBrace() {
        // given
        String key = "myKey";
        // when
        directJson.openObject(key);
        byte[] result = directJson.flush();
        // then
        String json = new String(result, StandardCharsets.UTF_8);
        // Expected format: "myKey":{
        assertEquals("\"myKey\":{", json);
    }

    /**
     * Verifies that a {@code null} argument leads to a {@link NullPointerException}.
     *
     * <p>The implementation of {@code openObject(String)} delegates to {@code writeString},
     * which is expected to throw NPE for a null key.
     */
    @Test
    void openObject_nullKey_throwsNullPointerException() {
        // given
        String nullKey = null;
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openObject(nullKey), "openObject(null) should propagate NullPointerException");
    }
}