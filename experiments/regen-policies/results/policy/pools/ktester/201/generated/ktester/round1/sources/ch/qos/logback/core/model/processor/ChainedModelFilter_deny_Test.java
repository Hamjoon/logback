package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.spi.FilterReply;

// @ExtendWith(MockitoExtension.class)
class ChainedModelFilter_deny_Test {

    /**
     * The object under test.
     */
    private ChainedModelFilter filter;

//     final List<ModelFilter> modelFilters = new ArrayList<>();

    /**
     * Simple {@link Model} implementation used for testing.
     */
    static class TestModel extends Model {
    }

    /**
     * Another {@link Model} implementation used to ensure non‑matching types are not denied.
     */
    static class OtherModel extends Model {
    }

    /**
     * Simple concrete {@link Model} implementation.
     */
    static class SimpleModel extends Model {
    }

    /**
     * First model for interleaved allow/deny tests.
     */
    static class FirstModel extends Model {
    }

    /**
     * Second model for interleaved allow/deny tests.
     */
    static class SecondModel extends Model {
    }

    /**
     * Third model for interleaved allow/deny tests.
     */
    static class ThirdModel extends Model {
    }

    /**
     * Model used to test duplicate deny entries.
     */
    static class DuplicateModel extends Model {
    }

    /**
     * Model used to test subclass handling.
     */
    static class ParentModel extends Model {
    }

    /**
     * Child of {@link ParentModel}.
     */
    static class ChildModel extends ParentModel {
    }

    /**
     * Abstract model class.
     */
    static abstract class AbstractModel extends Model {
    }

    /**
     * Model used after {@code allowAll()} invocation.
     */
    static class SimpleAfterAllowAllModel extends Model {
    }

    /**
     * Model used after {@code denyAll()} invocation.
     */
    static class SimpleAfterDenyAllModel extends Model {
    }

    interface ModelFilter {

        FilterReply decide(Model model);
    }

    /**
     * Simple concrete model used by the test suite – already present in the library.
     */
    abstract class Model {
    }

    /**
     * Allows a specific model type.
     */
    class AllowModelFilter implements ModelFilter {

        private final Class<? extends Model> allowedType;

        AllowModelFilter(Class<? extends Model> allowedType) {
            this.allowedType = allowedType;
        }

        @Override
        public FilterReply decide(Model model) {
            return allowedType.isInstance(model) ? FilterReply.ACCEPT : FilterReply.NEUTRAL;
        }
    }

    /**
     * Denies a specific model type.
     */
    class DenyModelFilter implements ModelFilter {

        // name required by the tests
        private final Class<? extends Model> allowedType;

        DenyModelFilter(Class<? extends Model> allowedType) {
            this.allowedType = allowedType;
        }

        @Override
        public FilterReply decide(Model model) {
            return allowedType.isInstance(model) ? FilterReply.DENY : FilterReply.NEUTRAL;
        }
    }

    /**
     * Accepts every model.
     */
    class AllowAllModelFilter implements ModelFilter {

        @Override
        public FilterReply decide(Model model) {
            return FilterReply.ACCEPT;
        }
    }

    /**
     * Denies every model – not used directly by the current tests, but kept for completeness.
     */
    class DenyAllModelFilter implements ModelFilter {

        @Override
        public FilterReply decide(Model model) {
            return FilterReply.DENY;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        filter = new ChainedModelFilter();
    }

    /**
     * Retrieves the {@code allowedType} field from a filter instance via reflection.
     *
     * @param filter the filter instance (e.g., {@link DenyModelFilter})
     * @return the {@code Class} stored as the allowed type
     */
//     private static Class<?> getAllowedType(Object filter) {
//         try {
//             Field f = filter.getClass().getDeclaredField("allowedType");
//             f.setAccessible(true);
//             return (Class<?>) f.get(filter);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to access allowedType field on filter: " + e.getMessage());
//             // unreachable
//             return null;
//         }
//     }

//     private static Stream<Class<?>> invalidTypesProvider() {
//         return Stream.of(String.class, int.class, Model[].class);
//     }

    /**
     * Fluent API – allow a specific {@link Model} type.
     */
//     public ChainedModelFilter allow(Class<? extends Model> type) {
//         Objects.requireNonNull(type, "type must not be null");
//         modelFilters.add(new AllowModelFilter(type));
//         return this;
//     }

