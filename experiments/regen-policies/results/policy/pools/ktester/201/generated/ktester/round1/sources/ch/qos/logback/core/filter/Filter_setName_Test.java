package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.FilterReply;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Filter_setName_Test {

    private Filter<Object> filter;

    /**
     * Simple concrete filter used only for exercising the {@code setName} method.
     */
    private static class TestFilter extends Filter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // The decision logic is irrelevant for the setName test.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering references remain.
        filter = null;
    }

    @Test
    void setName_assignsNameCorrectly() {
        // given
        String expectedName = "myCustomFilter";
        // when
        filter.setName(expectedName);
        // then
        assertEquals(expectedName, filter.getName(), "Filter#getName should return the value previously set via setName");
    }

    @Test
    void setName_allowsNull() {
        // given
        String expectedName = null;
        // when
        filter.setName(expectedName);
        // then
        assertNull(filter.getName(), "Filter#getName should return null when setName is called with null");
    }

    /**
     * Verify that {@code setName} correctly stores a variety of valid inputs,
     * including empty strings and strings with whitespace.
     */
    @ParameterizedTest
    @CsvSource({ // empty string
    "'',          ''", // whitespace only
    "'   ',       '   '", "'filter1',   'filter1'", "'Filter-XYZ','Filter-XYZ'", "'12345',     '12345'" })
    void setName_variousValidInputs(String input, String expected) {
        // when
        filter.setName(input);
        // then
        assertEquals(expected, filter.getName(), () -> "Expected name to be '" + expected + "' after setName('" + input + "')");
    }

    /**
     * Ensure that calling {@code setName} multiple times overwrites the previous value.
     */
    @Test
    void setName_multipleInvocationsOverridePreviousValue() {
        // first assignment
        filter.setName("firstName");
        assertEquals("firstName", filter.getName(), "Initial name should be 'firstName'");
        // second assignment
        filter.setName("secondName");
        assertEquals("secondName", filter.getName(), "Name should be overridden to 'secondName' after second setName call");
    }

    /**
     * Confirm that setting the name does not inadvertently change the lifecycle state.
     * The filter should remain not‑started unless {@code start()} is called explicitly.
     */
    @Test
    void setName_doesNotAffectLifecycleState() {
        // precondition: filter is not started
        assertFalse(filter.isStarted(), "Filter should be not started initially");
        // when: set a name
        filter.setName("lifecycleTest");
        // then: lifecycle state must stay unchanged
        assertFalse(filter.isStarted(), "Calling setName must not start the filter implicitly");
    }
}