package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Loader_loadClass_Test{

    @Mock
    Context mockContext;   // the Context is not used directly by Loader.loadClass, but required by signature

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required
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
    void loadClass_successfulLoad_returnsCorrectClass() throws Exception {
        // GIVEN
        String className = "java.lang.String";

        // WHEN
        Class<?> result = Loader.loadClass(className, mockContext);

        // THEN
        assertNotNull(result, "Resulting class should not be null");
        assertEquals(String.class, result, "Loaded class should be java.lang.String");
    }

    @Test
    void loadClass_unknownClass_throwsClassNotFoundException() {
        // GIVEN
        String unknownClassName = "non.existent.ClassXYZ";

        // WHEN / THEN
        assertThrows(ClassNotFoundException.class,
                () -> Loader.loadClass(unknownClassName, mockContext),
                "Loading an unknown class should throw ClassNotFoundException");
    }
}