package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_getOrigin_Test {

    @Mock
    Object // a mock object used as the origin in tests
    mockOrigin;

    /**
     * Simple user‑defined class to verify that arbitrary objects are returned unchanged.
     */
    static final class CustomOrigin {

        private final String id;

        CustomOrigin(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "CustomOrigin{id='" + id + "'}";
        }
    }

    /**
     * Subclass of {@link InfoStatus} that passes {@code this} as the origin to the super‑constructor.
     * This enables testing the “self‑reference” scenario where a status’s origin is the status itself.
     */
    static final class SelfInfoStatus extends InfoStatus {

        SelfInfoStatus(String message) {
            // temporary null; will be overwritten via reflection
            super(message, null);
            // Replace the final 'origin' field with a self‑reference using reflection.
            try {
                java.lang.reflect.Field originField = StatusBase.class.getDeclaredField("origin");
                originField.setAccessible(true);
                originField.set(this, this);
            } catch (Exception e) {
                throw new RuntimeException("Failed to set self‑reference origin via reflection", e);
            }
        }
    }

    /**
     * Supplies a stream of arguments for {@link #getOrigin_returnsSuppliedOrigin(Object, String)}.
     * Each argument consists of an origin object and a short textual description.
     */
    static Stream<Arguments> originProvider() {
        // Primitive / immutable objects
        String stringOrigin = "Simple string origin";
        Integer integerOrigin = Integer.valueOf(42);
        // Mutable objects
        Date dateOrigin = new Date(0L);
        List<Integer> listOrigin = new ArrayList<>(Arrays.asList(1, 2, 3));
        StringBuilder sbOrigin = new StringBuilder("builder");
        // Array and map
        int[] arrayOrigin = new int[] { 1, 2, 3 };
        Map<String, String> mapOrigin = new HashMap<>(Collections.singletonMap("key", "value"));
        // User‑defined object
        CustomOrigin customOrigin = new CustomOrigin("id-123");
        // Plain Object instance
        Object plainObject = new Object();
        return Stream.of(Arguments.of(null, "null origin"), Arguments.of(stringOrigin, "plain String origin"), Arguments.of(dateOrigin, "java.util.Date origin"), Arguments.of(listOrigin, "ArrayList<Integer> origin"), Arguments.of(integerOrigin, "Integer wrapper origin"), Arguments.of(sbOrigin, "StringBuilder (mutable) origin"), Arguments.of(arrayOrigin, "int[] array origin"), Arguments.of(mapOrigin, "HashMap<String,String> origin"), Arguments.of(customOrigin, "user‑defined CustomOrigin instance"), Arguments.of(plainObject, "plain java.lang.Object instance"));
    }

    @Test
    void getOrigin_returnsSuppliedNonNullOrigin() {
        // GIVEN a concrete StatusBase instance with a non‑null origin
        InfoStatus status = new InfoStatus("test message", mockOrigin);
        // WHEN getOrigin() is called
        Object returnedOrigin = status.getOrigin();
        // THEN the returned object must be the same instance supplied at construction
        assertSame(mockOrigin, returnedOrigin, "getOrigin() should return the exact origin object supplied to the constructor");
    }

    @Test
    void getOrigin_returnsNullWhenOriginIsNull() {
        // GIVEN a concrete StatusBase instance with a null origin
        InfoStatus status = new InfoStatus("test message", null);
        // WHEN getOrigin() is called
        Object returnedOrigin = status.getOrigin();
        // THEN the result must be null
        assertNull(returnedOrigin, "getOrigin() should return null when the origin supplied to the constructor is null");
    }

    @Test
    void getOrigin_isUnaffectedByChildrenOperations() {
        // GIVEN a status with a known origin and a child added
        InfoStatus parent = new InfoStatus("parent", mockOrigin);
        InfoStatus child = new InfoStatus("child", this);
        parent.add(child);
        // WHEN getOrigin() is invoked after mutating the children list
        Object originAfterAdd = parent.getOrigin();
        // THEN the origin must remain unchanged
        assertSame(mockOrigin, originAfterAdd, "getOrigin() must remain consistent even after adding children");
    }

    /* -------------------------------------------------------------
     *  Parameterized test covering the majority of origin variations.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("originProvider")
    void getOrigin_returnsSuppliedOrigin(Object origin, String description) {
        // GIVEN a concrete StatusBase instance with the supplied origin
        InfoStatus status = new InfoStatus("test message", origin);
        // WHEN getOrigin() is invoked
        Object returnedOrigin = status.getOrigin();
        // THEN the returned reference must be exactly the same as the one supplied
        assertSame(origin, returnedOrigin, () -> "getOrigin() should return the exact origin object supplied to the constructor – " + description);
    }

    @Test
    void getOrigin_returnsSelfReferenceWhenOriginIsThisInstance() {
        // GIVEN a StatusBase instance that uses itself as the origin
        SelfInfoStatus status = new SelfInfoStatus("self‑origin");
        // WHEN getOrigin() is called
        Object returnedOrigin = status.getOrigin();
        // THEN the returned reference must be the same instance (self‑reference)
        assertSame(status, returnedOrigin, "When the origin is the StatusBase instance itself, getOrigin() must return that same instance");
    }
}
