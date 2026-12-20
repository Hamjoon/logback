import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_allowAll_Test {

//     private ChainedModelFilter chainedModelFilter;

//     class SomeModelLocal implements Model {
    }

    /**
     * Simple {@link Model} implementation used in a few tests.
     */
//     static class SomeModel implements Model {
    }

//     class SomeModelLocal implements Model {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
//         chainedModelFilter = new ChainedModelFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        chainedModelFilter = null;
    }

    @Test
    void allowAll_shouldAddAllowAllModelFilter_andReturnSelf() {
        // GIVEN: a newly created ChainedModelFilter (already set up in @BeforeEach)
        // WHEN: allowAll() is invoked
//         ChainedModelFilter returned = chainedModelFilter.allowAll();
        // THEN: the method returns the same instance (fluent API)
        assertSame(chainedModelFilter, returned, "allowAll() should return the same ChainedModelFilter instance");
        // AND: an AllowAllModelFilter has been added to the internal list
        assertEquals(1, chainedModelFilter.modelFilters.size(), "modelFilters list should contain exactly one filter after allowAll()");
//         assertTrue(chainedModelFilter.modelFilters.get(0) instanceof AllowAllModelFilter, "The added filter should be an instance of AllowAllModelFilter");
    }

//     @Test
//     void allowAll_multipleCalls_appendFilters() {
//         chainedModelFilter.allowAll();
//         // second call
//         chainedModelFilter.allowAll();
//         assertEquals(2, chainedModelFilter.modelFilters.size(), "Two successive allowAll() calls should result in two filters");
//         assertTrue(chainedModelFilter.modelFilters.get(0) instanceof AllowAllModelFilter);
//         assertTrue(chainedModelFilter.modelFilters.get(1) instanceof AllowAllModelFilter);
//     }

//     @Test
//     void allowAll_appendsAfterExistingCustomFilter() throws Exception {
//         // Simulate a custom filter already present in the chain
//         ModelFilter customFilter = new ModelFilter() {
// 
//             @Override
//             public FilterReply decide(Model model) {
//                 return FilterReply.NEUTRAL;
//             }
//         };
//         // Direct access is possible because the field has package visibility,
//         // but we use reflection to illustrate the technique.
//         Field listField = ChainedModelFilter.class.getDeclaredField("modelFilters");
//         listField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<ModelFilter> list = (List<ModelFilter>) listField.get(chainedModelFilter);
//         list.add(customFilter);
//         // Invoke allowAll()
//         chainedModelFilter.allowAll();
//         // Verify that the custom filter is still first and AllowAllModelFilter is last
//         assertEquals(2, chainedModelFilter.modelFilters.size(), "After adding a custom filter and calling allowAll(), size should be 2");
//         assertSame(customFilter, chainedModelFilter.modelFilters.get(0), "Custom filter should remain at index 0");
//         assertTrue(chainedModelFilter.modelFilters.get(1) instanceof AllowAllModelFilter, "Second filter should be an AllowAllModelFilter");
//     }

//     @Test
//     void allowAll_afterDenyAll_preservesOrder() {
//         // adds DenyAllModelFilter
//         chainedModelFilter.denyAll();
//         // adds AllowAllModelFilter
//         chainedModelFilter.allowAll();
//         assertEquals(2, chainedModelFilter.modelFilters.size(), "Chain should contain two filters after denyAll() + allowAll()");
//         assertTrue(chainedModelFilter.modelFilters.get(0) instanceof DenyAllModelFilter, "First filter should be DenyAllModelFilter");
//         assertTrue(chainedModelFilter.modelFilters.get(1) instanceof AllowAllModelFilter, "Second filter should be AllowAllModelFilter");
//     }

