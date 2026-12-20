package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_getSupportedModelClass_Test {

    private AppenderRefModelHandler handler;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context because the handler only needs it for the superclass constructor.
        mockContext = mock(Context.class);
        // The concrete handler does not expose a public constructor in the snippet,
        // but it inherits a protected constructor from ModelHandlerBase that accepts a Context.
        // Mockito creates a simple mock, which is sufficient for this test.
        handler = new AppenderRefModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsAppenderRefModelClass() {
        // When: invoke the method under test.
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        // Then: the result must be exactly AppenderRefModel.class.
        assertEquals(AppenderRefModel.class, result, "AppenderRefModelHandler should support AppenderRefModel.class");
    }
}
