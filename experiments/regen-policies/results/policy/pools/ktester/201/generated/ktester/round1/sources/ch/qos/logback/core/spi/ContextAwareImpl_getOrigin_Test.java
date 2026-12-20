package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_getOrigin_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context // mocked Context – no real behaviour required
    mockContext;

    // the object we pass to the constructor
    private Object expectedOrigin;

    // instance under test
    private ContextAwareImpl contextAware;

    /**
     * Simple stand‑in for a user‑defined domain object used in the test data.
     * It only stores an identifier and provides {@code equals}/{@code hashCode}
     * for completeness, though the tests rely on object identity.
     */
    private static class CustomOrigin {

        private final String id;

        CustomOrigin(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomOrigin))
                return false;
            CustomOrigin that = (CustomOrigin) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return "CustomOrigin{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default arrangement – a distinct origin object for each test execution.
        // Individual test methods will overwrite {@code expectedOrigin} and
        // {@code contextAware} when they need a different value.
        expectedOrigin = new StringBuilder("origin-" + System.nanoTime());
        contextAware = new ContextAwareImpl(mockContext, expectedOrigin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the fields to help the garbage collector and avoid accidental reuse.
        expectedOrigin = null;
        contextAware = null;
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_returnsOriginProvidedInConstructor() {
        // given – already arranged in @BeforeEach
        // when
        Object actualOrigin = contextAware.getOrigin();
        // then
        assertSame(expectedOrigin, actualOrigin, "getOrigin() should return the exact object supplied to the constructor");
    }

    /**
     * Verify that a non‑null {@link String} supplied to the constructor is returned
     * unchanged by {@code getOrigin()} (object identity must be preserved).
     */
    @Test
    void getOrigin_returnsExactStringInstance() {
        // given
        expectedOrigin = "SimpleString";
        contextAware = new ContextAwareImpl(mockContext, expectedOrigin);
        // when
        Object actualOrigin = contextAware.getOrigin();
        // then
        assertSame(expectedOrigin, actualOrigin, "getOrigin() should return the exact String instance supplied to the constructor");
    }

    /**
     * Verify that when the constructor receives {@code null}, {@code getOrigin()}
     * also returns {@code null}.
     */
    @Test
    void getOrigin_returnsNullWhenConstructedWithNull() {
        // given
        expectedOrigin = null;
        contextAware = new ContextAwareImpl(mockContext, null);
        // when
        Object actualOrigin = contextAware.getOrigin();
        // then
        assertNull(actualOrigin, "getOrigin() must return null when the origin supplied to the constructor is null");
    }

    /**
     * Verify that a mutable {@link List} supplied as the origin is returned by
     * {@code getOrigin()} on successive calls, preserving object identity.
     */
    @Test
    void getOrigin_returnsSameListInstanceOnMultipleCalls() {
        // given
        List<String> mutableList = new ArrayList<>();
        mutableList.add("elem");
        expectedOrigin = mutableList;
        contextAware = new ContextAwareImpl(mockContext, mutableList);
        // when
        Object firstCall = contextAware.getOrigin();
        Object secondCall = contextAware.getOrigin();
        // then
        assertSame(mutableList, firstCall, "First call to getOrigin() should return the exact List instance supplied");
        assertSame(firstCall, secondCall, "Subsequent calls to getOrigin() must return the same List reference (object identity)");
    }

    /**
     * Verify that a custom domain object is returned unchanged.
     */
    @Test
    void getOrigin_returnsExactCustomOriginInstance() {
        // given
        CustomOrigin custom = new CustomOrigin("id-123");
        expectedOrigin = custom;
        contextAware = new ContextAwareImpl(mockContext, custom);
        // when
        Object actualOrigin = contextAware.getOrigin();
        // then
        assertSame(custom, actualOrigin, "getOrigin() should return the exact CustomOrigin instance supplied to the constructor");
    }
}
