package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IncludeModel_setOptional_Test{

    private IncludeModel includeModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        includeModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    @Test
    void setOptional_assignsProvidedValue() {
        // given
        String optionalValue = "true";

        // when
        includeModel.setOptional(optionalValue);

        // then
        assertEquals(optionalValue, includeModel.getOptional(),
                "The optional property should be set to the provided value");
    }

    @Test
    void setOptional_allowsNullValue() {
        // given
        String optionalValue = null;

        // when
        includeModel.setOptional(optionalValue);

        // then
        assertNull(includeModel.getOptional(),
                "The optional property should be null when a null value is supplied");
    }
}