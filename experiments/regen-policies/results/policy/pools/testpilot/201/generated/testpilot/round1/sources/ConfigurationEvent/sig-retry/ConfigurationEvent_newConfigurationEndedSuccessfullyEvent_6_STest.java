package ch.qos.logback.core.spi;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_6_STest {

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() throws Exception {
        // arrange
        String expectedData = "sample-data";

        // act
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(expectedData);

        // assert the factory never returns null
        assertNotNull("The returned ConfigurationEvent must not be null", event);

        // -----------------------------------------------------------------
        // The public API of ConfigurationEvent may not expose getters for
        // type, data or timestamp in the version that is compiled against.
        // To keep the test robust we use reflection to inspect the internal
        // fields that the factory method is expected to populate.
        // -----------------------------------------------------------------

        // verify the event type is END_SUCCESS
        Class<?> eventClass = event.getClass();
        Field typeField = eventClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Object actualType = typeField.get(event);

        // the enum type is a nested type named ConfigurationEvent$Type
        Class<?> typeEnumClass = Class.forName("ch.qos.logback.core.spi.ConfigurationEvent$Type");
        Object expectedType = Enum.valueOf((Class<Enum>) typeEnumClass, "END_SUCCESS");

        assertEquals("The event type should be END_SUCCESS", expectedType, actualType);

        // verify the data payload is the same object that was supplied
        Field dataField = eventClass.getDeclaredField("data");
        dataField.setAccessible(true);
        Object actualData = dataField.get(event);
        assertSame("The event data should be the same instance that was passed in",
                expectedData, actualData);

        // a timestamp should be set (greater than zero)
        Field tsField = eventClass.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long timestamp = (Long) tsField.get(event);
        assertTrue("The event timestamp should be a positive value", timestamp > 0);
    }
}
