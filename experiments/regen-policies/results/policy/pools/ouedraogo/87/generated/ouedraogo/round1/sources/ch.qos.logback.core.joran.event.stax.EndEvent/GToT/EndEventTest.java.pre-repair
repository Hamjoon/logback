package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link EndEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of the constructor and {@code toString()}</li>
 *   <li>handling of {@code null} name values</li>
 *   <li>handling of {@code null} {@link Location}</li>
 *   <li>edge cases such as negative line/column numbers</li>
 * </ul>
 */
public class EndEventTest {

    /**
     * Simple concrete implementation of {@link javax.xml.stream.Location}
     * used only for testing.  All methods required by the interface are
     * provided; the non‑essential ones return dummy values.
     */
    private static class TestLocation implements javax.xml.stream.Location {
        private final int lineNumber;
        private final int columnNumber;
        private final long characterOffset;
        private final String publicId;
        private final String systemId;

        TestLocation(int lineNumber, int columnNumber) {
            this(lineNumber, columnNumber, -1L, null, null);
        }

        TestLocation(int lineNumber, int columnNumber,
                     long characterOffset, String publicId, String systemId) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.publicId = publicId;
            this.systemId = systemId;
        }

        @Override public int getLineNumber() { return lineNumber; }

        @Override public int getColumnNumber() { return columnNumber; }

        @Override public long getCharacterOffset() { return characterOffset; }

        @Override public String getPublicId() { return publicId; }

        @Override public String getSystemId() { return systemId; }
    }

    /*** 1. Basic successful construction and getters ***/
    @Test
    public void testConstructorAndGetters() {
        String name = "myElement";
        TestLocation loc = new TestLocation(5, 12);
        EndEvent event = new EndEvent(name, loc);

        assertEquals("Name should be stored unchanged", name, event.getName());
        assertSame("Location instance should be stored unchanged", loc, event.getLocation());
    }

    /*** 2. Normal toString output ***/
    @Test
    public void testToStringNormal() {
        EndEvent event = new EndEvent("testTag", new TestLocation(10, 20));
        String expected = "EndEvent(testTag)  [10,20]";
        assertEquals("toString should format name and location correctly", expected, event.toString());
    }

    /*** 3. toString with null name ***/
    @Test
    public void testToStringNullName() {
        EndEvent event = new EndEvent(null, new TestLocation(1, 1));
        String expected = "EndEvent(null)  [1,1]";
        assertEquals("toString must handle null name gracefully", expected, event.toString());
    }

    /*** 4. toString with negative line/column numbers (edge case) ***/
    @Test
    public void testToStringNegativeLocation() {
        EndEvent event = new EndEvent("negatives", new TestLocation(-3, -7));
        String expected = "EndEvent(negatives)  [-3,-7]";
        assertEquals("toString should reflect negative line/column numbers", expected, event.toString());
    }

    /*** 5. Null Location should cause NullPointerException when toString is invoked ***/
    @Test(expected = NullPointerException.class)
    public void testToStringNullLocationThrowsNPE() {
        EndEvent event = new EndEvent("any", null);
        // The constructor itself does not dereference the location, but toString does.
        event.toString(); // should throw NPE
    }

    /*** 6. Verify that getLocation returns the exact object provided ***/
    @Test
    public void testGetLocationIdentity() {
        TestLocation loc = new TestLocation(42, 24);
        EndEvent event = new EndEvent("identityTest", loc);
        assertSame("getLocation must return the same instance passed to the constructor", loc, event.getLocation());
    }

    /*** 7. Verify that getName returns the exact string (including empty string) ***/
    @Test
    public void testGetNameEmptyString() {
        EndEvent event = new EndEvent("", new TestLocation(3, 4));
        assertEquals("Empty string name should be returned unchanged", "", event.getName());
    }
}
