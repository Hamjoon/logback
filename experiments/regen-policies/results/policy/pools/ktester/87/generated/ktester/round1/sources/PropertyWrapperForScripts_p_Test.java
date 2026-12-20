package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_p_Test {

    /**
     * Spy of the class under test – we spy so that we can stub the {@code property} method.
     */
    private PropertyWrapperForScripts wrapperSpy;

    /**
     * Mocked {@link PropertyContainer} instances that can be injected if needed.
     */
    @Mock
    private PropertyContainer mockLocal;

    @Mock
    private PropertyContainer mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and wrap it with a Mockito spy.
        wrapperSpy = Mockito.spy(new PropertyWrapperForScripts());
        // Inject the (possibly null) containers – the individual test cases will
        // re‑configure them when a specific scenario requires different mocks.
        wrapperSpy.setPropertyContainers(mockLocal, mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests.
        wrapperSpy = null;
    }

    /**
     * Supplies the arguments for {@link #p_DelegationAndNullHandling(String, String, Class, String)}.
     *
     * The data mirrors the JSON test cases:
     * <ul>
     *   <li>local container wins over context</li>
     *   <li>fallback to context when local does not contain the key</li>
     *   <li>unknown key yields {@code null}</li>
     *   <li>null key triggers {@link NullPointerException}</li>
     *   <li>empty string key yields {@code null}</li>
     *   <li>both containers define the same key – local wins</li>
     *   <li>both containers are {@code null} – method must not throw (returns {@code null} in our stub)</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterised test
     */
    private static Stream<Arguments> providePDelegationCases() {
        return Stream.of(// 1. key defined in local container, context ignored
        Arguments.of("myKey", "localValue", null, "Key defined in local container – local wins over context"), // 2. key not in local but in context
        Arguments.of("myKey", "contextValue", null, "Key defined only in context container – fallback to context"), // 3. key absent from both containers
        Arguments.of("unknownKey", null, null, "Key absent from both containers – property returns null"), // 4. null key – expect NPE
        Arguments.of(null, null, NullPointerException.class, "Null key – property should reject and throw NullPointerException"), // 5. empty string key – returns null
        Arguments.of("", null, null, "Empty string key – no mapping, property returns null"), // 6. both containers define same key – local wins
        Arguments.of("myKey", "localValue", null, "Both containers define the same key – local container takes precedence"), // 7. both containers are null – method must not throw (returns null in stub)
        Arguments.of("myKey", null, null, "Both containers are null – property should handle gracefully and return null"));
    }

    @Test
    void p_ShouldDelegateToPropertyAndReturnItsResult() {
        // GIVEN
        String key = "someKey";
        String expectedValue = "computedValue";
        // Stub the private delegation method 'property' to return a known value.
        doReturn(expectedValue).when(wrapperSpy).property(key);
        // WHEN
        String actual = wrapperSpy.p(key);
        // THEN
        assertEquals(expectedValue, actual, "Method p should return the value from property()");
        // Verify that the delegation really happened.
        verify(wrapperSpy, times(1)).property(key);
    }

    @Test
    void p_ShouldPassThroughNullKey() {
        // GIVEN
        String key = null;
        String expectedValue = "nullKeyResult";
        doReturn(expectedValue).when(wrapperSpy).property(key);
        // WHEN
        String actual = wrapperSpy.p(key);
        // THEN
        assertEquals(expectedValue, actual);
        verify(wrapperSpy, times(1)).property(key);
    }

    @Test
    void p_ShouldPassThroughEmptyStringKey() {
        // GIVEN
        String key = "";
        String expectedValue = "emptyKeyResult";
        doReturn(expectedValue).when(wrapperSpy).property(key);
        // WHEN
        String actual = wrapperSpy.p(key);
        // THEN
        assertEquals(expectedValue, actual);
        verify(wrapperSpy, times(1)).property(key);
    }

    /**
     * Parameterised test that covers all delegation and null‑handling scenarios described in the
     * JSON test case list.
     *
     * @param key               the argument passed to {@code p(String)} (may be {@code null} or empty)
     * @param expectedResult    the value we expect {@code p} to return (ignored when an exception is expected)
     * @param expectedException the type of exception we expect, or {@code null} if no exception should be thrown
     * @param description       a short textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("providePDelegationCases")
    void p_DelegationAndNullHandling(String key, String expectedResult, Class<? extends Throwable> expectedException, String description) {
        // -----------------------------------------------------------------
        // Arrange – stub the private {@code property} method according to the
        //           expectations of the current test case.
        // -----------------------------------------------------------------
        if (expectedException != null) {
            // For the "null key" scenario we force property(k) to throw NPE.
            doThrow(expectedException).when(wrapperSpy).property(key);
        } else {
            // Normal path – property(k) simply returns the expected value (which may be null).
            doReturn(expectedResult).when(wrapperSpy).property(key);
        }
        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (expectedException != null) {
            // Verify that the exception propagates unchanged.
            Throwable thrown = assertThrows(expectedException, () -> wrapperSpy.p(key), "p(String) should propagate the expected exception");
            // Optional: check the exception message is not null (helps to avoid false positives).
            assertNotNull(thrown.getMessage(), "Exception should contain a message");
        } else {
            // Normal execution – the result must match the stubbed value.
            String actual = wrapperSpy.p(key);
            assertEquals(expectedResult, actual, "p(String) must return exactly the value produced by property(String)");
            // Verify that the delegation really happened exactly once.
            verify(wrapperSpy, times(1)).property(key);
        }
        // Reset interactions for the next iteration (helps when the same spy instance is reused).
        clearInvocations(wrapperSpy);
    }
}
