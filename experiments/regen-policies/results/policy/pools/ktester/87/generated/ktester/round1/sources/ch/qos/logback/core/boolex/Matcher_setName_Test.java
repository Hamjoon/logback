package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Matcher_setName_Test {

    private Matcher matcher;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher and Context before each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references
        matcher = null;
        context = null;
    }

    @Test
    @DisplayName("setName should store the provided name and be retrievable via getName")
    void testSetNameStoresValue() {
        // given
        String expectedName = "myMatcher";
        // when
        matcher.setName(expectedName);
        // then
        assertEquals(expectedName, matcher.getName(), "Matcher#getName should return the name set via setName");
    }

    @Test
    @DisplayName("setName should allow null and empty strings")
    void testSetNameAllowsNullAndEmpty() {
        // given
        String nullName = null;
        String emptyName = "";
        // when & then – null
        matcher.setName(nullName);
        assertNull(matcher.getName(), "Matcher#getName should return null when setName(null) is called");
        // when & then – empty string
        matcher.setName(emptyName);
        assertEquals(emptyName, matcher.getName(), "Matcher#getName should return empty string when setName(\"\") is called");
    }

    @Test
    @DisplayName("setName should overwrite a previously set name")
    void testSetNameOverwritesPreviousValue() {
        // given initial name
        matcher.setName("firstName");
        assertEquals("firstName", matcher.getName(), "Initial name should be stored");
        // when overwriting
        matcher.setName("secondName");
        // then
        assertEquals("secondName", matcher.getName(), "Subsequent call to setName should replace the previous value");
    }

    /**
     * Verify that a regular, non‑empty string is stored correctly and can be retrieved via {@code getName()}.
     */
    @Test
    @DisplayName("setName should store a regular non‑empty string")
    void testSetNameStoresRegularValue() {
        // given
        String expectedName = "exampleName";
        // when
        matcher.setName(expectedName);
        // then
        assertEquals(expectedName, matcher.getName(), "Matcher#getName should return the name set via setName");
    }

    /**
     * Verify that whitespace (including leading and trailing spaces) is preserved exactly.
     */
    @Test
    @DisplayName("setName should preserve leading/trailing whitespace")
    void testSetNamePreservesWhitespace() {
        // given
        String whitespaceName = "   leading and trailing   ";
        // when
        matcher.setName(whitespaceName);
        // then
        assertEquals(whitespaceName, matcher.getName(), "Matcher#getName should return the exact string with whitespace preserved");
    }
}
