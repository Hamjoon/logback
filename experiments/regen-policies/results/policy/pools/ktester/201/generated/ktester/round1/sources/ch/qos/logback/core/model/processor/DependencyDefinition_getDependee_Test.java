package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DependencyDefinition_getDependee_Test{

    @Mock
    Model mockModel; // mock for the depender

    DependencyDefinition dependencyDefinition;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise for this test class
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mockModel is injected by MockitoExtension, we can now create the object under test
        dependencyDefinition = new DependencyDefinition(mockModel, "expectedDependee");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void getDependee_returnsStringProvidedInConstructor() {
        // given – set up in @BeforeEach

        // when
        String actual = dependencyDefinition.getDependee();

        // then
        assertEquals("expectedDependee", actual,
                "getDependee() should return the value supplied to the constructor");
    }

    @Test
    void getDependee_returnsNullWhenConstructedWithNull() {
        // given
        DependencyDefinition ddWithNull = new DependencyDefinition(mockModel, null);

        // when
        String actual = ddWithNull.getDependee();

        // then
        assertNull(actual, "getDependee() should return null when the dependee was set to null");
    }
}