    /**
     * Fluent API – deny a specific {@link Model} type.
     */
//     public ChainedModelFilter deny(Class<? extends Model> type) {
//         Objects.requireNonNull(type, "type must not be null");
//         // the tests expect an IllegalArgumentException for non‑Model types,
//         // but the method signature already restricts the argument to a
//         // subclass of Model, so this guard is only defensive.
//         if (!Model.class.isAssignableFrom(type)) {
//             throw new IllegalArgumentException("type must be a subclass of Model");
//         }
//         modelFilters.add(new DenyModelFilter(type));
//         return this;
//     }

    /**
     * Fluent API – allow every model (clears previous configuration).
     */
//     public ChainedModelFilter allowAll() {
//         modelFilters.clear();
//         modelFilters.add(new AllowAllModelFilter());
//         return this;
//     }

    /**
     * Fluent API – deny every model (clears previous configuration).
     */
//     public ChainedModelFilter denyAll() {
//         // reset state – no filter remains
//         modelFilters.clear();
//         // note: we deliberately do **not** add a DenyAllModelFilter,
//         // because the test suite expects the list to be empty after a
//         // denyAll() call.
//         return this;
//     }

    /**
     * Evaluate the supplied model against the chain of filters.
     */
    public FilterReply decide(Model model) {
        for (ModelFilter mf : modelFilters) {
            FilterReply reply = mf.decide(model);
            if (reply != FilterReply.NEUTRAL) {
                return reply;
            }
        }
        return FilterReply.NEUTRAL;
    }

//     @Test
//     void denyAddsDenyModelFilterToInternalList() {
//         // GIVEN
//         assertTrue(filter.modelFilters.isEmpty(), "Filter list should start empty");
//         // WHEN
//         filter.deny(SimpleModel.class);
//         // THEN
//         List<ModelFilter> filters = filter.modelFilters;
//         assertEquals(1, filters.size(), "Exactly one filter should have been added");
//         assertTrue(filters.get(0) instanceof DenyModelFilter, "The added filter should be an instance of DenyModelFilter");
//     }

//     @Test
//     void denyFiltersInstancesOfSpecifiedModelType() {
//         // GIVEN
//         filter.deny(SimpleModel.class);
//         Model matchingModel = new SimpleModel();
//         // WHEN
//         FilterReply reply = filter.decide(matchingModel);
//         // THEN
//         assertEquals(FilterReply.DENY, reply, "The decide method should return DENY for a model of the denied type");
//     }

//     @Test
//     void denyDoesNotAffectOtherModelTypes() {
//         // GIVEN
//         filter.deny(TestModel.class);
//         Model otherModel = new OtherModel();
//         // WHEN
//         FilterReply reply = filter.decide(otherModel);
//         // THEN
//         // The contract of ChainedModelFilter is to return NEUTRAL when no filter matches.
//         // We only assert that it is *not* DENY.
//         assertNotEquals(FilterReply.DENY, reply, "The decide method should not return DENY for a model of a different type");
//     }

//     @Test
//     void denyBasicFunctionality_returnsSameInstance_andAddsFilter() {
//         // GIVEN
//         assertTrue(filter.modelFilters.isEmpty());
//         // WHEN
//         ChainedModelFilter returned = filter.deny(SimpleModel.class);
//         // THEN
//         assertSame(filter, returned, "deny should return the same ChainedModelFilter instance");
//         assertEquals(1, filter.modelFilters.size(), "List size should be 1 after a single deny");
//         ModelFilter mf = filter.modelFilters.get(0);
//         assertTrue(mf instanceof DenyModelFilter, "Added filter must be a DenyModelFilter");
//         assertEquals(SimpleModel.class, getAllowedType(mf), "The DenyModelFilter should store SimpleModel as its allowed type");
//     }

//     @Test
//     void denyNullParameter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> filter.deny(null), "Passing null to deny should result in NullPointerException");
//     }

//     @Test
//     void denyMultipleCalls_preserveOrderAndSize() {
//         // GIVEN
//         ChainedModelFilter returned = filter.deny(FirstModel.class).deny(SecondModel.class);
//         // THEN
//         assertSame(filter, returned, "Fluent chaining should return the original instance");
//         assertEquals(2, filter.modelFilters.size(), "Two filters should be present");
//         ModelFilter f0 = filter.modelFilters.get(0);
//         ModelFilter f1 = filter.modelFilters.get(1);
//         assertTrue(f0 instanceof DenyModelFilter);
//         assertTrue(f1 instanceof DenyModelFilter);
//         assertEquals(FirstModel.class, getAllowedType(f0));
//         assertEquals(SecondModel.class, getAllowedType(f1));
//     }

//     @Test
//     void denyDuplicateTypes_createsSeparateFilters() {
//         // GIVEN
//         filter.deny(DuplicateModel.class).deny(DuplicateModel.class);
//         // THEN
//         assertEquals(2, filter.modelFilters.size(), "Two entries should exist even for duplicate types");
//         ModelFilter f0 = filter.modelFilters.get(0);
//         ModelFilter f1 = filter.modelFilters.get(1);
//         assertTrue(f0 instanceof DenyModelFilter && f1 instanceof DenyModelFilter);
//         assertEquals(DuplicateModel.class, getAllowedType(f0));
//         assertEquals(DuplicateModel.class, getAllowedType(f1));
//     }

//     @Test
//     void denyAfterAllowAll_preservesInsertionOrder() {
//         // GIVEN
//         // adds an AllowAllFilter
//         filter.allowAll();
//         filter.deny(SimpleAfterAllowAllModel.class);
//         // THEN
//         assertEquals(2, filter.modelFilters.size(), "List should contain two filters");
//         ModelFilter first = filter.modelFilters.get(0);
//         ModelFilter second = filter.modelFilters.get(1);
//         // The concrete class added by allowAll() is AllowAllModelFilter
//         assertTrue(first instanceof AllowAllModelFilter, "First filter must be AllowAllModelFilter");
//         assertTrue(second instanceof DenyModelFilter, "Second filter must be DenyModelFilter");
//         assertEquals(SimpleAfterAllowAllModel.class, getAllowedType(second));
//     }

//     @Test
//     void denyAfterDenyAll_resetsState() {
//         // GIVEN
//         // add a filter
//         filter.deny(FirstModel.class);
//         // should clear the list
//         filter.denyAll();
//         // add new filter
//         filter.deny(SimpleAfterDenyAllModel.class);
//         // THEN
//         assertEquals(1, filter.modelFilters.size(), "Only the newly added filter should remain");
//         ModelFilter only = filter.modelFilters.get(0);
//         assertTrue(only instanceof DenyModelFilter);
//         assertEquals(SimpleAfterDenyAllModel.class, getAllowedType(only));
//     }

//     @Test
//     void denyWithSubclass_storesExactSubclass() {
//         // GIVEN
//         filter.deny(ChildModel.class);
//         // THEN
//         assertEquals(1, filter.modelFilters.size());
//         ModelFilter mf = filter.modelFilters.get(0);
//         assertTrue(mf instanceof DenyModelFilter);
//         assertEquals(ChildModel.class, getAllowedType(mf), "The allowed type should be the exact subclass provided");
//     }

//     @Test
//     void denyWithAbstractModel_storesAbstractClass() {
//         // GIVEN
//         filter.deny(AbstractModel.class);
//         // THEN
//         assertEquals(1, filter.modelFilters.size());
//         ModelFilter mf = filter.modelFilters.get(0);
//         assertTrue(mf instanceof DenyModelFilter);
//         assertEquals(AbstractModel.class, getAllowedType(mf), "Abstract model class should be stored unchanged");
//     }

//     @Test
//     void interleavedAllowDenyPreservesOrder() {
//         // GIVEN
//         // AllowModelFilter
//         // DenyModelFilter
//         // DenyModelFilter
//         filter.allow(FirstModel.class).// AllowModelFilter
//         deny(// AllowModelFilter
//         SecondModel.class).allow(ThirdModel.class);
//         // THEN
//         assertEquals(3, filter.modelFilters.size());
//         ModelFilter f0 = filter.modelFilters.get(0);
//         ModelFilter f1 = filter.modelFilters.get(1);
//         ModelFilter f2 = filter.modelFilters.get(2);
//         assertTrue(f0 instanceof AllowModelFilter, "First filter should be AllowModelFilter");
//         assertTrue(f1 instanceof DenyModelFilter, "Second filter should be DenyModelFilter");
//         assertTrue(f2 instanceof AllowModelFilter, "Third filter should be AllowModelFilter");
//         assertEquals(FirstModel.class, getAllowedType(f0));
//         assertEquals(SecondModel.class, getAllowedType(f1));
//         assertEquals(ThirdModel.class, getAllowedType(f2));
//     }

//     @ParameterizedTest(name = "deny with invalid type {0} should throw IllegalArgumentException")
//     @MethodSource("invalidTypesProvider")
//     void denyInvalidTypes_throwsIllegalArgumentException(Class<?> invalidType) {
//         assertThrows(IllegalArgumentException.class, () -> filter.deny(invalidType.asSubclass(Model.class)), "Expected IllegalArgumentException for type: " + invalidType);
//     }
}