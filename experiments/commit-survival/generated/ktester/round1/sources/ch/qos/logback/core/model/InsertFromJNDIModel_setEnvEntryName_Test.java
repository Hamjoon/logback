package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_setEnvEntryName_Test {

    /**
     * Instance under test – created fresh before each test method.
     */
    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new model for every test to guarantee isolation.
        model = new InsertFromJNDIModel();
    }

    /**
     * Supplies the various inputs required by {@link #setEnvEntryName_storesProvidedValue(String)}.
     */
    private static Stream<Arguments> provideEnvEntryNames() {
        return Stream.of(// typical non‑null value
        Arguments.of("java:comp/env/jdbc/MyDataSource"), // empty string
        Arguments.of(""), // explicit null
        Arguments.of((String) null));
    }

    @Test
    @DisplayName("setEnvEntryName stores the provided non‑null value")
    void setEnvEntryName_storesNonNullValue() {
        // GIVEN
        String expected = "java:comp/env/jdbc/MyDS";
        // WHEN
        model.setEnvEntryName(expected);
        // THEN
        assertEquals(expected, model.getEnvEntryName(), "The envEntryName getter should return the value set via setEnvEntryName");
    }

    @Test
    @DisplayName("setEnvEntryName accepts null without throwing")
    void setEnvEntryName_acceptsNull() {
        // GIVEN
        String expected = null;
        // WHEN
        model.setEnvEntryName(expected);
        // THEN
        assertNull(model.getEnvEntryName(), "The envEntryName getter should return null when setEnvEntryName is called with null");
    }

    /**
     * Parameterised test that verifies the setter stores the value
     * that is passed to it. The test covers a typical JNDI name,
     * an empty string and {@code null}.
     */
    @ParameterizedTest(name = "[{index}] envEntryName=''{0}''")
    @MethodSource("provideEnvEntryNames")
    @DisplayName("setEnvEntryName stores the supplied value (including null/empty)")
    void setEnvEntryName_storesProvidedValue(String input) {
        // WHEN
        model.setEnvEntryName(input);
        // THEN
        assertEquals(input, model.getEnvEntryName(), "Getter should return exactly the value supplied to the setter");
    }

    /**
     * Verifies that setting {@code envEntryName} does not modify the
     * previously set {@code as} and {@code scopeStr} fields.
     */
    @Test
    @DisplayName("setEnvEntryName does not alter existing 'as' and 'scopeStr'")
    void setEnvEntryName_doesNotAffectOtherFields() {
        // GIVEN – initialise other fields first
        model.setAs("DataSource");
        model.setScopeStr("global");
        // WHEN – set envEntryName
        model.setEnvEntryName("java:comp/env/jdbc/PrimaryDS");
        // THEN – only envEntryName should have changed
        assertEquals("java:comp/env/jdbc/PrimaryDS", model.getEnvEntryName(), "envEntryName should be set to the supplied value");
        assertEquals("DataSource", model.getAs(), "'as' field must remain unchanged");
        assertEquals("global", model.getScopeStr(), "'scopeStr' field must remain unchanged");
    }

    /**
     * Calls {@code setEnvEntryName} twice with different values and
     * checks that the last call wins while other fields stay intact.
     */
    @Test
    @DisplayName("setEnvEntryName overwrites previous value without affecting other fields")
    void setEnvEntryName_multipleCallsOverwrite() {
        // GIVEN – set other fields and an initial envEntryName
        model.setAs("DataSource");
        model.setScopeStr("local");
        model.setEnvEntryName("firstName");
        // WHEN – call the setter a second time
        model.setEnvEntryName("secondName");
        // THEN – envEntryName reflects the last call, others unchanged
        assertEquals("secondName", model.getEnvEntryName(), "The most recent envEntryName should be returned");
        assertEquals("DataSource", model.getAs(), "'as' field must remain unchanged after multiple envEntryName calls");
        assertEquals("local", model.getScopeStr(), "'scopeStr' field must remain unchanged after multiple envEntryName calls");
    }

    /**
     * Ensures that whitespace‑only strings are stored verbatim (no trimming).
     */
    @Test
    @DisplayName("setEnvEntryName stores whitespace‑only strings unchanged")
    void setEnvEntryName_preservesWhitespaceOnlyString() {
        // GIVEN
        String whitespace = "   ";
        // WHEN
        model.setEnvEntryName(whitespace);
        // THEN
        assertEquals(whitespace, model.getEnvEntryName(), "Whitespace‑only strings must be stored exactly as provided");
    }
}