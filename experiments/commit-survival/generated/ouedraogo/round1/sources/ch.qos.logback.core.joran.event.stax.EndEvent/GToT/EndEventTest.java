package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EndEventTest {

    /**
     * Simple concrete implementation of {@link Location} used only for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocation(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public String getMessage() { return null; }
    }

    /*** 1. Basic functionality – normal values ***/
    @Test
    public void toString_shouldReturnFormattedString_forValidNameAndLocation() {
        // arrange
        String name = "myElement";
        Location loc = new SimpleLocation(12, 34);
        EndEvent event = new EndEvent(name, loc);

        // act
        String result = event.toString();

        // assert
        assertEquals("EndEvent(myElement)  [12,34]", result);
    }

    /*** 2. Inherited getters – they must return the values supplied to the constructor ***/
    @Test
    public void getters_shouldReturnConstructorArguments() {
        String name = "testName";
        Location loc = new SimpleLocation(1, 2);
        EndEvent event = new EndEvent(name, loc);

        assertThat(event.getName(), is(name));
        assertThat(event.getLocation(), is(loc));
    }

    /*** 3. Edge case – name is null ***/
    @Test
    public void toString_shouldHandleNullName_gracefully() {
        Location loc = new SimpleLocation(5, 6);
        EndEvent event = new EndEvent(null, loc);

        // null is concatenated as the string "null"
        assertEquals("EndEvent(null)  [5,6]", event.toString());
    }

    /*** 4. Edge case – location is null ***/
    @Test(expected = NullPointerException.class)
    public void toString_shouldThrowNPE_whenLocationIsNull() {
        EndEvent event = new EndEvent("anyName", null);
        // toString accesses location.getLineNumber() → NPE
        event.toString();
    }

    /*** 5. Edge case – extreme line/column numbers ***/
    @Test
    public void toString_shouldDisplayExtremeLineAndColumnNumbers() {
        int max = Integer.MAX_VALUE;
        Location loc = new SimpleLocation(max, max);
        EndEvent event = new EndEvent("maxValues", loc);

        String expected = "EndEvent(maxValues)  [" + max + "," + max + "]";
        assertEquals(expected, event.toString());
    }

    /*** 6. Edge case – zero and negative numbers (allowed by the interface) ***/
    @Test
    public void toString_shouldDisplayZeroAndNegativeNumbers() {
        Location loc = new SimpleLocation(0, -1);
        EndEvent event = new EndEvent("zeroNeg", loc);

        assertEquals("EndEvent(zeroNeg)  [0,-1]", event.toString());
    }
}
