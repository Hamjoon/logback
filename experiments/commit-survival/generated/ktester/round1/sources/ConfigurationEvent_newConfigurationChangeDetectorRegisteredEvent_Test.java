package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_Test {

    private Object sampleData;

    @FunctionalInterface
    private interface AssertionsVerifier {
        void verify(ConfigurationEvent event);
    }

    private static final class SampleData {

        private final String id;

        SampleData(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof SampleData))
                return false;
            SampleData that = (SampleData) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return "SampleData{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a simple data object that will be passed to the factory method.
        sampleData = "sample-data";
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup per‑test state
        sampleData = null;
    }

    private static Stream<Arguments> provideTestCases() {
        Object genericObject = new Object();
        int[] intArray = new int[] { 1, 2, 3 };
        List<String> list = List.of("a", "b");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('x');
        }
        String largeString = sb.toString();
        SampleData pojo = new SampleData("id-123");

        return Stream.of(
                Arguments.of("null data", null, (AssertionsVerifier) event -> assertNull(event.getData())),
                Arguments.of("string data", "hello", (AssertionsVerifier) event -> assertEquals("hello", event.getData())),
                Arguments.of("integer data", 42, (AssertionsVerifier) event -> assertEquals(42, event.getData())),
                Arguments.of("generic object", genericObject, (AssertionsVerifier) event -> assertSame(genericObject, event.getData())),
                Arguments.of("int array", intArray, (AssertionsVerifier) event -> assertArrayEquals(intArray, (int[]) event.getData())),
                Arguments.of("list data", list, (AssertionsVerifier) event -> assertEquals(list, event.getData())),
                Arguments.of("large string", largeString, (AssertionsVerifier) event -> assertEquals(largeString, event.getData())),
                Arguments.of("pojo data", pojo, (AssertionsVerifier) event -> assertEquals(pojo, event.getData()))
        );
    }

    @Test
    void shouldCreateConfigurationEventWithCorrectTypeAndData() {
        // when: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(sampleData);
        // then: verify that the returned event has the expected type and data
        assertNotNull(event, "The factory method should not return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(),
                "Event type should be CHANGE_DETECTOR_REGISTERED");
        assertEquals(sampleData, event.getData(), "Event data should be the object passed to the factory method");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestCases")
    void shouldCreateEventAccordingToSpecification(String description, Object input, AssertionsVerifier verifier) {
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(input);
        assertNotNull(event, "Factory method must never return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED, event.getEventType(),
                "Event type must be CHANGE_DETECTOR_REGISTERED");
        verifier.verify(event);
    }
}