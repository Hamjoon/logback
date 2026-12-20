package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IncludeModel_setResource_Test{

    private IncludeModel includeModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this test class
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance – helps the GC and makes the intent clear
        includeModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    @Test
    @DisplayName("setResource should store the provided string")
    void testSetResourceStoresValue() {
        // given
        String expectedResource = "classpath:my-config.xml";

        // when
        includeModel.setResource(expectedResource);

        // then
        assertEquals(expectedResource, includeModel.getResource(),
                "The resource set via setResource should be returned by getResource");
    }

    @Test
    @DisplayName("setResource should overwrite a previously set value")
    void testSetResourceOverridesPreviousValue() {
        // given
        String firstResource = "classpath:first.xml";
        String secondResource = "classpath:second.xml";

        // when
        includeModel.setResource(firstResource);
        includeModel.setResource(secondResource);

        // then
        assertEquals(secondResource, includeModel.getResource(),
                "The most recent call to setResource should replace the earlier value");
    }

    @Test
    @DisplayName("setResource should accept null values")
    void testSetResourceAcceptsNull() {
        // given
        includeModel.setResource("someValue"); // ensure a non‑null initial state

        // when
        includeModel.setResource(null);

        // then
        assertNull(includeModel.getResource(),
                "Calling setResource with null should result in a null value from getResource");
    }
}