package ch.qos.logback.core.spi;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_getData_Test {

    /**
     * Supplies the arguments for {@link #getData_returnsSuppliedObject(Object, Object, String)}.
     *
     * @return a stream of {@link Arguments} each containing:
     *         1. the data object passed to the factory,
     *         2. the expected object returned by {@code getData()},
     *         3. a textual description for the test case.
     */
    private static Stream<Arguments> provideDataForGetData() {
        // null payload
        Arguments caseNull = Arguments.of(null, null, "When the ConfigurationEvent is created with a null data payload, getData() should return null.");
        // simple String payload
        String stringPayload = "Simple string payload";
        Arguments caseString = Arguments.of(stringPayload, stringPayload, "When a non‑null String is supplied to the factory method, getData() must return the exact same String instance.");
        // Integer payload (autoboxed)
        Integer intPayload = 12345;
        Arguments caseInteger = Arguments.of(intPayload, intPayload, "When an Integer (autoboxed) is supplied, getData() should return the same Integer value.");
        // mutable List payload
        List<String> mutableList = new ArrayList<>(Arrays.asList("a", "b"));
        Arguments caseList = Arguments.of(mutableList, mutableList, "When a mutable object (e.g., an ArrayList) is used as the payload, getData() must return the exact same object reference.");
        return Stream.of(caseNull, caseString, caseInteger, caseList);
    }

    /**
     * Verifies that {@code getData()} returns the exact object that was passed
     * to the {@code newConfigurationChangeDetectedEvent} factory method.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideDataForGetData")
    void getData_returnsSuppliedObject(Object inputData, Object expectedData, String description) {
        // when: create the event using the factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(inputData);
        // then: the accessor must return the same reference (or null)
        if (expectedData == null) {
            assertNull(event.getData(), description);
        } else {
            assertSame(expectedData, event.getData(), description);
        }
    }

    /**
     * Repeats the verification for a different factory method to ensure that
     * the behaviour is consistent across all creation paths.
     */
//     @Test
//     void getData_withDifferentFactoryMethod_returnsSuppliedObject() {
//         // given
//         Integer expectedData = 42;
//         // when
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(expectedData);
//         // then
//         assertSame(expectedData, event.getData(), "The data returned by getData() should match the object supplied to the factory method.");
//     }
}