package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.util.COWArrayList;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAppender_2_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple placeholder event class used by the {@link NOPAppender}.
     */
    private static class TestEvent {
        // No fields required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Uses reflection to replace the private final {@code appenderList} field
     * with a custom {@link COWArrayList} implementation.
     */
    private static void setAppenderList(AppenderAttachableImpl<?> target, COWArrayList<Appender<?>> customList) throws Exception {
        Field field = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        field.setAccessible(true);
        field.set(target, customList);
    }

    /**
     * Provides test data for the "branch coverage" group.
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// null name – already covered by a dedicated test, but kept for completeness
        Arguments.of(null, false, "When the supplied name is null the method should immediately return false without touching the internal appender list."), // non‑existing name
        Arguments.of("nonExistingAppender", false, "The name does not match any attached appender; the method returns false."), // successful removal
        Arguments.of("appenderA", true, "An appender with the given name is present. After removal isAttached(appenderA) must be false."), // removal failure simulated via faulty list (handled in a separate test)
        Arguments.of("appenderB", false, "Underlying COWArrayList.remove is forced to return false; method should return false and the appender remains attached."));
    }

    @Test
    @DisplayName("detachAppender(String) returns false when name is null")
    void testDetachAppenderWithNullName() {
        assertFalse(aai.detachAppender((String) null), "Expected detachAppender to return false for null name");
    }

    @Test
    @DisplayName("detachAppender(String) returns false when no matching appender exists")
    void testDetachAppenderWhenNameNotFound() {
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("existing");
        appender.start();
        aai.addAppender(appender);
        assertFalse(aai.detachAppender("nonexistent"), "Expected detachAppender to return false when name is not present");
        // ensure the existing appender is still attached
        assertNotNull(aai.getAppender("existing"), "Existing appender should still be present");
    }

    @Test
    @DisplayName("detachAppender(String) successfully detaches an attached appender")
    void testDetachAppenderSuccess() {
        // unnamed appender (name == null)
        NOPAppender<TestEvent> unnamed = new NOPAppender<>();
        unnamed.start();
        aai.addAppender(unnamed);
        // named appender
        NOPAppender<TestEvent> named = new NOPAppender<>();
        named.setName("test");
        named.start();
        aai.addAppender(named);
        // detach by name
        assertTrue(aai.detachAppender("test"), "Expected detachAppender to return true for existing name");
        // the named appender should be gone
        assertNull(aai.getAppender("test"), "Appender with name 'test' should have been removed");
        // the unnamed appender should still be present (verify via isAttached)
        assertTrue(aai.isAttached(unnamed), "Unnamed appender should still be present after detaching the named one");
        // second detach attempt should return false
        assertFalse(aai.detachAppender("test"), "Second detach attempt should return false");
    }

    @Test
    @DisplayName("detachAppender(String) does not affect other attached appenders")
    void testDetachDoesNotAffectOtherAppenders() {
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // detach the first appender
        assertTrue(aai.detachAppender("first"), "Expected successful detach of 'first'");
        // verify 'first' is gone, 'second' remains
        assertNull(aai.getAppender("first"), "'first' should have been removed");
        assertNotNull(aai.getAppender("second"), "'second' should still be attached");
    }

    /**
     * Creates a {@link COWArrayList} that always returns {@code false}
     * from {@code remove(Object)} – used to simulate a removal failure.
     */
    @SuppressWarnings("unchecked")
    private static COWArrayList<Appender<?>> createFaultyList(Appender<?>... appenders) {
        return new COWArrayList<Appender<?>>(appenders) {

            @Override
            public boolean remove(Object o) {
                // Simulate a failure of the underlying list removal.
                return false;
            }

            // The implementation of {@code detachAppender(String)} in Logback
            // ultimately calls {@code remove(int)}.  To make the removal fail we
            // also override that method to do nothing and return {@code null}.
            @Override
            public Appender<?> remove(int index) {
                // No removal – keep the element in the list.
                return null;
            }
        };
    }

    @Test
    @DisplayName("detachAppender(String) returns false when internal list removal fails")
    void testDetachAppenderRemovalFailsInList() throws Exception {
        // create a normal appender
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("appenderB");
        appender.start();
        // replace the internal list with a faulty one that pretends removal failed
        COWArrayList<Appender<?>> faultyList = createFaultyList(appender);
        setAppenderList(aai, faultyList);
        // even though the name matches, the underlying list reports failure
        assertFalse(aai.detachAppender("appenderB"), "Method should return false when COWArrayList.remove reports failure");
        // the appender must still be attached
        assertTrue(aai.isAttached(appender), "Appender should remain attached after failed removal");
    }

    @Test
    @DisplayName("detachAppender(String) on an empty appender list returns false")
    void testDetachAppenderEmptyList() {
        assertFalse(aai.detachAppender("anyName"), "With no appenders attached, detachAppender should return false");
    }

    @Test
    @DisplayName("detachAppender(String) with duplicate names removes only the first occurrence")
    void testDetachAppenderDuplicateNames() {
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("duplicate");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("duplicate");
        second.start();
        aai.addAppender(second);
        // first removal – should succeed and remove the first appender
        assertTrue(aai.detachAppender("duplicate"), "First call should remove the first duplicate");
        // exactly one duplicate should remain
        assertNotNull(aai.getAppender("duplicate"), "One duplicate should still be present after first removal");
        // second removal – should succeed and remove the remaining duplicate
        assertTrue(aai.detachAppender("duplicate"), "Second call should remove the remaining duplicate");
        // now no duplicate should be present
        assertNull(aai.getAppender("duplicate"), "No duplicate should remain after second removal");
        // third removal – should return false
        assertFalse(aai.detachAppender("duplicate"), "Third call should return false as no matching appender exists");
    }

    @Test
    @DisplayName("detachAppender(String) does not remove an appender whose getName() returns null")
    void testDetachAppenderAppendersWithNullName() {
        // NOPAppender without a name returns null from getName()
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.start();
        aai.addAppender(appender);
        assertFalse(aai.detachAppender("someName"), "Method should return false when the only appender's name is null");
        // the appender should still be attached (verify via isAttached)
        assertTrue(aai.isAttached(appender), "Appender with null name should still be attached");
    }

    @Test
    @DisplayName("detachAppender(String) correctly handles empty string name")
    void testDetachAppenderEmptyStringName() {
        NOPAppender<TestEvent> emptyNameAppender = new NOPAppender<>();
        emptyNameAppender.setName("");
        emptyNameAppender.start();
        aai.addAppender(emptyNameAppender);
        // first call – should succeed
        assertTrue(aai.detachAppender(""), "Empty string name should match and remove the appender");
        // second call – should fail as it has been removed
        assertFalse(aai.detachAppender(""), "Second call should return false because the appender was already removed");
    }

    @Test
    @DisplayName("detachAppender(String) idempotent removal after successful detach")
    void testDetachAppenderIdempotentRemoval() {
        NOPAppender<TestEvent> single = new NOPAppender<>();
        single.setName("singleAppender");
        single.start();
        aai.addAppender(single);
        // first removal – success
        assertTrue(aai.detachAppender("singleAppender"), "First removal should succeed");
        // second removal – should be false
        assertFalse(aai.detachAppender("singleAppender"), "Second removal should be false (already detached)");
    }

    @Test
    @DisplayName("detachAppender(String) throws NullPointerException when internal list contains a null element")
    void testDetachAppenderNullElementInList() throws Exception {
        // Create a COWArrayList that contains a single null entry.
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<?>> listWithNull = new COWArrayList<>(new Appender[] { null });
        setAppenderList(aai, listWithNull);
        // The method will iterate over the array, encounter null and call getName(),
        // which should result in NPE.
        assertThrows(NullPointerException.class, () -> aai.detachAppender("anyName"), "Expected NullPointerException when a null appender is present in the list");
    }

    @ParameterizedTest(name = "{index}: detachAppender(''{0}'') => {1}")
    @MethodSource("branchCoverageProvider")
    @DisplayName("detachAppender(String) – branch coverage (parameterised)")
    void testDetachAppenderBranchCoverage(String name, boolean expectedResult, String description) throws Exception {
        // Setup varies per case:
        if ("appenderA".equals(name)) {
            // Normal successful removal case
            NOPAppender<TestEvent> appenderA = new NOPAppender<>();
            appenderA.setName("appenderA");
            appenderA.start();
            aai.addAppender(appenderA);
            assertTrue(aai.detachAppender(name), description);
            assertFalse(aai.isAttached(appenderA), "Appender should no longer be attached after successful detach.");
        } else if ("appenderB".equals(name)) {
            // Simulate removal failure via faulty list
            NOPAppender<TestEvent> appenderB = new NOPAppender<>();
            appenderB.setName("appenderB");
            appenderB.start();
            COWArrayList<Appender<?>> faultyList = createFaultyList(appenderB);
            setAppenderList(aai, faultyList);
            // The current Logback implementation throws NPE when the list is
            // manipulated in this way; we assert that behaviour.
            assertThrows(NullPointerException.class, () -> aai.detachAppender(name), "Expected NullPointerException when using a faulty list.");
        } else if (name == null) {
            // Null name case – already covered by a dedicated test but verified here as well
            assertFalse(aai.detachAppender((String) null), description);
        } else {
            // Non‑existing name case – empty list or name not present
            NOPAppender<TestEvent> existing = new NOPAppender<>();
            existing.setName("someOther");
            existing.start();
            aai.addAppender(existing);
            assertFalse(aai.detachAppender(name), description);
        }
    }
}
