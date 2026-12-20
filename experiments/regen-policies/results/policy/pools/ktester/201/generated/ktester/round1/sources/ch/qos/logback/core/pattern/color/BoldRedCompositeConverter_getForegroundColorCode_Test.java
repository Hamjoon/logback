package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BoldRedCompositeConverter_getForegroundColorCode_Test {

    private BoldRedCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new BoldRedCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state.
        converter = null;
    }

    /**
     * Supplies the different {@code event} values required by the
     * {@link #getForegroundColorCode_returnsBoldRedEscapeCode(Object, String)} test.
     *
     * @return a stream of arguments: the event object and the expected result
     */
    private static Stream<Arguments> provideEventVariants() {
        return Stream.of(// The implementation does not inspect the argument, so every case
        // expects the same constant result.
        Arguments.of(null, BOLD + RED_FG), Arguments.of("sample string", BOLD + RED_FG), Arguments.of(123, BOLD + RED_FG), Arguments.of(new Object(), BOLD + RED_FG));
    }

    @Test
    void getForegroundColorCode_returnsBoldRedEscapeCode() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(BOLD + RED_FG, result, "BoldRedCompositeConverter should return the ANSI code for bold red");
    }

    @Test
    void getForegroundColorCode_handlesNullEventGracefully() {
        // when
        String result = converter.getForegroundColorCode(null);
        // then
        assertEquals(BOLD + RED_FG, result, "BoldRedCompositeConverter should ignore a null event and still return bold red");
    }
}