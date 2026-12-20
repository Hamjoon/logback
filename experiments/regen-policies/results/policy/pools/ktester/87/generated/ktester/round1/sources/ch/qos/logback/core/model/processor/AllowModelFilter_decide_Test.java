package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AllowModelFilter_decide_Test {

    private AllowModelFilter filter;

    private Model allowedModel;

    private Model otherModel;

    private Class<? extends Model> allowedModelClass;

    // -----------------------------------------------------------------
    static class AllowedModel extends Model {
        // No additional behaviour needed for the test
    }

    static class OtherModel extends Model {
        // No additional behaviour needed for the test
    }

    /**
     * Additional model used for the “MyModel” scenarios in the JSON test cases.
     */
    static class MyModel extends Model {
    }

    /**
     * Subclass of {@link MyModel} – used to verify that subclassing does not count as an exact match.
     */
    static class MySubModel extends MyModel {
    }

    /**
     * Simple holder class for the parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final AllowModelFilter filter;

        final Model model;

        final FilterReply expected;

        ArgumentsHolder(AllowModelFilter filter, Model model, FilterReply expected) {
            this.filter = filter;
            this.model = model;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "filterAllowed=" + (filter.allowedModelType == null ? "null" : filter.allowedModelType.getSimpleName()) + ", modelClass=" + (model == null ? "null" : model.getClass().getSimpleName()) + ", expected=" + expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete class that is allowed by the filter
        allowedModelClass = AllowedModel.class;
        filter = new AllowModelFilter(allowedModelClass);
        // Create instances of the two model types
        allowedModel = new AllowedModel();
        otherModel = new OtherModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy
        filter = null;
        allowedModel = null;
        otherModel = null;
    }

    // -----------------------------------------------------------------
    private static Stream<ArgumentsHolder> decisionProvider() {
        return Stream.of(// Exact match → ACCEPT
        new ArgumentsHolder(new AllowModelFilter(MyModel.class), new MyModel(), FilterReply.ACCEPT), // Different class → NEUTRAL
        new ArgumentsHolder(new AllowModelFilter(MyModel.class), new OtherModel(), FilterReply.NEUTRAL));
    }

    @Test
    void decide_ShouldReturnAccept_WhenModelClassMatchesAllowedType() {
        // given – filter already configured for AllowedModel (setupBeforeEach)
        // when
        FilterReply reply = filter.decide(allowedModel);
        // then
        assertEquals(FilterReply.ACCEPT, reply, "Filter should ACCEPT when the model class matches the allowed type");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenModelClassDoesNotMatchAllowedType() {
        // given – filter already configured for AllowedModel (setupBeforeEach)
        // when
        FilterReply reply = filter.decide(otherModel);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "Filter should return NEUTRAL when the model class does not match the allowed type");
    }

    @Test
    void decide_ShouldThrowNPE_WhenModelIsNull() {
        // given
        AllowModelFilter f = new AllowModelFilter(MyModel.class);
        // when / then
        assertThrows(NullPointerException.class, () -> f.decide(null), "Passing a null model should raise NullPointerException");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenAllowedModelTypeIsNull_AndModelIsNotNull() {
        // given
        AllowModelFilter f = new AllowModelFilter(null);
        Model model = new MyModel();
        // when
        FilterReply reply = f.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "When allowedModelType is null, any non‑null model must yield NEUTRAL");
    }

    @Test
    void decide_ShouldThrowNPE_WhenAllowedModelTypeIsNull_AndModelIsNull() {
        // given
        AllowModelFilter f = new AllowModelFilter(null);
        // when / then
        assertThrows(NullPointerException.class, () -> f.decide(null), "Even with a null allowedModelType, a null model should still cause NPE");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenModelIsSubclassOfAllowedType() {
        // given – allowed type is MyModel, model is MySubModel (subclass)
        AllowModelFilter f = new AllowModelFilter(MyModel.class);
        Model model = new MySubModel();
        // when
        FilterReply reply = f.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "A subclass instance should not be considered an exact match and must return NEUTRAL");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenModelIsDynamicProxy() {
        // given – a dynamic proxy that implements Model
        AllowModelFilter f = new AllowModelFilter(MyModel.class);
        Model proxyModel = (Model) Proxy.newProxyInstance(Model.class.getClassLoader(), new Class[] { Model.class }, new InvocationHandler() {

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                // Simple stub: return default values where needed
                if (method.getName().equals("toString")) {
                    return "ModelProxy";
                }
                return null;
            }
        });
        // when
        FilterReply reply = f.decide(proxyModel);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "A dynamic proxy's runtime class is not the allowed type, so NEUTRAL is expected");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenAllowedModelTypeIsInterfaceModel() {
        // given – allowed type is the Model interface itself
        AllowModelFilter f = new AllowModelFilter(Model.class);
        // concrete implementation
        Model model = new MyModel();
        // when
        FilterReply reply = f.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "Even though MyModel implements Model, the runtime class is not Model, so NEUTRAL is expected");
    }

    @ParameterizedTest(name = "{index} => filter={0}, model={1}, expected={2}")
    @MethodSource("decisionProvider")
    void decide_ParameterizedTests(ArgumentsHolder holder) {
        FilterReply actual = holder.filter.decide(holder.model);
        assertEquals(holder.expected, actual);
    }
}