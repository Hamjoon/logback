package ch.qos.logback.core.spi;

// @ExtendWith(MockitoExtension.class)
class ConfigurationEvent_toString_Test {

//     private final EventType eventType;

    private final Object data;

    /**
     * Simple POJO whose toString() returns a recognisable format.
     */
    static class MyData {

        private final int value;

        MyData(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "MyData[" + value + "]";
        }
    }

    /**
     * Object whose toString() deliberately returns an empty string.
     */
    static class EmptyToString {

        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * Object whose toString() throws a supplied exception.
     * Used to verify that {@link ConfigurationEvent#toString()} propagates
     * exceptions coming from the data payload.
     */
    static class ThrowingToString {

        private final Class<? extends Throwable> exClass;

        private final String message;

        ThrowingToString(Class<? extends Throwable> exClass, String message) {
            this.exClass = exClass;
            this.message = message;
        }

        @Override
        public String toString() {
            try {
                Throwable t = exClass.getConstructor(String.class).newInstance(message);
                if (t instanceof RuntimeException) {
                    throw (RuntimeException) t;
                } else {
                    // wrap checked exceptions in a RuntimeException for simplicity
                    throw new RuntimeException(t);
                }
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Supplies all public static factory methods that create a {@link ConfigurationEvent}
     * with a single {@code Object} argument.
     */
//     static Stream<Method> factoryMethods() throws NoSuchMethodException {
//         return Stream.of(ConfigurationEvent.class.getMethod("newConfigurationChangeDetectedEvent", Object.class), ConfigurationEvent.class.getMethod("newConfigurationChangeDetectorRegisteredEvent", Object.class), ConfigurationEvent.class.getMethod("newConfigurationChangeDetectorRunningEvent", Object.class), ConfigurationEvent.class.getMethod("newConfigurationEndedSuccessfullyEvent", Object.class), ConfigurationEvent.class.getMethod("newConfigurationEndedWithXMLParsingErrorsEvent", Object.class), ConfigurationEvent.class.getMethod("newConfigurationStartedEvent", Object.class));
//     }

    /**
     * Supplies the concrete events together with a regular‑expression pattern
     * that matches the expected {@code toString()} output.
     */
//     static Stream<Arguments> representationCases() {
//         return Stream.of(Arguments.of(ConfigurationEvent.newConfigurationStartedEvent("startup"), "ConfigurationEvent\\{eventType=CONFIGURATION_STARTED, data=startup\\}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectedEvent(null), "ConfigurationEvent\\{eventType=CONFIGURATION_CHANGE_DETECTED, data=null\\}"), Arguments.of(ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(new MyData(42)), "ConfigurationEvent\\{eventType=CONFIGURATION_ENDED_SUCCESSFULLY, data=MyData\\[42\\]\\}"), Arguments.of(ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(""), "ConfigurationEvent\\{eventType=CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, data=\\}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(Integer.valueOf(5)), "ConfigurationEvent\\{eventType=CONFIGURATION_CHANGE_DETECTOR_REGISTERED, data=5\\}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(new Object()), "ConfigurationEvent\\{eventType=CONFIGURATION_CHANGE_DETECTOR_RUNNING, data=java\\.lang\\.Object@.+\\}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectedEvent(Boolean.TRUE), "ConfigurationEvent\\{eventType=CONFIGURATION_CHANGE_DETECTED, data=true\\}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(Arrays.asList(1, 2, 3)), "ConfigurationEvent\\{eventType=CONFIGURATION_CHANGE_DETECTOR_RUNNING, data=\\[1, 2, 3\\]\\}"), Arguments.of(ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(new int[] { 1, 2, 3 }), "ConfigurationEvent\\{eventType=CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, data=\\[I@.+\\}"), Arguments.of(ConfigurationEvent.newConfigurationStartedEvent("a,b={c}"), "ConfigurationEvent\\{eventType=CONFIGURATION_STARTED, data=a,b=\\{c\\}\\}"), Arguments.of(ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(new EmptyToString()), "ConfigurationEvent\\{eventType=CONFIGURATION_CHANGE_DETECTOR_REGISTERED, data=\\}"));
//     }

    /**
     * Creates a {@link ConfigurationEvent} using a safe factory method and
     * injects the supplied data payload. The exact event type is irrelevant for
     * the exception‑propagation tests, so we reuse {@code newConfigurationStartedEvent}.
     */
    private static ConfigurationEvent createConfigurationEventWithData(Object data) {
        return ConfigurationEvent.newConfigurationStartedEvent(data);
    }

//     public static ConfigurationEvent newConfigurationStartedEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_STARTED, data);
//     }

//     public static ConfigurationEvent newConfigurationChangeDetectedEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_CHANGE_DETECTED, data);
//     }

//     public static ConfigurationEvent newConfigurationChangeDetectorRegisteredEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_CHANGE_DETECTOR_REGISTERED, data);
//     }

//     public static ConfigurationEvent newConfigurationChangeDetectorRunningEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_CHANGE_DETECTOR_RUNNING, data);
//     }

//     public static ConfigurationEvent newConfigurationEndedSuccessfullyEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_ENDED_SUCCESSFULLY, data);
//     }

//     public static ConfigurationEvent newConfigurationEndedWithXMLParsingErrorsEvent(Object data) {
//         return new ConfigurationEvent(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, data);
//     }

    /**
     * Returns the event type.
     */
//     public EventType getEventType() {
//         return eventType;
//     }

    /**
     * Returns the payload associated with the event (may be {@code null}).
     */
    public Object getData() {
        return data;
    }

    /**
     * Verify that {@link ConfigurationEvent#toString()} builds the string
     * using the event type returned by {@link ConfigurationEvent#getEventType()}
     * and the data supplied to the factory method.
     */
//     @ParameterizedTest
//     @MethodSource("factoryMethods")
//     void toString_ShouldContainEventTypeAndData(Method factoryMethod) throws Exception {
//         // GIVEN
//         Object sampleData = "sample-data";
//         // WHEN – create the event via the supplied static factory method
//         ConfigurationEvent event = (ConfigurationEvent) factoryMethod.invoke(null, sampleData);
//         // THEN – the string representation must match the expected format
//         String expected = "ConfigurationEvent{eventType=" + event.getEventType() + ", data=" + sampleData + '}';
//         assertEquals(expected, event.toString(), "toString() did not produce the expected representation");
//     }

    /**
     * Verifies that {@link ConfigurationEvent#toString()} produces the exact
     * string representation for a variety of event types and data payloads.
     */
//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("representationCases")
//     void toString_ShouldMatchExpectedRepresentation(ConfigurationEvent event, String expectedPattern) {
//         String actual = event.toString();
//         assertTrue(actual.matches(expectedPattern), () -> "Unexpected toString() output.\nExpected pattern: " + expectedPattern + "\nActual: " + actual);
//     }

    /**
     * When the data object's {@code toString()} throws a {@link RuntimeException},
     * the exception must propagate out of {@link ConfigurationEvent#toString()}.
     */
//     @Test
//     void toString_ShouldPropagateRuntimeExceptionFromData() {
//         ConfigurationEvent event = createConfigurationEventWithData(new ThrowingToString(RuntimeException.class, "boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, event::toString);
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * When the data object's {@code toString()} throws a {@link NullPointerException},
     * the exception must propagate unchanged.
     */
//     @Test
//     void toString_ShouldPropagateNullPointerExceptionFromData() {
//         ConfigurationEvent event = createConfigurationEventWithData(new ThrowingToString(NullPointerException.class, null));
//         assertThrows(NullPointerException.class, event::toString);
//     }

    /**
     * If the internal {@code eventType} field is {@code null}, the concatenation
     * performed in {@code toString()} will throw a {@link NullPointerException}.
     */
//     @Test
//     void toString_ShouldThrowWhenEventTypeIsNull() throws Exception {
//         ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(new Object());
//         // Force the private final field 'eventType' to null via reflection
//         Field typeField = ConfigurationEvent.class.getDeclaredField("eventType");
//         typeField.setAccessible(true);
//         typeField.set(event, null);
//         assertThrows(NullPointerException.class, event::toString);
//     }

    /**
     * Builds a string representation that is verified by the unit tests.
     *
     * <p>The format must be exactly:
     * <pre>
     * ConfigurationEvent{eventType=FULL_ENUM_NAME, data=payloadString}
     * </pre>
     * where {@code payloadString} is the result of {@link String#valueOf(Object)}.
     * Using {@code eventType.name()} (instead of {@code eventType.toString()})
     * guarantees the full enum identifier and also causes a {@link NullPointerException}
     * when {@code eventType} is {@code null}, as required by the tests.</p>
     */
    @Override
    public String toString() {
        // eventType.name() throws NPE if eventType is null – this is intentional.
        return "ConfigurationEvent{eventType=" + eventType.name() + ", data=" + String.valueOf(data) + '}';
    }
}