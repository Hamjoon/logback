package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventTest {

    /**
     * Helper method to create a populated LocatorImpl.
     */
    private LocatorImpl createSampleLocator() {
        LocatorImpl loc = new LocatorImpl();
        loc.setPublicId("public-id");
        loc.setSystemId("system-id");
        loc.setLineNumber(42);
        loc.setColumnNumber(7);
        return loc;
    }

    @Test
    public void testConstructorAndGettersWithNonNullValues() {
        String ns = "http://example.com/ns";
        String local = "localName";
        String qname = "prefix:localName";
        LocatorImpl originalLocator = createSampleLocator();

        SaxEvent event = new SaxEvent(ns, local, qname, originalLocator);

        // Verify simple getters
        assertEquals(ns, event.getNamespaceURI());
        assertEquals(local, event.getLocalName());
        assertEquals(qname, event.getQName());

        // Verify locator snapshot
        Locator snapshot = event.getLocator();
        assertNotNull(snapshot);
        assertTrue(snapshot instanceof LocatorImpl);
        // The snapshot should be a different instance than the original
        assertNotSame(originalLocator, snapshot);

        // All fields should be copied correctly
        assertEquals(originalLocator.getPublicId(), snapshot.getPublicId());
        assertEquals(originalLocator.getSystemId(), snapshot.getSystemId());
        assertEquals(originalLocator.getLineNumber(), snapshot.getLineNumber());
        assertEquals(originalLocator.getColumnNumber(), snapshot.getColumnNumber());
    }

    @Test
    public void testLocatorSnapshotIsImmutableAfterConstruction() {
        LocatorImpl mutableLocator = createSampleLocator();
        SaxEvent event = new SaxEvent("ns", "ln", "qn", mutableLocator);

        // Change the original locator after the event was created
        mutableLocator.setPublicId("changed-public");
        mutableLocator.setSystemId("changed-system");
        mutableLocator.setLineNumber(999);
        mutableLocator.setColumnNumber(888);

        Locator snapshot = event.getLocator();

        // The snapshot must retain the original values, not the mutated ones
        assertThat(snapshot.getPublicId(), is("public-id"));
        assertThat(snapshot.getSystemId(), is("system-id"));
        assertThat(snapshot.getLineNumber(), is(42));
        assertThat(snapshot.getColumnNumber(), is(7));
    }

    @Test
    public void testConstructorWithNullStrings() {
        LocatorImpl loc = createSampleLocator();

        // All string arguments can be null; they should be returned unchanged by getters
        SaxEvent event = new SaxEvent(null, null, null, loc);

        assertNull(event.getNamespaceURI());
        assertNull(event.getLocalName());
        assertNull(event.getQName());

        // Locator should still be correctly snapshot
        Locator snapshot = event.getLocator();
        assertNotNull(snapshot);
        assertEquals(loc.getLineNumber(), snapshot.getLineNumber());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenLocatorIsNull() {
        // LocatorImpl constructor copies the locator; passing null should cause NPE
        new SaxEvent("ns", "ln", "qn", null);
    }

    @Test
    public void testMultipleEventsDoNotShareLocatorInstances() {
        LocatorImpl loc1 = createSampleLocator();
        LocatorImpl loc2 = createSampleLocator();
        loc2.setLineNumber(100);
        loc2.setColumnNumber(200);

        SaxEvent event1 = new SaxEvent("ns1", "ln1", "qn1", loc1);
        SaxEvent event2 = new SaxEvent("ns2", "ln2", "qn2", loc2);

        // Ensure each event has its own locator snapshot
        assertNotSame(event1.getLocator(), event2.getLocator());

        // Verify that their values are independent
        assertEquals(42, event1.getLocator().getLineNumber());
        assertEquals(7, event1.getLocator().getColumnNumber());

        assertEquals(100, event2.getLocator().getLineNumber());
        assertEquals(200, event2.getLocator().getColumnNumber());
    }
}
