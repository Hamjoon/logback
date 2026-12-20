package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_getOrigin_Test {

    // A mock object used as the origin for the status instances.
    @Mock
    private Object mockOrigin;

    // A concrete subclass of {@link StatusBase} used for testing.
    private InfoStatus statusWithOrigin;

    private InfoStatus statusWithNullOrigin;

    @BeforeEach
    void setupBeforeEach() {
        // Create a status with a non‑null origin (the mock object).
        statusWithOrigin = new InfoStatus("test message", mockOrigin);
        // Create a status with a null origin to verify the method handles null correctly.
        statusWithNullOrigin = new InfoStatus("test message", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid test interference.
        statusWithOrigin = null;
        statusWithNullOrigin = null;
    }

    /**
     * Supplies a stream of arguments for {@link #getOrigin_returnsExactOriginInstance(Object, String)}.
     *
     * <p>Three distinct origins are covered:
     * <ul>
     *   <li>a {@link String} (immutable, simple value);
     *   <li>a {@link Date} (mutable, complex object);
     *   <li>the Mockito mock {@code mockOrigin} (generic {@code Object} case).
     * </ul>
     *
     * @return stream of arguments
     */
    private static Stream<Arguments> provideNonNullOrigins() {
        // The mock will be injected by Mockito at runtime; we cannot create it here.
        // Instead, we let the test method use the field directly via the test instance.
        // For the static provider we return a placeholder that will be replaced in the test.
        return Stream.of(Arguments.of("SimpleMessage", "origin is a String"), Arguments.of(new Date(1_640_995_200_000L), "origin is a java.util.Date instance"));
    }

    @Test
    void getOrigin_returnsProvidedNonNullOrigin() {
        // When
        Object origin = statusWithOrigin.getOrigin();
        // Then
        assertNotNull(origin, "Origin should not be null when a non‑null origin is supplied");
        assertSame(mockOrigin, origin, "getOrigin() should return the exact object supplied to the constructor");
    }

    @Test
    void getOrigin_returnsNullWhenOriginIsNull() {
        // When
        Object origin = statusWithNullOrigin.getOrigin();
        // Then
        assertNull(origin, "Origin should be null when the constructor is given a null origin");
    }

    /**
     * Parameterized test that checks {@link StatusBase#getOrigin()} returns the exact
     * instance supplied to the constructor for various non‑null origin types.
     *
     * @param origin          the object passed to the {@link InfoStatus} constructor
     * @param description     a short description of the test case (used for readability)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideNonNullOrigins")
    void getOrigin_returnsExactOriginInstance(Object origin, String description) {
        // Arrange: create a fresh status instance with the supplied origin
        InfoStatus status = new InfoStatus("param test", origin);
        // Act
        Object returnedOrigin = status.getOrigin();
        // Assert
        assertNotNull(returnedOrigin, "Returned origin must not be null for case: " + description);
        assertSame(origin, returnedOrigin, "getOrigin() should return the exact same instance for case: " + description);
        assertEquals(origin.getClass(), returnedOrigin.getClass(), "Returned object type must be unchanged for case: " + description);
    }

    /**
     * Separate test for the Mockito mock origin to avoid static provider limitations.
     */
    @Test
    void getOrigin_returnsMockOriginInstance() {
        // Arrange: statusWithOrigin is already constructed with {@code mockOrigin} in @BeforeEach
        // Act
        Object returnedOrigin = statusWithOrigin.getOrigin();
        // Assert
        assertSame(mockOrigin, returnedOrigin, "getOrigin() should return the exact mock object supplied to the constructor");
    }
}
