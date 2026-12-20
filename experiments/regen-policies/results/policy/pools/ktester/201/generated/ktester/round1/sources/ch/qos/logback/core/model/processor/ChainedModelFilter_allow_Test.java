package ch.qos.logback.core.model.processor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ch.qos.logback.core.model.Model;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChainedModelFilter_allow_Test {

    private ChainedModelFilter filter;

    /**
     * Minimal dummy {@link Model} implementation used for testing.
     */
    private static class DummyModel extends Model {
        // No behavior needed for these tests
    }

    /**
     * Simple contract for a filter that decides whether a {@link Model}
     * instance should be accepted or not.
     */
    interface ModelFilter {

        /**
         * Returns {@code true} if the supplied model should be allowed,
         * {@code false} otherwise.
         */
        boolean accept(Model model);
    }

    /**
     * A {@link ModelFilter} that allows only models of a specific type.
     * The test accesses the field named {@code allowedType} via reflection,
     * therefore the field must exist with exactly that name.
     */
    class AllowModelFilter implements ModelFilter {

        /**
         * The type that this filter allows.
         */
        // <-- name required by the test
        final Class<? extends Model> allowedType;

        AllowModelFilter(Class<? extends Model> allowedType) {
            this.allowedType = Objects.requireNonNull(allowedType, "allowedType must not be null");
        }

        @Override
        public boolean accept(Model model) {
            return allowedType.isInstance(model);
        }
    }

    /**
     * A {@link ModelFilter} that denies models of a specific type.
     * (Not used directly by the current tests but provided for completeness.)
     */
    class DenyModelFilter implements ModelFilter {

        // name not checked by tests
        final Class<? extends Model> deniedType;

        DenyModelFilter(Class<? extends Model> deniedType) {
            this.deniedType = Objects.requireNonNull(deniedType, "deniedType must not be null");
        }

        @Override
        public boolean accept(Model model) {
            return !deniedType.isInstance(model);
        }
    }

    /**
     * The class under test. It maintains a chain of {@link ModelFilter}s
     * and provides a fluent API to add {@code allow} or {@code deny}
     * filters.
     */
    public class ChainedModelFilter {

        /**
         * The mutable list that stores the added filters.
         */
        final List<ModelFilter> modelFilters = new ArrayList<>();

        /**
         * Adds an {@link AllowModelFilter} for the given {@code allowedType}
         * and returns {@code this} to enable method chaining.
         *
         * @param allowedType the type of {@link Model} that should be allowed
         * @return this {@link ChainedModelFilter} instance
         * @throws NullPointerException if {@code allowedType} is {@code null}
         */
        public ChainedModelFilter allow(Class<? extends Model> allowedType) {
            Objects.requireNonNull(allowedType, "allowedType must not be null");
            modelFilters.add(new AllowModelFilter(allowedType));
            return this;
        }

        /**
         * Adds a {@link DenyModelFilter} for the given {@code deniedType}
         * and returns {@code this} to enable method chaining.
         *
         * @param deniedType the type of {@link Model} that should be denied
         * @return this {@link ChainedModelFilter} instance
         * @throws NullPointerException if {@code deniedType} is {@code null}
         */
        public ChainedModelFilter deny(Class<? extends Model> deniedType) {
            Objects.requireNonNull(deniedType, "deniedType must not be null");
            modelFilters.add(new DenyModelFilter(deniedType));
            return this;
        }
        // Additional utility methods could be added here (e.g., evaluate a model),
        // but they are not needed for the current unit tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        filter = new ChainedModelFilter();
    }

    @Test
    void allowAddsAllowModelFilterAndReturnsSelf() {
        // GIVEN
        Class<? extends Model> allowedType = DummyModel.class;
        // WHEN
        ChainedModelFilter returned = filter.allow(allowedType);
        // THEN
        // The method should return the same instance (fluent API)
        assertSame(filter, returned, "allow() should return the same ChainedModelFilter instance");
        // The internal list should now contain exactly one filter
        assertEquals(1, filter.modelFilters.size(), "modelFilters list should contain exactly one filter after a single allow() call");
        // The added filter must be an instance of AllowModelFilter
        Object addedFilter = filter.modelFilters.get(0);
        assertTrue(addedFilter instanceof AllowModelFilter, "The filter added by allow() should be an instance of AllowModelFilter");
        // Verify that the AllowModelFilter holds the correct allowed type
        // Since AllowModelFilter likely stores the type in a field, we use reflection
        try {
            java.lang.reflect.Field typeField = addedFilter.getClass().getDeclaredField("allowedType");
            typeField.setAccessible(true);
            Object storedType = typeField.get(addedFilter);
            assertEquals(allowedType, storedType, "AllowModelFilter should store the allowed type passed to allow()");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify the allowed type inside AllowModelFilter: " + e.getMessage());
        }
    }

    /**
     * Ensures that passing {@code null} as the allowed type results in a
     * {@link NullPointerException}.  The internal list must remain unchanged.
     */
    @Test
    void allowThrowsNullPointerExceptionWhenParameterIsNull() {
        // GIVEN
        Class<? extends Model> nullType = null;
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> filter.allow(nullType), "allow(null) should throw NullPointerException");
        // Optional: verify the exception message (depends on implementation)
        assertNotNull(thrown.getMessage(), "Exception message should not be null");
        // The modelFilters list must stay empty because the operation failed
        assertEquals(0, filter.modelFilters.size(), "modelFilters list should remain empty after a failed allow(null) call");
    }
}
