package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock provided by MockitoExtension
    mockContext;

    StatusListenerModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only needs a Context; we inject the mocked one.
        handler = new StatusListenerModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the handler reference to help GC and avoid accidental reuse.
        handler = null;
    }

    /**
     * Supplies a plain {@code StatusListenerModelHandler} and an anonymous subclass instance.
     *
     * @return a stream of handler instances for the parameterized test
     */
    static Stream<StatusListenerModelHandler> handlerProvider() {
        // The mock Context will be injected by the test framework via the @Mock field.
        // Since this is a static method, we cannot access the instance field directly.
        // Therefore we create a fresh mock Context for each handler.
        Context mockCtx1 = org.mockito.Mockito.mock(Context.class);
        Context mockCtx2 = org.mockito.Mockito.mock(Context.class);
        StatusListenerModelHandler plainHandler = new StatusListenerModelHandler(mockCtx1);
        StatusListenerModelHandler anonymousSubclass = new StatusListenerModelHandler(mockCtx2) {
        };
        return Stream.of(plainHandler, anonymousSubclass);
    }

    @Test
    void shouldReturnStatusListenerModelClass() {
        // given – the handler is already created in @BeforeEach
        // when
        Class<StatusListenerModel> result = handler.getSupportedModelClass();
        // then
        assertEquals(StatusListenerModel.class, result, "getSupportedModelClass should return StatusListenerModel.class");
    }

    /**
     * Parameterized test that verifies the return value for both a plain instance and an
     * anonymous subclass instance.
     *
     * @param testHandler the handler instance to test
     */
    @ParameterizedTest(name = "{index} => handler class = {0}")
    @MethodSource("handlerProvider")
    void getSupportedModelClass_returnsStatusListenerModelClass_forVariousHandlers(StatusListenerModelHandler testHandler) {
        // when
        Class<StatusListenerModel> result = testHandler.getSupportedModelClass();
        // then
        assertEquals(StatusListenerModel.class, result, "Even for subclass instances, getSupportedModelClass should return StatusListenerModel.class");
    }
}
