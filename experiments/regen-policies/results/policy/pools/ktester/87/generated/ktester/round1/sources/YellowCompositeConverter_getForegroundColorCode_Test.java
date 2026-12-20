package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class YellowCompositeConverter_getForegroundColorCode_Test {

    private YellowCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new YellowCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        converter = null;
    }

    /**
     * Supplies the different event objects required by the parameterized test.
     */
    private static Stream<Arguments> provideEventVariants() {
        // Mock a typical Logback event (DeferredProcessingAware)
        DeferredProcessingAware mockedEvent = mock(DeferredProcessingAware.class);
        return Stream.of(Arguments.of("null event", null), Arguments.of("plain Object event", new Object()), Arguments.of("mocked DeferredProcessingAware event", mockedEvent));
    }

    @Test
    void getForegroundColorCode_returnsYellowConstant() {
        // given
        // the event is irrelevant for this converter
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.YELLOW_FG, result, "YellowCompositeConverter should return the ANSI yellow foreground code");
    }

    @Test
    void getForegroundColorCode_returnsYellowConstant_whenEventIsNull() {
        // given
        Object nullEvent = null;
        // when
        String result = converter.getForegroundColorCode(nullEvent);
        // then
        assertEquals(ANSIConstants.YELLOW_FG, result, "YellowCompositeConverter should return the ANSI yellow foreground code even when event is null");
    }

    /**
     * Parameterized test covering all JSON‑specified cases:
     * <ul>
     *   <li>event = null</li>
     *   <li>event = new Object()</li>
     *   <li>event = mock(DeferredProcessingAware.class)</li>
     * </ul>
     * Each case must still yield {@link ANSIConstants#YELLOW_FG}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideEventVariants")
    void getForegroundColorCode_alwaysReturnsYellow(String description, Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.YELLOW_FG, result, "For " + description + ", the converter must return the ANSI yellow foreground code");
    }
}
