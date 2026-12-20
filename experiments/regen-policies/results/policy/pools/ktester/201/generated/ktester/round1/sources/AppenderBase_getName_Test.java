package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getName_Test {

    private SimpleAppender appender;

    @Mock
    Filter<String> // used in filter‑related tests
    dummyFilter;

    /**
     * Simple concrete implementation of {@link AppenderBase} used only for testing.
     */
    private static class SimpleAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the name handling logic.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new SimpleAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        appender = null;
    }

    private static Stream<Arguments> basicGetterBehaviourProvider() {
        return Stream.of(// default – name never set
        arguments(null, null, "When an AppenderBase instance is created and no name is set, getName() should return null (default field value).", ""), // regular name
        arguments("MyAppender", "MyAppender", "After calling setName(\"MyAppender\"), getName() must return the exact string that was set.", ""), // empty string
        arguments("", "", "Setting the name to an empty string (setName(\"\")) should be reflected by getName() returning an empty string.", ""), // whitespace only
        arguments("   ", "   ", "Whitespace‑only names are allowed; after setName(\"   \") getName() should return the same whitespace string.", ""), // very long name
        arguments("A_Very_Long_Appender_Name_That_Exceeds_Normal_Length_1234567890", "A_Very_Long_Appender_Name_That_Exceeds_Normal_Length_1234567890", "A long name should be stored and returned unchanged; after setName with a long string, getName() returns that long string.", ""), // start() should not affect name
        arguments("StartedAppender", "StartedAppender", "Calling start() does not modify the name; after setName(\"StartedAppender\") and start(), getName() still returns \"StartedAppender\".", "start"), // stop() should not affect name
        arguments("StoppedAppender", "StoppedAppender", "Calling stop() does not modify the name; after setName(\"StoppedAppender\") and stop(), getName() still returns \"StoppedAppender\".", "stop"));
    }

    private static Stream<Arguments> multipleSetNameProvider() {
        return Stream.of(arguments(new String[] { "FirstName", "SecondName" }, "SecondName", "Set the name to \"FirstName\" and then to \"SecondName\"; the last call wins."), arguments(new String[] { "SameName", "SameName" }, "SameName", "Set the name to \"SameName\" twice; the value should remain unchanged."));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(arguments("測試Appender🚀", "測試Appender🚀", "Unicode string with Chinese characters and an emoji must be preserved."), arguments("Line1\nLine2\tEnd", "Line1\nLine2\tEnd", "String containing newline and tab characters must be preserved."));
    }

    private static Stream<Arguments> filterOperationsProvider() {
        return Stream.of(arguments("FilterAwareAppender", true, false, "FilterAwareAppender", "Adding a dummy filter must not affect the stored name."), arguments("ClearedFiltersAppender", false, true, "ClearedFiltersAppender", "Clearing all filters must not affect the stored name."));
    }

    @Test
    void getName_returnsNullWhenNotSet() {
        // GIVEN: a newly created appender (name not set)
        // WHEN: getName() is invoked
        String name = appender.getName();
        // THEN: the result should be null
        assertNull(name, "Appender name should be null before being set");
    }

    @Test
    void getName_returnsPreviouslySetValue() {
        // GIVEN: an appender with a specific name
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // WHEN: getName() is called
        String actualName = appender.getName();
        // THEN: it should return the name that was set
        assertEquals(expectedName, actualName, "Appender name should match the value supplied via setName()");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicGetterBehaviourProvider")
    void getName_basicGetterBehaviour(String setName, String expected, String description, String lifecycleAction) {
        // GIVEN: a fresh appender
        if (setName != null) {
            appender.setName(setName);
        }
        // WHEN: optional lifecycle transition is performed
        if ("start".equals(lifecycleAction)) {
            appender.start();
        } else if ("stop".equals(lifecycleAction)) {
            appender.stop();
        }
        // THEN: getName() must return the expected value
        assertEquals(expected, appender.getName(), () -> "Unexpected name after " + (lifecycleAction.isEmpty() ? "no lifecycle call" : lifecycleAction));
    }

    @Test
    void getName_explicitNullHandling() {
        // GIVEN: name is explicitly set to null
        appender.setName(null);
        // WHEN: getName() is invoked
        String name = appender.getName();
        // THEN: it must return null
        assertNull(name, "Explicitly setting name to null should result in getName() returning null");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("multipleSetNameProvider")
    void getName_multipleSetNameCalls(String[] namesToSet, String expected, String description) {
        // GIVEN: sequential setName calls
        for (String n : namesToSet) {
            appender.setName(n);
        }
        // WHEN: getName() is invoked
        String actual = appender.getName();
        // THEN: the last set value wins
        assertEquals(expected, actual, description);
    }

    @Test
    void getName_afterLifecycleTransitions() {
        // GIVEN: name set before any lifecycle changes
        String lifecycleName = "LifecycleName";
        appender.setName(lifecycleName);
        // WHEN: start → stop → start sequence is executed
        appender.start();
        appender.stop();
        appender.start();
        // THEN: name must stay untouched
        assertEquals(lifecycleName, appender.getName(), "Lifecycle methods must not alter the name");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("specialCharactersProvider")
    void getName_specialCharacters(String setName, String expected, String description) {
        // GIVEN: a name containing special Unicode / control characters
        appender.setName(setName);
        // WHEN: getName() is called
        String actual = appender.getName();
        // THEN: the exact same string must be returned
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("filterOperationsProvider")
    void getName_afterFilterOperations(String setName, boolean addFilter, boolean clearFilters, String expected, String description) {
        // GIVEN: name is set
        appender.setName(setName);
        // WHEN: filter manipulation is performed
        if (addFilter) {
            appender.addFilter(dummyFilter);
        }
        if (clearFilters) {
            appender.clearAllFilters();
        }
        // THEN: name must remain unchanged
        assertEquals(expected, appender.getName(), description);
    }
}
