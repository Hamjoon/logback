import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_allow_Test {

//     private ChainedModelFilter filter;

    /* --------------------------------------------------------------------- *
     * Dummy model classes used throughout the tests
     * --------------------------------------------------------------------- */
//     static class DummyModel implements Model {
    }

//     static class FirstModel implements Model {
    }

//     static class SecondModel implements Model {
    }

//     static class DuplicateModel implements Model {
    }

//     static class ConcreteModel implements Model {
    }

//     abstract static class AbstractModel implements Model {
    }

//     static class ModelA implements Model {
    }

//     static class ModelB implements Model {
    }

//     static class ModelC implements Model {
    }

//     static class ModelD implements Model {
    }

//     static class ModelE implements Model {
    }

//     static class BaseModel implements Model {
    }

//     static class DerivedModel extends BaseModel implements Model {
    }

//     static class SpecialModel implements Model {
    }

//     static class AnotherModel implements Model {
    }

//     static class SomeModel implements Model {
    }

//     static class FirstMixedModel implements Model {
    }

//     static class SecondMixedModel implements Model {
    }

    /**
     * Private static inner model class – visibility must not affect {@code allow()}.
     */
    private static class Outer {

//         private static class InnerModel implements Model {
        }
    }

//     private static class InnerModel implements Model {
    }

//     private static class InnerModel implements Model {
    }

    @BeforeEach
    void setupBeforeEach() {
//         filter = new ChainedModelFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        filter = null;
    }

    /* -----------------------------------------------------------
    Helper to retrieve the last added AllowModelFilter
    -----------------------------------------------------------
     */
//     private AllowModelFilter lastAllowFilter() {
//         List<ModelFilter> list = filter.modelFilters;
//         assertFalse(list.isEmpty(), "modelFilters should not be empty");
//         ModelFilter mf = list.get(list.size() - 1);
//         assertTrue(mf instanceof AllowModelFilter, "Last filter must be an AllowModelFilter");
//         return (AllowModelFilter) mf;
//     }

//     private static Stream<Class<? extends Model>> duplicateModelProvider() {
//         return Stream.of(ChainedModelFilter_allow_Test.DuplicateModel.class, ChainedModelFilter_allow_Test.DummyModel.class);
//     }

//     @Test
//     void allowAddsAllowModelFilter() {
//         // Given
//         int initialSize = filter.modelFilters.size();
//         // When
//         filter.allow(ChainedModelFilter_allow_Test.DummyModel.class);
//         // Then
//         assertEquals(initialSize + 1, filter.modelFilters.size(), "modelFilters should contain one more element after allow()");
//         Object added = filter.modelFilters.get(filter.modelFilters.size() - 1);
//         assertTrue(added instanceof AllowModelFilter, "The added filter should be an instance of AllowModelFilter");
//         // Verify that the AllowModelFilter holds the correct allowed type.
//         AllowModelFilter allowFilter = (AllowModelFilter) added;
//         assertEquals(ChainedModelFilter_allow_Test.DummyModel.class, allowFilter.getAllowedType(), "AllowModelFilter should store the class passed to allow()");
//     }

//     @Test
//     void allowReturnsSameInstanceForChaining() {
//         // When
//         ChainedModelFilter returned = filter.allow(ChainedModelFilter_allow_Test.DummyModel.class);
//         // Then
//         assertSame(filter, returned, "allow() should return the same ChainedModelFilter instance for chaining");
//     }

//     @Test
//     void allowMultipleCallsPreserveOrderAndReturnSameInstance() {
//         filter.allow(ChainedModelFilter_allow_Test.DummyModel.class).allow(ChainedModelFilter_allow_Test.FirstModel.class).allow(ChainedModelFilter_allow_Test.SecondModel.class);
//         assertEquals(3, filter.modelFilters.size(), "Three filters must have been added");
//         assertSame(filter, filter, "Instance should stay the same after multiple calls");
//         assertEquals(ChainedModelFilter_allow_Test.DummyModel.class, ((AllowModelFilter) (filter.modelFilters.get(0))).getAllowedType(), "First filter must correspond to DummyModel");
//         assertEquals(ChainedModelFilter_allow_Test.FirstModel.class, ((AllowModelFilter) (filter.modelFilters.get(1))).getAllowedType(), "Second filter must correspond to FirstModel");
//         assertEquals(ChainedModelFilter_allow_Test.SecondModel.class, ((AllowModelFilter) (filter.modelFilters.get(2))).getAllowedType(), "Third filter must correspond to SecondModel");
//     }

    @Test
    void allowNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> filter.allow(null), "Calling allow(null) should throw NullPointerException");
    }

