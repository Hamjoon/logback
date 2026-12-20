package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEventTest {

    /* --------------------------------------------------------------------- */
    /* Helper sentinel objects                                               */
    /* --------------------------------------------------------------------- */
    private static final String STRING_DATA = "sentinel-string";
    private static final Integer INTEGER_DATA = 42;
    private static final Object CUSTOM_DATA = new Object() {
        @Override
        public String toString() {
            return "CustomObject";
        }
    };

    /* --------------------------------------------------------------------- */
    /* Factory‑method basic tests (non‑null data)                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationChangeDetectorRunningEvent(STRING_DATA);
        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, ev.getEventType());
        assertSame(STRING_DATA, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationChangeDetectorRegisteredEvent(INTEGER_DATA);
        assertEquals(EventType.CHANGE_DETECTOR_REGISTERED, ev.getEventType());
        assertSame(INTEGER_DATA, ev.getData());
    }

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationChangeDetectedEvent(CUSTOM_DATA);
        assertEquals(EventType.CHANGE_DETECTED, ev.getEventType());
        assertSame(CUSTOM_DATA, ev.getData());
    }

    @Test
    public void testNewConfigurationStartedEvent() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationStartedEvent(STRING_DATA);
        assertEquals(EventType.CONFIGURATION_STARTED, ev.getEventType());
        assertSame(STRING_DATA, ev.getData());
    }

    @Test
    public void testNewPartialConfigurationEndedSuccessfullyEvent() {
        ConfigurationEvent ev = ConfigurationEvent
                .newPartialConfigurationEndedSuccessfullyEvent(INTEGER_DATA);
        assertEquals(EventType.PARTIAL_CONFIGURATION_ENDED_SUCCESSFULLY,
                ev.getEventType());
        assertSame(INTEGER_DATA, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationEndedSuccessfullyEvent(CUSTOM_DATA);
        assertEquals(EventType.CONFIGURATION_ENDED_SUCCESSFULLY, ev.getEventType());
        assertSame(CUSTOM_DATA, ev.getData());
    }

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationEndedWithXMLParsingErrorsEvent(null);
        assertEquals(EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS,
                ev.getEventType());
        assertNull(ev.getData());
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case tests (null data, toString format)                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFactoryMethodsAcceptNullData() {
        // Iterate over all factory methods via reflection to avoid duplication.
        // Here we manually test a representative subset.
        ConfigurationEvent ev1 = ConfigurationEvent
                .newConfigurationChangeDetectorRunningEvent(null);
        assertEquals(EventType.CHANGE_DETECTOR_RUNNING, ev1.getEventType());
        assertNull(ev1.getData());

        ConfigurationEvent ev2 = ConfigurationEvent
                .newConfigurationStartedEvent(null);
        assertEquals(EventType.CONFIGURATION_STARTED, ev2.getEventType());
        assertNull(ev2.getData());
    }

    @Test
    public void testGetEventTypeAndGetDataReturnExactValues() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationChangeDetectedEvent(CUSTOM_DATA);
        // getEventType()
        assertEquals(EventType.CHANGE_DETECTED, ev.getEventType());
        // getData()
        assertSame(CUSTOM_DATA, ev.getData());
    }

    @Test
    public void testToStringContainsAllRelevantInfoWithNonNullData() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationEndedSuccessfullyEvent(STRING_DATA);
        String s = ev.toString();

        assertThat(s, startsWith("ConfigurationEvent{"));
        assertThat(s, containsString("eventType=" + EventType.CONFIGURATION_ENDED_SUCCESSFULLY));
        assertThat(s, containsString(", data=" + STRING_DATA));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void testToStringHandlesNullDataGracefully() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationEndedWithXMLParsingErrorsEvent(null);
        String s = ev.toString();

        assertThat(s, containsString("eventType=" + EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS));
        assertThat(s, containsString(", data=null"));
    }

    @Test
    public void testToStringUsesObjectToStringImplementation() {
        ConfigurationEvent ev = ConfigurationEvent
                .newConfigurationChangeDetectedEvent(CUSTOM_DATA);
        String s = ev.toString();

        // CUSTOM_DATA overrides toString() to return "CustomObject"
        assertThat(s, containsString(", data=CustomObject"));
    }
}
