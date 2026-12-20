package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.GREEN_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BoldGreenCompositeConverter_getForegroundColorCode_Test {

    private BoldGreenCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        converter = new BoldGreenCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up instance reference.
        converter = null;
    }

    /**
     * Supplies a stream of arguments covering all scenarios described in the JSON test cases:
     * <ul>
     *   <li> {@code null} event
     *   <li> a non‑null {@link String}
     *   <li> an {@link Integer}
     *   <li> a complex object (here a {@link Date})
     * </ul>
     *
     * @return stream of {@link Arguments}
     */
    static Stream<Arguments> provideEventVariants() {
        return Stream.of(// null event
        Arguments.of(null, BOLD + GREEN_FG), // non‑null String
        Arguments.of("sample string", BOLD + GREEN_FG), // Integer instance
        Arguments.of(12345, BOLD + GREEN_FG), // Complex object – java.util.Date representing 2023‑01‑01T00:00:00Z
        Arguments.of(new Date(1672531200000L), BOLD + GREEN_FG));
    }

    @Test
    void getForegroundColorCode_returnsBoldGreenSequence() {
        // GIVEN – an event (the concrete type is irrelevant for this implementation)
        Object dummyEvent = new Object();
        // WHEN – the method under test is invoked
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN – the result must be the concatenation of the BOLD and GREEN_FG constants
        assertEquals(BOLD + GREEN_FG, result, "The foreground color code should be the ANSI sequence for bold green.");
    }

    @Test
    void getForegroundColorCode_isNullSafe() {
        // GIVEN – a null event (the implementation does not use the event)
        Object nullEvent = null;
        // WHEN – the method is called with null
        String result = converter.getForegroundColorCode(nullEvent);
        // THEN – it should still return the correct ANSI sequence
        assertEquals(BOLD + GREEN_FG, result, "The method should be null‑safe and still return the bold green sequence.");
    }
}