//     @Test
//     void allowDuplicateClassAddsSeparateFilters() {
//         filter.allow(ChainedModelFilter_allow_Test.DuplicateModel.class);
//         filter.allow(ChainedModelFilter_allow_Test.DuplicateModel.class);
//         assertEquals(2, filter.modelFilters.size(), "Two filters must be present");
//         assertEquals(ChainedModelFilter_allow_Test.DuplicateModel.class, ((AllowModelFilter) (filter.modelFilters.get(0))).getAllowedType(), "First filter allowed type");
//         assertEquals(ChainedModelFilter_allow_Test.DuplicateModel.class, ((AllowModelFilter) (filter.modelFilters.get(1))).getAllowedType(), "Second filter allowed type");
//     }

//     @Test
//     void allowViaNewInstanceSupportsFluentChaining() {
//         ChainedModelFilter chain = ChainedModelFilter.newInstance().allow(ChainedModelFilter_allow_Test.ConcreteModel.class).allow(ChainedModelFilter_allow_Test.AbstractModel.class);
//         // Verify that a fresh instance is returned by newInstance()
//         assertSame(chain, ChainedModelFilter.newInstance().allow(ChainedModelFilter_allow_Test.ConcreteModel.class), "newInstance() returns a fresh object");
//         assertEquals(2, chain.modelFilters.size(), "Two filters should have been added via chaining");
//         assertEquals(ChainedModelFilter_allow_Test.ConcreteModel.class, ((AllowModelFilter) (chain.modelFilters.get(0))).getAllowedType(), "First allowed type");
//         assertEquals(ChainedModelFilter_allow_Test.AbstractModel.class, ((AllowModelFilter) (chain.modelFilters.get(1))).getAllowedType(), "Second allowed type");
//     }

//     @Test
//     void allowAcceptsAbstractModelSubclass() {
//         filter.allow(ChainedModelFilter_allow_Test.AbstractModel.class);
//         AllowModelFilter amf = lastAllowFilter();
//         assertEquals(ChainedModelFilter_allow_Test.AbstractModel.class, amf.getAllowedType(), "Allow should store abstract class reference");
//     }

//     @Test
//     void allowAcceptsPrivateStaticInnerModel() {
//         filter.allow(ChainedModelFilter_allow_Test.Outer.InnerModel.class);
//         AllowModelFilter amf = lastAllowFilter();
//         assertEquals(ChainedModelFilter_allow_Test.Outer.InnerModel.class, amf.getAllowedType(), "Allow should work with private static inner classes");
//     }

//     @Test
//     void allowAfterDenyAppendsAtEnd() {
//         // existing deny filter
//         filter.deny(ChainedModelFilter_allow_Test.SomeModel.class);
//         filter.allow(ChainedModelFilter_allow_Test.FirstModel.class);
//         assertEquals(2, filter.modelFilters.size(), "List should contain the original deny and the new allow");
//         assertTrue(filter.modelFilters.get(0) instanceof DenyModelFilter, "First element must be a DenyModelFilter");
//         assertTrue(filter.modelFilters.get(1) instanceof AllowModelFilter, "Second element must be an AllowModelFilter");
//         assertEquals(ChainedModelFilter_allow_Test.FirstModel.class, ((AllowModelFilter) (filter.modelFilters.get(1))).getAllowedType(), "Allow filter must store FirstModel");
//     }

//     @Test
//     void allowAfterMixedFiltersPreservesOrder() {
//         filter.deny(ChainedModelFilter_allow_Test.FirstMixedModel.class);
//         filter.allow(ChainedModelFilter_allow_Test.SecondMixedModel.class);
//         filter.deny(ChainedModelFilter_allow_Test.SomeModel.class);
//         filter.allow(ChainedModelFilter_allow_Test.FirstModel.class);
//         assertEquals(4, filter.modelFilters.size(), "Four filters should be present");
//         assertTrue(filter.modelFilters.get(0) instanceof DenyModelFilter);
//         assertTrue(filter.modelFilters.get(1) instanceof AllowModelFilter);
//         assertTrue(filter.modelFilters.get(2) instanceof DenyModelFilter);
//         assertTrue(filter.modelFilters.get(3) instanceof AllowModelFilter);
//         assertEquals(ChainedModelFilter_allow_Test.FirstModel.class, ((AllowModelFilter) (filter.modelFilters.get(3))).getAllowedType(), "Last filter must be Allow for FirstModel");
//     }

