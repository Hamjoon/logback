package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_getAs_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        model = null;
    }

    /**
     * Provides the expected default value(s) for {@link #testGetAsDefault(String)}.
     */
    private static Stream<String> defaultAsProvider() {
        // The JSON case expects null; we return a single null element.
        return Stream.of((String) null);
    }

    @Test
    @DisplayName("getAs() should return the value set via setAs(String)")
    void testGetAsReturnsSetValue() {
        // given
        String expected = "myJndiKey";
        model.setAs(expected);
        // when
        String actual = model.getAs();
        // then
        assertEquals(expected, actual, "getAs() should return the value that was set");
    }

    @Test
    @DisplayName("getAs() should return null when no value has been set")
    void testGetAsReturnsNullWhenUnset() {
        // given – a freshly created model with no 'as' value set
        // when
        String actual = model.getAs();
        // then
        assertNull(actual, "getAs() should return null if the 'as' attribute has not been set");
    }

    @Test
    @DisplayName("setAs(null) followed by getAs() should return null")
    void testSetAsNullThenGetAs() {
        // given
        model.setAs(null);
        // when
        String actual = model.getAs();
        // then
        assertNull(actual, "getAs() should return null after setAs(null)");
    }

    /**
     * Parameterized test for the default‑value group defined in the JSON test case.
     * The only case expects {@code null} when the model is newly created.
     */
    @ParameterizedTest(name = "[{index}] default getAs() should return {0}")
    @MethodSource("defaultAsProvider")
    @DisplayName("Default behaviour of getAs()")
    void testGetAsDefault(String expected) {
        // given – a freshly created model (handled by @BeforeEach)
        // when
        String actual = model.getAs();
        // then
        assertEquals(expected, actual, "getAs() should return null when 'as' has not been set");
    }
}