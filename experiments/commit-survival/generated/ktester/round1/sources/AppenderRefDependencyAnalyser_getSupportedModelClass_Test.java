package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefDependencyAnalyser_getSupportedModelClass_Test {

    @Mock
    private Context mockContext;

    private AppenderRefDependencyAnalyser analyser;

    @BeforeEach
    void setupBeforeEach() {
        // The analyser only needs a Context; we provide a Mockito mock.
        analyser = new AppenderRefDependencyAnalyser(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsAppenderRefModelClass() {
        // When
        Class<AppenderRefModel> result = analyser.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(AppenderRefModel.class, result, "AppenderRefDependencyAnalyser should support AppenderRefModel");
    }

    /**
     * Invoke {@code getSupportedModelClass()} twice on the same analyser instance
     * and verify that both calls return the identical {@link Class} reference.
     *
     * This ensures the method consistently returns the same cached class object.
     */
    @Test
    void getSupportedModelClass_multipleCalls_returnSameReference() {
        // First call
        Class<AppenderRefModel> firstResult = analyser.getSupportedModelClass();
        // Second call
        Class<AppenderRefModel> secondResult = analyser.getSupportedModelClass();
        // Verify that both references point to the same Class object (==)
        assertSame(firstResult, secondResult, "Multiple calls should return the same Class reference");
    }
}
