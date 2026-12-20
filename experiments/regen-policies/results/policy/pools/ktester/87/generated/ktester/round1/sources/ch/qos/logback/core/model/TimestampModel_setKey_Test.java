package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_setKey_Test{

    private TimestampModel timestampModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        timestampModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    @DisplayName("setKey should store the provided key and be retrievable via getKey")
    void setKey_storesKey() {
        // given
        String expectedKey = "myTimestampKey";

        // when
        timestampModel.setKey(expectedKey);

        // then
        assertEquals(expectedKey, timestampModel.getKey(),
                "The key set via setKey should be returned by getKey");
    }

    @Test
    @DisplayName("setKey should accept null values without throwing")
    void setKey_acceptsNull() {
        // given
        String expectedKey = null;

        // when
        timestampModel.setKey(expectedKey);

        // then
        assertNull(timestampModel.getKey(),
                "When null is passed to setKey, getKey should return null");
    }
}