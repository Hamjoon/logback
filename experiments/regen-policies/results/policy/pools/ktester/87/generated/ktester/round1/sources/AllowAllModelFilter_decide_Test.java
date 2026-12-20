package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AllowAllModelFilter_decide_Test {

    private AllowAllModelFilter filter;

    @Mock
    private Model // a dummy model; its behavior is irrelevant
    modelMock;

    /**
     * Minimal concrete {@link Model} implementation used for the "simple" and "complex"
     * test cases.  No behaviour is required – the filter never calls any method on the model.
     */
    private static class MockModel extends Model {

        private final String name;

        private final List<String> data;

        MockModel(String name) {
            this(name, List.of());
        }

        MockModel(String name, List<String> data) {
            this.name = name;
            this.data = data;
        }

        // Optional: override toString for easier debugging; not used by the filter.
        @Override
        public String toString() {
            return "MockModel{name='" + name + "', data=" + data + '}';
        }
    }

    /**
     * Model implementation that allocates a large internal array.
     * The purpose is to ensure the filter's execution time does not depend on the
     * size or complexity of the model instance.
     */
    private static class HeavyModel extends Model {

        // The large array is never touched; it merely exists to make the object heavy.
        @SuppressWarnings("unused")
        private final int[] payload;

        HeavyModel(int size) {
            this.payload = new int[size];
        }

        @Override
        public String toString() {
            return "HeavyModel[size=" + payload.length + "]";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new AllowAllModelFilter();
        // Mockito @Mock fields are automatically initialised by the extension
    }

    /**
     * Supplies a stream of {@link Model} instances (including {@code null}) together with
     * a short description.  Each instance is deliberately different – mocks, anonymous
     * subclasses, heavy objects, dynamic proxies – to demonstrate that {@code decide}
     * never inspects or invokes the model.
     */
    private static Stream<Arguments> provideModels() {
        // 1. null model
        Model nullModel = null;
        // 2. Simple custom model with minimal data
        Model simpleMock = new MockModel("simple");
        // 3. Complex custom model with nested data
        Model complexMock = new MockModel("complex", List.of("a", "b"));
        // 4. Mockito mock (no stubbing)
        Model mockitoMock = mock(Model.class);
        // 5. Anonymous subclass that throws from toString()
        Model throwingToString = new Model() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        // 6. Heavy model allocating a large internal array
        Model heavyModel = new HeavyModel(10_000_000);
        // 7. Model that throws from an arbitrary method (here toString again)
        Model methodExceptionModel = new Model() {

            @Override
            public String toString() {
                throw new RuntimeException("exception on method");
            }
        };
        // 8. Dynamic proxy that throws on every method call
        Model proxyModel = (Model) Proxy.newProxyInstance(Model.class.getClassLoader(), new Class[] { Model.class }, (proxy, method, args) -> {
            throw new IllegalStateException("proxy fail");
        });
        return Stream.of(Arguments.of(nullModel, "null model"), Arguments.of(simpleMock, "simple custom Model"), Arguments.of(complexMock, "complex custom Model with list data"), Arguments.of(mockitoMock, "Mockito mock Model"), Arguments.of(throwingToString, "anonymous Model whose toString() throws"), Arguments.of(heavyModel, "HeavyModel allocating a large internal array"), Arguments.of(methodExceptionModel, "Model with a method that throws an exception"), Arguments.of(proxyModel, "dynamic proxy Model that throws on every call"));
    }

    @Test
    @DisplayName("decide should always return FilterReply.ACCEPT")
    void decide_returnsAccept() {
        // Given: a mock Model (its state does not affect the outcome)
        // When:
        FilterReply reply = filter.decide(modelMock);
        // Then:
        assertEquals(FilterReply.ACCEPT, reply, "AllowAllModelFilter.decide should always return FilterReply.ACCEPT");
    }

    @Test
    @DisplayName("decide should consistently return ACCEPT on repeated calls")
    void decide_multipleCalls_consistentResult() {
        // Given:
        // (modelMock already prepared)
        // When & Then:
        for (int i = 0; i < 5; i++) {
            assertEquals(FilterReply.ACCEPT, filter.decide(modelMock), "Repeated calls must always return ACCEPT");
        }
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideModels")
    @DisplayName("decide must always return ACCEPT for any Model instance")
    void decide_returnsAccept_forVariousModels(Model model, String description) {
        // When: invoke the filter with the supplied model (could be null)
        FilterReply reply = filter.decide(model);
        // Then: the result must be ACCEPT irrespective of the model's nature
        assertEquals(FilterReply.ACCEPT, reply, () -> "AllowAllModelFilter.decide should return ACCEPT for: " + description);
    }
}
