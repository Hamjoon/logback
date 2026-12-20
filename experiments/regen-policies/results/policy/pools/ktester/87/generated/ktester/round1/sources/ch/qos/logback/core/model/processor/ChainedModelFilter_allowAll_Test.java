import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_allowAll_Test {

    /**
     * The instance under test.
     */
//     private ChainedModelFilter filter;

    /**
     * A mock {@link Model} used for the {@link #decide(Model)} verification.
     */
    @Mock
//     private Model mockModel;

//     class SpecificDummyModel implements Model {
    }

//     class SpecificDummyModel implements Model {
    }

    /**
     * Simple {@link Model} implementation used in a few tests.
     */
//     class DummyModel implements Model {
    }

//     class SpecificDummyModel implements Model {
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh filter for each test
//         filter = new ChainedModelFilter();
    }

    /**
     * Verifies that {@code allowAll()} adds an {@code AllowAllModelFilter} to the
     * internal chain, returns the same {@link ChainedModelFilter} instance (fluent API),
     * and that the resulting {@code decide(...)} call yields {@link FilterReply#NEUTRAL},
     * which is the expected behaviour of an “allow‑all” filter.
     */
//     @Test
//     void allowAllAddsAllowAllFilterAndReturnsSelf() {
//         // when
//         ChainedModelFilter returned = filter.allowAll();
//         // then – fluent API contract
//         assertSame(filter, returned, "allowAll() should return the same instance for chaining");
//         // and – internal state
//         List<ModelFilter> chain = filter.modelFilters;
//         assertEquals(1, chain.size(), "After one allowAll() call the chain should contain exactly one filter");
//         assertTrue(chain.get(0) instanceof AllowAllModelFilter, "The sole filter must be an instance of AllowAllModelFilter");
//         // and – functional contract
//         FilterReply reply = filter.decide(mockModel);
//         assertEquals(FilterReply.NEUTRAL, reply, "AllowAllModelFilter should result in NEUTRAL for any model");
//     }

    /**
     * Calls {@code allowAll()} twice and checks that both calls append a new
     * {@link AllowAllModelFilter} (i.e. the chain size becomes 2) while still
     * returning the original {@link ChainedModelFilter} instance.
     */
//     @Test
//     void allowAllMultipleCallsAppendFilters() {
//         // first call
//         ChainedModelFilter firstReturned = filter.allowAll();
//         // second call
//         ChainedModelFilter secondReturned = filter.allowAll();
//         // fluent API – both calls must return the original instance
//         assertSame(filter, firstReturned, "First allowAll() should return the original instance");
//         assertSame(filter, secondReturned, "Second allowAll() should also return the original instance");
//         // internal chain validation
//         List<ModelFilter> chain = filter.modelFilters;
//         assertEquals(2, chain.size(), "Two consecutive allowAll() calls should result in two filters");
//         assertTrue(chain.get(0) instanceof AllowAllModelFilter, "First filter must be an AllowAllModelFilter");
//         assertTrue(chain.get(1) instanceof AllowAllModelFilter, "Second filter must also be an AllowAllModelFilter");
//         // functional contract – decision must stay NEUTRAL
//         assertEquals(FilterReply.NEUTRAL, filter.decide(mockModel), "After multiple allowAll() calls the decision must remain NEUTRAL");
//     }

    /**
     * Ensures that {@code allowAll()} does **not** replace existing filters.
     * A prior call to {@code denyAll()} populates the chain; after invoking
     * {@code allowAll()} the new filter should be appended at the end.
     */
//     @Test
//     void allowAllAfterDenyAllAppendsAtEnd() {
//         // populate the chain with a deny‑all filter first
//         filter.denyAll();
//         // now add the allow‑all filter
//         filter.allowAll();
//         List<ModelFilter> chain = filter.modelFilters;
//         assertEquals(2, chain.size(), "Chain should contain two filters after denyAll() + allowAll()");
//         assertTrue(chain.get(0) instanceof DenyAllModelFilter, "First filter must be a DenyAllModelFilter");
//         assertTrue(chain.get(1) instanceof AllowAllModelFilter, "Second filter must be an AllowAllModelFilter");
//         // decision must be NEUTRAL because the AllowAllModelFilter is evaluated
//         assertEquals(FilterReply.NEUTRAL, filter.decide(mockModel), "Decision after denyAll() followed by allowAll() should be NEUTRAL");
//     }

    /**
     * Verifies that a type‑specific {@code allow(Class)} call followed by {@code allowAll()}
     * results in both filters being present, with {@code allowAll()} appended at the end.
     */
//     @Test
//     void allowAllAfterSpecificAllowAppendsAtEnd() {
//         // a dummy concrete Model class for the type‑specific allow filter
//         class SpecificDummyModel implements Model {
//         }
//         filter.allow(SpecificDummyModel.class);
//         filter.allowAll();
//         List<ModelFilter> chain = filter.modelFilters;
//         assertEquals(2, chain.size(), "Chain should contain two filters after allow(Class) + allowAll()");
//         assertTrue(chain.get(0) instanceof AllowModelFilter, "First filter must be an AllowModelFilter (type‑specific allow)");
//         assertTrue(chain.get(1) instanceof AllowAllModelFilter, "Second filter must be an AllowAllModelFilter");
//         // functional check – still NEUTRAL because the allow‑all filter permits everything
//         assertEquals(FilterReply.NEUTRAL, filter.decide(mockModel), "Decision after allow(Class) followed by allowAll() should be NEUTRAL");
//     }
}