//     @Test
//     void allowAll_afterAllowSpecific_preservesOrder() {
//         // Assume SomeModel is a concrete implementation of Model used for testing
//         chainedModelFilter.allow(SomeModel.class);
//         // adds AllowAllModelFilter
//         chainedModelFilter.allowAll();
//         assertEquals(2, chainedModelFilter.modelFilters.size(), "Chain should contain two filters after allow(SomeModel) + allowAll()");
//         // The concrete class of the first filter depends on the implementation of allow(Class)
//         // We only assert that it is not an AllowAllModelFilter.
//         assertFalse(chainedModelFilter.modelFilters.get(0) instanceof AllowAllModelFilter, "First filter should not be an AllowAllModelFilter");
//         assertTrue(chainedModelFilter.modelFilters.get(1) instanceof AllowAllModelFilter, "Second filter should be AllowAllModelFilter");
//     }

//     @Test
//     void allowAll_complexChain_preservesExactOrder() {
//         class SomeModelLocal implements Model {
//         }
//         ChainedModelFilter filter = ChainedModelFilter.newInstance().allowAll().allowAll().deny(SomeModelLocal.class).allowAll();
//         // Expected order: AllowAll, AllowAll, DenySpecific, AllowAll
//         List<ModelFilter> list = filter.modelFilters;
//         assertEquals(4, list.size(), "Complex chain should contain four filters");
//         assertTrue(list.get(0) instanceof AllowAllModelFilter, "1st filter should be AllowAllModelFilter");
//         assertTrue(list.get(1) instanceof AllowAllModelFilter, "2nd filter should be AllowAllModelFilter");
//         // The concrete class for deny(SomeModel) is implementation‑specific; we only check it is not AllowAll
//         assertFalse(list.get(2) instanceof AllowAllModelFilter, "3rd filter should be a deny‑specific filter");
//         assertTrue(list.get(3) instanceof AllowAllModelFilter, "4th filter should be AllowAllModelFilter");
//     }

//     @Test
//     void allowAll_referenceConsistency_manyCalls() {
//         ChainedModelFilter original = chainedModelFilter;
//         for (int i = 0; i < 20; i++) {
//             ChainedModelFilter returned = chainedModelFilter.allowAll();
//             assertSame(original, returned, "allowAll() must always return the original instance");
//         }
//         assertEquals(20, chainedModelFilter.modelFilters.size(), "After 20 calls, size should be 20");
//     }

//     @Test
//     void allowAll_stressTest_100Calls() {
//         for (int i = 0; i < 100; i++) {
//             chainedModelFilter.allowAll();
//         }
//         assertEquals(100, chainedModelFilter.modelFilters.size(), "After 100 calls, size should be 100");
//         // Verify every element is an AllowAllModelFilter
//         for (ModelFilter f : chainedModelFilter.modelFilters) {
//             assertTrue(f instanceof AllowAllModelFilter, "Every filter in the list should be an AllowAllModelFilter");
//         }
//     }

//     @Test
//     void allowAll_nullInternalList_throwsNullPointerException() throws Exception {
//         // Use reflection to corrupt the internal state
//         Field listField = ChainedModelFilter.class.getDeclaredField("modelFilters");
//         listField.setAccessible(true);
//         listField.set(chainedModelFilter, null);
//         Executable call = () -> chainedModelFilter.allowAll();
//         assertThrows(NullPointerException.class, call, "Calling allowAll() when modelFilters is null should throw NPE");
//     }

//     @Test
//     void allowAll_unmodifiableInternalList_throwsUnsupportedOperationException() throws Exception {
//         // Replace the mutable list with an unmodifiable one
//         Field listField = ChainedModelFilter.class.getDeclaredField("modelFilters");
//         listField.setAccessible(true);
//         List<ModelFilter> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
//         listField.set(chainedModelFilter, unmodifiable);
//         Executable call = () -> chainedModelFilter.allowAll();
//         assertThrows(UnsupportedOperationException.class, call, "Calling allowAll() when modelFilters is unmodifiable should propagate the exception");
//     }
}