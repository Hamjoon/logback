package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.ZoneId;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_getZoneId_Test {

    private DateTokenConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        converter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        converter = null;
    }

    /**
     * Helper that uses reflection to set the private {@code zoneId} field.
     *
     * @param zone the ZoneId to inject, may be {@code null}
     */
    private void injectZoneId(ZoneId zone) throws Exception {
        Field zoneIdField = DateTokenConverter.class.getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        zoneIdField.set(converter, zone);
    }

    @Test
    void getZoneId_returnsNullWhenNotSet() {
        // Given: a newly created DateTokenConverter with no zone set.
        // When: we call getZoneId()
        ZoneId result = converter.getZoneId();
        // Then: the result should be null.
        assertNull(result, "Expected zoneId to be null when not initialized");
    }

    @Test
    void getZoneId_returnsInjectedValue() throws Exception {
        // Given: a DateTokenConverter with a specific ZoneId injected via reflection.
        ZoneId expected = ZoneId.of("UTC");
        injectZoneId(expected);
        // When: we call getZoneId()
        ZoneId actual = converter.getZoneId();
        // Then: the getter should return the injected ZoneId.
        assertNotNull(actual, "Expected zoneId to be non‑null after injection");
        assertEquals(expected, actual, "Getter should return the ZoneId that was injected");
    }

    @Test
    void getZoneId_returnsDifferentZoneIdsWhenChanged() throws Exception {
        // Given: first injection
        ZoneId first = ZoneId.of("America/New_York");
        injectZoneId(first);
        assertEquals(first, converter.getZoneId(), "First injection should be reflected");
        // When: second injection with a different value
        ZoneId second = ZoneId.of("Asia/Tokyo");
        injectZoneId(second);
        // Then: getter should reflect the new value
        assertEquals(second, converter.getZoneId(), "Getter should reflect the most recently injected ZoneId");
    }

    @Test
    void getZoneId_returnsSystemDefaultAfterStart() {
        // Given: a fresh converter whose zoneId is still null.
        assertNull(converter.getZoneId(), "Pre‑condition: zoneId should be null before start()");
        // When: start() is invoked without any explicit time‑zone configuration.
        converter.start();
        // Then: the internal zoneId should be initialised to the JVM's default ZoneId.
        ZoneId expected = ZoneId.systemDefault();
        ZoneId actual = converter.getZoneId();
        assertNotNull(actual, "After start(), zoneId should be non‑null");
        assertEquals(expected, actual, "After start() with default configuration, getZoneId() must return the system default ZoneId");
    }
}