//     @Test
//     void allowFiveChainedCallsMaintainOrder() {
//         filter.allow(ChainedModelFilter_allow_Test.ModelA.class).allow(ChainedModelFilter_allow_Test.ModelB.class).allow(ChainedModelFilter_allow_Test.ModelC.class).allow(ChainedModelFilter_allow_Test.ModelD.class).allow(ChainedModelFilter_allow_Test.ModelE.class);
//         assertEquals(5, filter.modelFilters.size(), "Five filters must have been added");
//         Class<?>[] expected = new Class<?>[] { ChainedModelFilter_allow_Test.ModelA.class, ChainedModelFilter_allow_Test.ModelB.class, ChainedModelFilter_allow_Test.ModelC.class, ChainedModelFilter_allow_Test.ModelD.class, ChainedModelFilter_allow_Test.ModelE.class };
//         for (int i = 0; i < expected.length; i++) {
//             assertEquals(expected[i], ((AllowModelFilter) (filter.modelFilters.get(i))).getAllowedType(), ("Filter at position " + i) + " must match expected type");
//         }
//     }

//     @Test
//     void allowSuperclassAndSubclassAreBothAccepted() {
//         filter.allow(ChainedModelFilter_allow_Test.BaseModel.class).allow(ChainedModelFilter_allow_Test.DerivedModel.class);
//         assertEquals(2, filter.modelFilters.size(), "Two filters must be present");
//         assertEquals(ChainedModelFilter_allow_Test.BaseModel.class, ((AllowModelFilter) (filter.modelFilters.get(0))).getAllowedType(), "First filter must be BaseModel");
//         assertEquals(ChainedModelFilter_allow_Test.DerivedModel.class, ((AllowModelFilter) (filter.modelFilters.get(1))).getAllowedType(), "Second filter must be DerivedModel");
//     }

//     @Test
//     void allowAfterAllowAllKeepsExistingFilters() {
//         // assume this adds a special filter or sets a flag
//         filter.allowAll();
//         int sizeBefore = filter.modelFilters.size();
//         filter.allow(ChainedModelFilter_allow_Test.SpecialModel.class);
//         assertEquals(sizeBefore + 1, filter.modelFilters.size(), "allow() after allowAll() must add one more filter without removing existing ones");
//         assertEquals(ChainedModelFilter_allow_Test.SpecialModel.class, ((AllowModelFilter) (filter.modelFilters.get(filter.modelFilters.size() - 1))).getAllowedType(), "Last filter must be for SpecialModel");
//     }

//     @Test
//     void allowAfterDenyAllKeepsExistingFilters() {
//         // assume this adds a special filter or sets a flag
//         filter.denyAll();
//         int sizeBefore = filter.modelFilters.size();
//         filter.allow(ChainedModelFilter_allow_Test.AnotherModel.class);
//         assertEquals(sizeBefore + 1, filter.modelFilters.size(), "allow() after denyAll() must add one more filter without removing existing ones");
//         assertEquals(ChainedModelFilter_allow_Test.AnotherModel.class, ((AllowModelFilter) (filter.modelFilters.get(filter.modelFilters.size() - 1))).getAllowedType(), "Last filter must be for AnotherModel");
//     }

//     @Test
//     void allowNonModelClassThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> filter.allow(((Class<? extends Model>) (String.class))), "Passing a non‑Model class should raise IllegalArgumentException");
//     }

//     @Test
//     void allowPrimitiveClassThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> filter.allow(((Class<? extends Model>) (int.class))), "Passing a primitive class should raise IllegalArgumentException");
//     }

//     @Test
//     void allowArrayClassThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> filter.allow(((Class<? extends Model>) (Model[].class))), "Passing an array class should raise IllegalArgumentException");
//     }

//     @ParameterizedTest
//     @MethodSource("duplicateModelProvider")
//     void allowDuplicateClassesAreAddedIndependently(Class<? extends Model> modelClass) {
//         filter.allow(modelClass);
//         filter.allow(modelClass);
//         assertEquals(2, filter.modelFilters.size(), "Two separate filters should exist for duplicate class " + modelClass.getSimpleName());
//         assertEquals(modelClass, ((AllowModelFilter) (filter.modelFilters.get(0))).getAllowedType(), "First filter allowed type");
//         assertEquals(modelClass, ((AllowModelFilter) (filter.modelFilters.get(1))).getAllowedType(), "Second filter allowed type");
//     }
}