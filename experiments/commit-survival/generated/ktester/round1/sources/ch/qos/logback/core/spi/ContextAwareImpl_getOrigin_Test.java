package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_getOrigin_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context // mock of the Context dependency
    mockContext;

    // instance under test
    private ContextAwareImpl contextAware;

    // a simple, unique origin object
    private final Object origin = new Object();

    // a simple, unique origin object
    private final Object defaultOrigin = new Object();

    /**
     * Simple POJO used to verify that custom objects are returned unchanged.
     */
    private static final class CustomOrigin {

        final int id;

        final String name;

        CustomOrigin(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /**
     * Subclass used to ensure inheritance does not affect getOrigin() behaviour.
     */
    private static class SubOrigin {

        final int value;

        SubOrigin(int value) {
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ContextAwareImpl for each test using a non‑null default origin.
        contextAware = new ContextAwareImpl(mockContext, defaultOrigin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        contextAware = null;
    }

    private static Stream<Arguments> originProvider() {
        // null origin
        Arguments nullOrigin = Arguments.of(null, "When the ContextAwareImpl instance is created with a null origin, getOrigin() should return null.");
        // non‑null String origin
        String stringOrigin = "SampleOrigin";
        Arguments stringArg = Arguments.of(stringOrigin, "When the ContextAwareImpl instance is created with a non‑null origin (a String \"SampleOrigin\"), getOrigin() should return the same String instance.");
        // custom object origin
        CustomOrigin custom = new CustomOrigin(42, "test");
        Arguments customArg = Arguments.of(custom, "When the ContextAwareImpl instance is created with a custom object as origin, getOrigin() should return that exact object (identity equality).");
        return Stream.of(nullOrigin, stringArg, customArg);
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_returnsOriginProvidedInConstructor() {
        // Given: the ContextAwareImpl was constructed with 'defaultOrigin' (setup in @BeforeEach)
        // When: we invoke the protected getOrigin() method (accessible because the test
        // class is in the same package)
        Object returnedOrigin = contextAware.getOrigin();
        // Then: the returned value must be the exact same instance that was passed to the
        // constructor.
        assertSame(defaultOrigin, returnedOrigin, "getOrigin() should return the exact object supplied to the constructor");
    }

    @Test
    void getOrigin_isNeverNullWhenConstructorArgumentIsNonNull() {
        // Given: a non‑null origin (already set up)
        // When:
        Object result = contextAware.getOrigin();
        // Then:
        assertNotNull(result, "The origin should never be null when a non‑null value is supplied");
    }

    @Test
    void getOrigin_returnsNullWhenConstructorArgumentIsNull() {
        // Given: a ContextAwareImpl created with a null origin
        ContextAwareImpl implWithNullOrigin = new ContextAwareImpl(mockContext, null);
        // When:
        Object result = implWithNullOrigin.getOrigin();
        // Then:
        assertNull(result, "When the constructor receives a null origin, getOrigin() must return null");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: origin={0}")
    @MethodSource("originProvider")
    void getOrigin_returnsProvidedOrigin(Object origin, String description) {
        // Given: a ContextAwareImpl constructed with the supplied origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
        // When: getOrigin() is invoked
        Object result = impl.getOrigin();
        // Then: the returned reference must be exactly the one supplied (identity equality)
        assertSame(origin, result, description);
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_returnsMutableCollectionReferenceAndReflectsMutations() {
        // Given: an ArrayList with a single element as origin
        List<String> mutableList = new ArrayList<>(Collections.singletonList("initial"));
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, mutableList);
        // When: we retrieve the origin and mutate the list
        @SuppressWarnings("unchecked")
        List<String> returned = (List<String>) impl.getOrigin();
        returned.add("added");
        // Then: the returned reference is the same instance and reflects the mutation
        assertSame(mutableList, returned, "The origin reference must be the original mutable list.");
        assertEquals(Arrays.asList("initial", "added"), returned, "Mutations on the returned list must be visible on the original list.");
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_returnsImmutableCollectionReference() {
        // Given: an immutable singleton list as origin
        List<String> immutable = Collections.singletonList("one");
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, immutable);
        // When: we retrieve the origin
        @SuppressWarnings("unchecked")
        List<String> returned = (List<String>) impl.getOrigin();
        // Then: identity equality and content verification
        assertSame(immutable, returned, "The origin reference must be the original immutable collection.");
        assertEquals(Collections.singletonList("one"), returned, "Content of the returned immutable collection must match the original.");
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_returnsRunnableLambdaInstance() {
        // Given: a Runnable that flips a flag
        AtomicBoolean flag = new AtomicBoolean(false);
        Runnable runnable = () -> flag.set(true);
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, runnable);
        // When: we retrieve the origin and execute it
        Runnable returned = (Runnable) impl.getOrigin();
        assertSame(runnable, returned, "The returned Runnable must be the same instance supplied to the constructor.");
        returned.run();
        // Then: the side‑effect must have occurred
        assertTrue(flag.get(), "Executing the returned Runnable should set the flag to true.");
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_multipleInvocationsReturnIdenticalReference() {
        // Given: a distinct object as origin
        Object distinct = new Object();
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, distinct);
        // When: getOrigin() is called repeatedly
        Object first = impl.getOrigin();
        Object second = impl.getOrigin();
        // Then: both calls return the exact same reference
        assertSame(first, second, "Multiple invocations of getOrigin() must return the identical reference.");
    }

    // -----------------------------------------------------------------------
    @Test
    void getOrigin_returnsSubclassInstance() {
        // Given: an instance of a subclass used as origin
        SubOrigin sub = new SubOrigin(123);
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, sub);
        // When: we retrieve the origin
        Object returned = impl.getOrigin();
        // Then: the returned object must be the same subclass instance
        assertSame(sub, returned, "The origin should be the exact subclass instance supplied.");
        assertTrue(returned instanceof SubOrigin, "Returned object must be an instance of SubOrigin.");
        assertEquals(123, ((SubOrigin) returned).value, "Field value of the subclass must be preserved.");
    }
}
