package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_deny_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ChainedModelFilter filter;

    /**
     * Another {@link Model} implementation that is *not* the denied type.
     */
    private static class OtherModel extends Model {
        // Empty on purpose.
    }

    private static class MyModel extends Model {
    }

    private static class AnotherModel extends Model {
    }

    private static abstract class AbstractModel extends Model {
    }

    private static class DummyModel extends Model {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter for each test to avoid cross‑test contamination.
        filter = new ChainedModelFilter();
    }

    /**
     * If the supplied filter is a {@code DenyModelFilter}, returns the
     *  {@code Class<? extends Model>} it was constructed with; otherwise {@code null}.
     */
    private Class<? extends Model> getAllowedTypeFromDenyFilter(Object denyFilter) throws Exception {
        // The concrete class name is not part of the public API, so we look for a
        // field of type {@code Class} inside the filter instance.
        for (Field field : denyFilter.getClass().getDeclaredFields()) {
            if (Class.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                Class<? extends Model> type = (Class<? extends Model>) field.get(denyFilter);
                return type;
            }
        }
        return null;
    }

    private static Stream<Class<? extends Model>> allowedTypesProvider() {
        // Explicit generic to help the compiler infer the correct type.
        return Stream.<Class<? extends Model>>of(MyModel.class, AbstractModel.class);
    }

    @Test
    @DisplayName("deny() adds a filter that denies the specified Model type")
    void denyAddsDenyFilterForGivenType() {
        // GIVEN – a fresh ChainedModelFilter (already created in @BeforeEach)
        // WHEN – we deny DummyModel
        ChainedModelFilter returned = filter.deny(DummyModel.class);
        // THEN – the method returns the same instance (fluent API)
        assertSame(filter, returned, "deny() should return the same ChainedModelFilter instance for chaining");
        // AND – a model of the denied type is rejected
        Model deniedInstance = new DummyModel();
        FilterReply replyForDenied = filter.decide(deniedInstance);
        assertEquals(FilterReply.DENY, replyForDenied, "A model of the denied type should be filtered out with FilterReply.DENY");
        // AND – a model of a different type is not denied (should be NEUTRAL)
        Model otherInstance = new OtherModel();
        FilterReply replyForOther = filter.decide(otherInstance);
        assertEquals(FilterReply.NEUTRAL, replyForOther, "A model of a type not explicitly denied should result in FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("multiple deny() calls accumulate filters")
    void multipleDeniesAccumulate() {
        // GIVEN – a fresh filter
        filter.deny(DummyModel.class).deny(OtherModel.class);
        // WHEN – we evaluate a DummyModel instance
        FilterReply replyDummy = filter.decide(new DummyModel());
        // THEN – it is denied
        assertEquals(FilterReply.DENY, replyDummy, "DummyModel should be denied after being added to the deny list");
        // WHEN – we evaluate an OtherModel instance
        FilterReply replyOther = filter.decide(new OtherModel());
        // THEN – it is also denied
        assertEquals(FilterReply.DENY, replyOther, "OtherModel should be denied after being added to the deny list");
    }

    @Test
    @DisplayName("deny(null) throws NullPointerException")
    void denyNullThrowsException() {
        // GIVEN – a fresh filter
        // WHEN / THEN – passing null should result in NPE
        assertThrows(NullPointerException.class, () -> filter.deny(null), "Calling deny(null) must throw NullPointerException");
    }

    /**
     * Returns the internal {@code modelFilters} list via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<ModelFilter> getModelFilters() throws Exception {
        Field f = ChainedModelFilter.class.getDeclaredField("modelFilters");
        f.setAccessible(true);
        return (List<ModelFilter>) f.get(filter);
    }

    @ParameterizedTest(name = "deny({0}) adds a DenyModelFilter and returns the same instance")
    @MethodSource("allowedTypesProvider")
    @DisplayName("deny() adds a DenyModelFilter for concrete and abstract Model subclasses")
    void denyAddsFilterAndReturnsSameInstance(Class<? extends Model> allowedType) throws Exception {
        // WHEN
        ChainedModelFilter returned = filter.deny(allowedType);
        // THEN – fluent API
        assertSame(filter, returned, "deny() must return the same ChainedModelFilter instance");
        // AND – internal list contains exactly one filter
        List<ModelFilter> list = getModelFilters();
        assertEquals(1, list.size(), "modelFilters size should be 1 after a single deny() call");
        // AND – the filter is a DenyModelFilter for the supplied type
        ModelFilter added = list.get(0);
        assertTrue(added.getClass().getSimpleName().contains("Deny"), "The added filter should be a DenyModelFilter (class name contains 'Deny')");
        Class<? extends Model> extracted = getAllowedTypeFromDenyFilter(added);
        assertNotNull(extracted, "Unable to read allowed type from DenyModelFilter via reflection");
        assertEquals(allowedType, extracted, "The DenyModelFilter must store the allowed type that was passed to deny()");
    }

    @Test
    @DisplayName("multiple deny() calls accumulate filters in order")
    void multipleDeniesAccumulateDifferentTypes() throws Exception {
        // WHEN
        filter.deny(MyModel.class).deny(AnotherModel.class);
        // THEN – internal list size is 2
        List<ModelFilter> list = getModelFilters();
        assertEquals(2, list.size(), "Two deny() calls should result in two entries");
        // AND – first entry corresponds to MyModel
        ModelFilter first = list.get(0);
        assertTrue(first.getClass().getSimpleName().contains("Deny"));
        assertEquals(MyModel.class, getAllowedTypeFromDenyFilter(first), "First DenyModelFilter must hold MyModel.class");
        // AND – second entry corresponds to AnotherModel
        ModelFilter second = list.get(1);
        assertTrue(second.getClass().getSimpleName().contains("Deny"));
        assertEquals(AnotherModel.class, getAllowedTypeFromDenyFilter(second), "Second DenyModelFilter must hold AnotherModel.class");
    }

    @Test
    @DisplayName("repeated deny() calls with the same type create distinct filters")
    void repeatedDeniesSameTypePreserveOrder() throws Exception {
        filter.deny(MyModel.class).deny(MyModel.class);
        List<ModelFilter> list = getModelFilters();
        assertEquals(2, list.size(), "Two calls with the same type must produce two entries");
        // Verify both are DenyModelFilter and keep the same allowed type
        for (int i = 0; i < 2; i++) {
            ModelFilter mf = list.get(i);
            assertTrue(mf.getClass().getSimpleName().contains("Deny"), "Entry " + i + " should be a DenyModelFilter");
            assertEquals(MyModel.class, getAllowedTypeFromDenyFilter(mf), "Entry " + i + " must store MyModel.class as allowed type");
        }
        // Ensure they are distinct objects (order matters)
        assertNotSame(list.get(0), list.get(1), "Each deny() call must create a new filter instance");
    }

    @Test
    @DisplayName("fluent chaining with allowAll() and denyAll() preserves order")
    void fluentChainingWithAllowAllAndDenyAll() throws Exception {
        // Build a mixed chain
        filter.deny(MyModel.class).deny(AnotherModel.class).allowAll().denyAll();
        List<ModelFilter> list = getModelFilters();
        assertEquals(4, list.size(), "Chain should contain four filters");
        // 0 – Deny MyModel
        assertTrue(list.get(0).getClass().getSimpleName().contains("Deny"));
        assertEquals(MyModel.class, getAllowedTypeFromDenyFilter(list.get(0)));
        // 1 – Deny AnotherModel
        assertTrue(list.get(1).getClass().getSimpleName().contains("Deny"));
        assertEquals(AnotherModel.class, getAllowedTypeFromDenyFilter(list.get(1)));
        // 2 – AllowAll (class name should contain 'AllowAll')
        assertTrue(list.get(2).getClass().getSimpleName().contains("AllowAll"), "Third filter should be an AllowAll filter");
        // 3 – DenyAll (class name should contain 'DenyAll')
        assertTrue(list.get(3).getClass().getSimpleName().contains("DenyAll"), "Fourth filter should be a DenyAll filter");
    }
}
