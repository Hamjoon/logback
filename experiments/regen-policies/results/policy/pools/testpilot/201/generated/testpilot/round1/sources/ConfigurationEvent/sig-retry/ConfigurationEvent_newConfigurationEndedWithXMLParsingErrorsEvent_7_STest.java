package ch.qos.logback.core.spi;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_7_STest {

    /**
     * Helper that obtains the enum constant representing
     * {@code CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS} from the
     * {@code ConfigurationEvent} class, regardless of the exact name of the
     * nested enum (it may be {@code Type} or {@code EventType} depending on the
     * Logback version).
     */
    private static Enum<?> getConfigurationEndedWithXmlParsingErrorsEnum() throws Exception {
        Class<?> cfgEventClass = ConfigurationEvent.class;

        // Try the two possible nested enum names.
        Class<?> enumClass;
        try {
            enumClass = Class.forName(cfgEventClass.getName() + "$Type");
        } catch (ClassNotFoundException e) {
            enumClass = Class.forName(cfgEventClass.getName() + "$EventType");
        }

        @SuppressWarnings("unchecked")
        Class<? extends Enum<?>> enumAsClass = (Class<? extends Enum<?>>) enumClass;

        return Enum.valueOf(enumAsClass, "CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS");
    }

    /**
     * Helper that invokes the appropriate method to retrieve the event type.
     * Some Logback versions expose {@code getType()}, others {@code getEventType()}.
     */
    private static Object invokeGetType(ConfigurationEvent event) throws Exception {
        Method m;
        try {
            m = ConfigurationEvent.class.getMethod("getType");
        } catch (NoSuchMethodException e) {
            m = ConfigurationEvent.class.getMethod("getEventType");
        }
        return m.invoke(event);
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() throws Exception {
        // non‑null payload
        String payload = "sample payload";
        ConfigurationEvent event = ConfigurationEvent
                .newConfigurationEndedWithXMLParsingErrorsEvent(payload);

        assertNotNull("The returned ConfigurationEvent must not be null", event);
        assertSame("The data stored in the event must be the same instance that was supplied",
                payload, event.getData());

        Enum<?> expectedEnum = getConfigurationEndedWithXmlParsingErrorsEnum();
        Object actualEnum = invokeGetType(event);
        assertEquals("The event type must indicate a configuration end with XML parsing errors",
                expectedEnum, actualEnum);

        // null payload – the method should still create a valid event
        ConfigurationEvent nullEvent = ConfigurationEvent
                .newConfigurationEndedWithXMLParsingErrorsEvent(null);

        assertNotNull("The returned ConfigurationEvent must not be null even when data is null", nullEvent);
        assertNull("The data stored in the event must be null when a null payload is supplied",
                nullEvent.getData());

        Object actualEnumNull = invokeGetType(nullEvent);
        assertEquals("The event type must still indicate a configuration end with XML parsing errors",
                expectedEnum, actualEnumNull);
    }
}
