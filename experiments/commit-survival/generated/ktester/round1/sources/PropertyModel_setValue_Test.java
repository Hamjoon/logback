package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_setValue_Test{

    private PropertyModel propertyModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise for this test class
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        propertyModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    @Test
    void setValue_assignsGivenValue() {
        // given
        String expected = "someValue";
        // when
        propertyModel.setValue(expected);
        // then
        assertEquals(expected, propertyModel.getValue(),
                "PropertyModel#getValue should return the value set via setValue");
    }

    @Test
    void setValue_overwritesPreviousValue() {
        // given
        propertyModel.setValue("first");
        // when
        propertyModel.setValue("second");
        // then
        assertEquals("second", propertyModel.getValue(),
                "Subsequent calls to setValue should overwrite the previous value");
    }

    @Test
    void setValue_acceptsNull() {
        // given
        propertyModel.setValue("initial");
        // when
        propertyModel.setValue(null);
        // then
        assertNull(propertyModel.getValue(),
                "setValue should allow null and the getter should reflect that");
    }
}