package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Comprehensive JUnit‑4 test suite for {@link EndEvent}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Correct construction and exposure of the {@code name} and {@code location}
 *       fields via the inherited {@code getName()} and {@code getLocation()} methods.</li>
 *   <li>Exact formatting of {@code toString()} for normal, edge‑case and error
 *       scenarios.</li>
 *   <li>Behaviour when {@code null} values are supplied to the constructor.</li>
 * </ul>
 *
 * <p>Only the public API shown in the prompt is used; no external mocking libraries
 * are employed.  A tiny concrete {@link Location} implementation is provided
 * inside the test file because {@code Location} is an interface from the JDK and
 * the library does not expose a concrete class.</p>
 */
public class EndEventTest {

    /**
     * Minimal {@link Location} implementation used for testing.
     */
    private static class SimpleLocation implements Location {
        private final int line;
        private final int column;

        SimpleLocation(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
    }

    /**
     * Typical case: non‑null name and a valid location.
     * Verifies that the constructor correctly stores the values and that the
     * inherited getters return them unchanged.
     */
    @Test
    public void testConstructorAndGetters_Typical() {
        String expectedName = "myElement";
        Location expectedLocation = new SimpleLocation(12, 34);

        EndEvent event = new EndEvent(expectedName, expectedLocation);

        assertThat(event.getName(), is(expectedName));
        assertThat(event.getLocation(), is(sameInstance(expectedLocation)));
    }

    /**
     * Typical {@code toString()} format.
     * Expected format: {@code EndEvent(name)  [line,column]}.
     */
    @Test
    public void testToString_Typical() {
        EndEvent event = new EndEvent("testTag", new SimpleLocation(5, 10));
        String actual = event.toString();

        assertThat(actual, is("EndEvent(testTag)  [5,10]"));
    }

    /**
     * Edge case: {@code name} is {@code null} but location is valid.
     * The string representation should contain the literal string {@code "null"} for the name.
     */
    @Test
    public void testToString_NullName() {
        EndEvent event = new EndEvent(null, new SimpleLocation(1, 2));
        String actual = event.toString();

        assertThat(actual, is("EndEvent(null)  [1,2]"));
    }

    /**
     * Error scenario: {@code location} is {@code null}.
     * The constructor accepts the {@code null} value (the library does not guard against it),
     * but calling {@code toString()} must throw a {@link NullPointerException}
     * because the implementation dereferences the location.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_NullLocation_ThrowsNPE() {
        EndEvent event = new EndEvent("anyName", null);
        // The following call is expected to NPE.
        event.toString();
    }

    /**
     * Edge case: both name and location are {@code null}.
     * The getters should return {@code null}, and {@code toString()} must still throw NPE.
     */
    @Test
    public void testConstructor_NullNameAndLocation() {
        EndEvent event = new EndEvent(null, null);
        assertNull(event.getName());
        assertNull(event.getLocation());

        // Verify that toString() now throws NPE due to null location.
        try {
            event.toString();
            fail("Expected NullPointerException because location is null");
        } catch (NullPointerException expected) {
            // success
        }
    }

    /**
     * Verify that two different {@code EndEvent} instances with the same data are
     * distinct objects (no overridden {@code equals} in the class).
     */
    @Test
    public void testDistinctInstances() {
        Location loc = new SimpleLocation(3, 7);
        EndEvent e1 = new EndEvent("elem", loc);
        EndEvent e2 = new EndEvent("elem", loc);

        assertThat(e1, is(not(sameInstance(e2))));
        // Their string representations are equal, confirming data equality.
        assertThat(e1.toString(), is(e2.toString()));
    }
}
