package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

import org.mockito.Mockito;

/**
 * Unit tests for {@link EndEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction of the object</li>
 *   <li>Inherited {@code getName()} and {@code getLocation()} behaviour</li>
 *   <li>Correct formatting of {@code toString()}</li>
 *   <li>Behaviour with edge‑case inputs (empty / null name, zero line/column numbers)</li>
 * </ul>
 *
 * No external library code is used other than JUnit 4, Hamcrest and Mockito,
 * which are explicitly allowed by the task description.
 */
public class EndEventTest {

    private Location mockLocation;

    @Before
    public void setUp() {
        // Create a mock Location that returns deterministic line/column numbers.
        mockLocation = Mockito.mock(Location.class);
        // Default behaviour – can be overridden in individual tests.
        Mockito.when(mockLocation.getLineNumber()).thenReturn(1);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(1);
    }

    @After
    public void tearDown() {
        mockLocation = null;
    }

    /**
     * Verify that the constructor stores the name and location correctly.
     */
    @Test
    public void constructorStoresNameAndLocation() {
        String elementName = "testElement";
        EndEvent event = new EndEvent(elementName, mockLocation);

        assertEquals("The name should be stored unchanged", elementName, event.getName());
        assertSame("The location object should be the same instance passed to the constructor", mockLocation, event.getLocation());
    }

    /**
     * Ensure {@code toString()} produces the expected format.
     */
    @Test
    public void toStringProducesCorrectFormat() {
        // Arrange specific line/column numbers for this test.
        Mockito.when(mockLocation.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(7);

        String elementName = "myElement";
        EndEvent event = new EndEvent(elementName, mockLocation);

        String expected = "EndEvent(" + elementName + ")  [" + 42 + "," + 7 + "]";
        assertEquals("toString() format does not match expected pattern", expected, event.toString());

        // Verify that the location getters are invoked exactly once each.
        Mockito.verify(mockLocation, Mockito.times(1)).getLineNumber();
        Mockito.verify(mockLocation, Mockito.times(1)).getColumnNumber();
    }

    /**
     * Test {@code toString()} when the element name is an empty string.
     */
    @Test
    public void toStringHandlesEmptyName() {
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        EndEvent event = new EndEvent("", mockLocation);
        String expected = "EndEvent()  [" + 10 + "," + 20 + "]";
        assertEquals("toString() should correctly handle empty element name", expected, event.toString());
    }

    /**
     * Test behaviour when the name supplied to the constructor is {@code null}.
     * The current implementation does not guard against null, so the
     * {@code getName()} method should return {@code null} and {@code toString()}
     * should render the string "null" in the place of the name.
     */
    @Test
    public void constructorAcceptsNullName() {
        Mockito.when(mockLocation.getLineNumber()).thenReturn(5);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(15);

        EndEvent event = new EndEvent(null, mockLocation);

        assertNull("getName() should return null when constructed with a null name", event.getName());

        String expected = "EndEvent(null)  [" + 5 + "," + 15 + "]";
        assertEquals("toString() should include the literal \"null\" when name is null", expected, event.toString());
    }

    /**
     * Verify that {@code toString()} works correctly when line and column numbers are zero.
     * Zero is a valid value according to the StAX API and should be displayed as such.
     */
    @Test
    public void toStringHandlesZeroLineAndColumn() {
        Mockito.when(mockLocation.getLineNumber()).thenReturn(0);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(0);

        EndEvent event = new EndEvent("zeroCase", mockLocation);
        String expected = "EndEvent(zeroCase)  [0,0]";
        assertEquals("toString() should correctly display zero line/column numbers", expected, event.toString());
    }

    /**
     * Ensure that multiple EndEvent instances are independent.
     */
    @Test
    public void multipleInstancesAreIndependent() {
        Location location1 = Mockito.mock(Location.class);
        Location location2 = Mockito.mock(Location.class);
        Mockito.when(location1.getLineNumber()).thenReturn(1);
        Mockito.when(location1.getColumnNumber()).thenReturn(2);
        Mockito.when(location2.getLineNumber()).thenReturn(3);
        Mockito.when(location2.getColumnNumber()).thenReturn(4);

        EndEvent eventA = new EndEvent("A", location1);
        EndEvent eventB = new EndEvent("B", location2);

        assertEquals("A", eventA.getName());
        assertEquals("B", eventB.getName());

        assertEquals("EndEvent(A)  [1,2]", eventA.toString());
        assertEquals("EndEvent(B)  [3,4]", eventB.toString());

        // Verify that each mock was consulted only for its own instance.
        Mockito.verify(location1, Mockito.times(1)).getLineNumber();
        Mockito.verify(location1, Mockito.times(1)).getColumnNumber();
        Mockito.verify(location2, Mockito.times(1)).getLineNumber();
        Mockito.verify(location2, Mockito.times(1)).getColumnNumber();
    }

    /**
     * Demonstrate that the {@code EndEvent} class correctly inherits the
     * {@code getLocation()} method from {@link StaxEvent}.
     */
    @Test
    public void inheritedGetLocationReturnsExactInstance() {
        EndEvent event = new EndEvent("inheritanceTest", mockLocation);
        Location returned = event.getLocation();
        assertSame("Inherited getLocation() should return the exact Location instance passed to the constructor", mockLocation, returned);
    }

    /**
     * Confirm that the {@code EndEvent} class inherits {@code getName()} correctly.
     */
    @Test
    public void inheritedGetNameReturnsExactValue() {
        String name = "inheritedName";
        EndEvent event = new EndEvent(name, mockLocation);
        assertEquals("Inherited getName() should return the name supplied to the constructor", name, event.getName());
    }

    /**
     * Verify that {@code toString()} does not depend on other Location methods
     * such as {@code getSystemId()} or {@code getPublicId()}.
     */
    @Test
    public void toStringIgnoresOtherLocationProperties() {
        // Set up a location that throws if unexpected methods are called.
        Location strictLocation = Mockito.mock(Location.class, invocation -> {
            String method = invocation.getMethod().getName();
            if (!method.equals("getLineNumber") && !method.equals("getColumnNumber")) {
                throw new AssertionError("Unexpected call to Location." + method);
            }
            return invocation.callRealMethod();
        });
        Mockito.when(strictLocation.getLineNumber()).thenReturn(8);
        Mockito.when(strictLocation.getColumnNumber()).thenReturn(9);

        EndEvent event = new EndEvent("strict", strictLocation);
        String expected = "EndEvent(strict)  [8,9]";
        assertEquals("toString() should only use line/column numbers", expected, event.toString());
    }
}
