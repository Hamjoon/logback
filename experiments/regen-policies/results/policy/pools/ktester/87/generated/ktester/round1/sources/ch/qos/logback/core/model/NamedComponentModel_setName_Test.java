package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_setName_Test{

    private NamedComponentModel model;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this simple test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        model = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        model = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void setName_assignsNameCorrectly() {
        // given
        String expectedName = "testComponent";

        // when
        model.setName(expectedName);

        // then
        assertEquals(expectedName, model.getName(),
                "The name set via setName should be returned by getName");
    }
}