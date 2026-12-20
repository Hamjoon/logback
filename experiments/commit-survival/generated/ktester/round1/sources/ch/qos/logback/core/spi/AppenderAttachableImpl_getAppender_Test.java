package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.util.COWArrayList;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.params.provider.Arguments;

class AppenderAttachableImpl_getAppender_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple placeholder event class used by the NOPAppender.
     */
    private static class TestEvent {
        // No fields required – the NOPAppender does not inspect the event
    }

    /**
     * Helper that keeps a reference to the last created {@link NOPAppender}
     * for the parameterised tests. It also remembers each appender by its name
     * so that the expected instance can be retrieved correctly.
     */
    private static class TestHelper {

        /**
         * The {@link AppenderAttachableImpl} currently under test.
         */
        private static AppenderAttachableImpl<TestEvent> currentAai;

        /**
         * map name → appender, populated when {@link #addAppenders} is called.
         * The first occurrence of a name is retained (subsequent duplicates are ignored)
         * to match the expected behaviour of the tests.
         */
        private static final Map<String, NOPAppender<TestEvent>> byName = new HashMap<>();

        static void setCurrentAai(AppenderAttachableImpl<TestEvent> aai) {
            currentAai = aai;
        }

        @SafeVarargs
        static void addAppenders(NOPAppender<TestEvent>... appenders) {
            for (NOPAppender<TestEvent> app : appenders) {
                app.start();
                // use the current test instance
                currentAai.addAppender(app);
                // store only the first occurrence of a given name (including null)
                if (!byName.containsKey(app.getName())) {
                    byName.put(app.getName(), app);
                }
            }
        }

        static Appender<TestEvent> getAppenderByName(String name) {
            // Return the appender that was stored under this name during setup.
            return byName.get(name);
        }

        /**
         * clear the map before each test run
         */
        static void reset() {
            byName.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
        TestHelper.setCurrentAai(aai);
        TestHelper.reset();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
        TestHelper.setCurrentAai(null);
    }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> additionalScenarioProvider() {
//         return Stream.of(// 1. empty list – any non‑null name returns null
//         Arguments.of("Empty list should return null for any name", (Runnable) () -> {
//             /* no appenders added */
//         }, "anyName", null), // 2. three appenders – locate the second one
//         Arguments.of("Three appenders – should return the second ('second')", (Runnable) () -> {
//             NOPAppender<TestEvent> first = new NOPAppender<>();
//             first.setName("first");
//             first.start();
//             NOPAppender<TestEvent> second = new NOPAppender<>();
//             second.setName("second");
//             second.start();
//             NOPAppender<TestEvent> third = new NOPAppender<>();
//             third.setName("third");
//             third.start();
//             // add in order
//             TestHelper.addAppenders(first, second, third);
//         }, "second", TestHelper.getAppenderByName("second")), // 3. duplicate names – first occurrence should be returned
//         Arguments.of("Duplicate names – should return the first occurrence", (Runnable) () -> {
//             NOPAppender<TestEvent> firstDup = new NOPAppender<>();
//             firstDup.setName("dup");
//             firstDup.start();
//             NOPAppender<TestEvent> secondDup = new NOPAppender<>();
//             secondDup.setName("dup");
//             secondDup.start();
//             TestHelper.addAppenders(firstDup, secondDup);
//         }, "dup", TestHelper.getAppenderByName("dup")), // 4. empty string as name
//         Arguments.of("Appender with empty string name should be found", (Runnable) () -> {
//             NOPAppender<TestEvent> empty = new NOPAppender<>();
//             empty.setName("");
//             empty.start();
//             TestHelper.addAppenders(empty);
//         }, "", TestHelper.getAppenderByName("")), // 5. name with leading/trailing spaces
//         Arguments.of("Appender with spaced name should be found exactly", (Runnable) () -> {
//             NOPAppender<TestEvent> spaced = new NOPAppender<>();
//             spaced.setName(" name with spaces ");
//             spaced.start();
//             TestHelper.addAppenders(spaced);
//         }, " name with spaces ", TestHelper.getAppenderByName(" name with spaces ")), // 6. attached appender whose getName() returns null
//         Arguments.of("Appender with null name should not match any non‑null search", (Runnable) () -> {
//             @SuppressWarnings("unchecked")
//             Appender<TestEvent> nullNameAppender = mock(Appender.class);
//             when(nullNameAppender.getName()).thenReturn(null);
//             when(nullNameAppender.toString()).thenReturn("nullNameAppender");
//             // start is a no‑op for mocks
//             // ensure currentAai is set
//             TestHelper.setCurrentAai(TestHelper.currentAai);
//             TestHelper.currentAai.addAppender(nullNameAppender);
//         }, "someName", null));
//     }

    @Test
    void getAppenderReturnsNullWhenNameIsNull() {
        assertNull(aai.getAppender(null), "Expected null when name is null");
    }

    @Test
    void getAppenderFindsExistingAppenderByName() {
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        Appender<TestEvent> found = aai.getAppender("second");
        assertNotNull(found, "Appender should be found");
        assertSame(second, found, "Returned appender should be the one with matching name");
    }

    @Test
    void getAppenderReturnsNullWhenAppenderNotPresent() {
        NOPAppender<TestEvent> existing = new NOPAppender<>();
        existing.setName("existing");
        existing.start();
        aai.addAppender(existing);
        assertNull(aai.getAppender("missing"), "Expected null for a non‑existent appender name");
    }

    @Test
    void getAppenderFindsSingleMatchingAppender() {
        NOPAppender<TestEvent> appenderA = new NOPAppender<>();
        appenderA.setName("appenderA");
        appenderA.start();
        aai.addAppender(appenderA);
        Appender<TestEvent> found = aai.getAppender("appenderA");
        assertNotNull(found, "Appender should be found");
        assertSame(appenderA, found, "Returned instance must be the attached appender");
    }

    @Test
    void getAppenderFindsCorrectAppenderAmongMultiple() {
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("appenderB");
        second.start();
        aai.addAppender(second);
        NOPAppender<TestEvent> third = new NOPAppender<>();
        third.setName("third");
        third.start();
        aai.addAppender(third);
        Appender<TestEvent> found = aai.getAppender("appenderB");
        assertNotNull(found, "Appender should be found");
        assertSame(second, found, "Returned appender must be the one with the matching name");
    }

    @Test
    void getAppenderIsCaseSensitive() {
        NOPAppender<TestEvent> lower = new NOPAppender<>();
        lower.setName("appendera");
        lower.start();
        aai.addAppender(lower);
        assertNull(aai.getAppender("APPENDERa"), "Name comparison must be case‑sensitive, therefore no match is expected");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalScenarioProvider")
    void additionalScenarios(String description, Runnable setup, String searchName, Appender<TestEvent> expected) {
        setup.run();
        Appender<TestEvent> result = aai.getAppender(searchName);
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            assertSame(expected, result, description);
        }
    }

    @Test
    void getAppenderThrowsWhenInternalListContainsNull() throws Exception {
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<TestEvent>> internalList = (COWArrayList<Appender<TestEvent>>) listField.get(aai);
        internalList.add(null);
        assertThrows(NullPointerException.class, () -> aai.getAppender("anyName"), "Expected NullPointerException when a null appender is present in the list");
    }

//     @Test
//     void getAppenderPropagatesExceptionFromAppenderGetName() {
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> faultyAppender = mock(Appender.class);
//         when(faultyAppender.getName()).thenThrow(new RuntimeException("boom"));
//         aai.addAppender(faultyAppender);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> aai.getAppender("trigger"), "Exception from appender.getName() should propagate");
//         assertEquals("boom", ex.getMessage());
//     }
}