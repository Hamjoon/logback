package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including signatures) in SaxEvent
     * ----------------------------------------------------------------------
     * public String getLocalName()
     * public Locator getLocator()
     * public String getNamespaceURI()
     * public String getQName()
     * ---------------------------------------------------------------------- */

    /**
     * Helper method to create a simple, fully‑populated LocatorImpl instance.
     */
    private LocatorImpl createSampleLocator() {
        LocatorImpl loc = new LocatorImpl();
        loc.setPublicId("public-id");
        loc.setSystemId("system-id");
        loc.setLineNumber(42);
        loc.setColumnNumber(7);
        return loc;
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests – each getter returns the value supplied to
    // the constructor.
    // ----------------------------------------------------------------------

    @Test
    public void testGettersReturnSuppliedValues() {
        String ns = "http://example.com/ns";
        String local = "localName";
        String qname = "prefix:localName";
        LocatorImpl originalLocator = createSampleLocator();

        SaxEvent event = new SaxEvent(ns, local, qname, originalLocator);

        assertEquals("Namespace URI should match constructor argument", ns, event.getNamespaceURI());
        assertEquals("Local name should match constructor argument", local, event.getLocalName());
        assertEquals("Qualified name should match constructor argument", qname, event.getQName());

        // Verify that the locator returned is a snapshot (different instance)
        assertNotSame("Locator should be a snapshot copy, not the same instance",
                originalLocator, event.getLocator());

        // The snapshot must contain the same data as the original at construction time
        Locator snapshot = event.getLocator();
        assertEquals("Public ID should be copied", originalLocator.getPublicId(), snapshot.getPublicId());
        assertEquals("System ID should be copied", originalLocator.getSystemId(), snapshot.getSystemId());
        assertEquals("Line number should be copied", originalLocator.getLineNumber(), snapshot.getLineNumber());
        assertEquals("Column number should be copied", originalLocator.getColumnNumber(), snapshot.getColumnNumber());
    }

    // ----------------------------------------------------------------------
    // Edge‑case tests – handling of null arguments
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorAllowsNullNamespaceURI() {
        String ns = null;
        String local = "local";
        String qname = "qname";
        LocatorImpl locator = createSampleLocator();

        SaxEvent event = new SaxEvent(ns, local, qname, locator);
        assertNull("Namespace URI should be null when passed as null", event.getNamespaceURI());
        assertEquals(local, event.getLocalName());
        assertEquals(qname, event.getQName());
    }

    @Test
    public void testConstructorAllowsNullLocalName() {
        String ns = "ns";
        String local = null;
        String qname = "qname";
        LocatorImpl locator = createSampleLocator();

        SaxEvent event = new SaxEvent(ns, local, qname, locator);
        assertNull("Local name should be null when passed as null", event.getLocalName());
        assertEquals(ns, event.getNamespaceURI());
        assertEquals(qname, event.getQName());
    }

    @Test
    public void testConstructorAllowsNullQName() {
        String ns = "ns";
        String local = "local";
        String qname = null;
        LocatorImpl locator = createSampleLocator();

        SaxEvent event = new SaxEvent(ns, local, qname, locator);
        assertNull("QName should be null when passed as null", event.getQName());
        assertEquals(ns, event.getNamespaceURI());
        assertEquals(local, event.getLocalName());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenLocatorIsNull() {
        // The LocatorImpl copy‑constructor throws NPE if the argument is null.
        new SaxEvent("ns", "local", "qname", null);
    }

    // ----------------------------------------------------------------------
    // Snapshot isolation test – changes to the original locator after
    // construction must not affect the locator stored in SaxEvent.
    // ----------------------------------------------------------------------

    @Test
    public void testLocatorSnapshotIsImmutableAfterConstruction() {
        LocatorImpl original = createSampleLocator();

        SaxEvent event = new SaxEvent("ns", "local", "qname", original);

        // Change the original locator after the SaxEvent has been created
        original.setPublicId("changed-public-id");
        original.setSystemId("changed-system-id");
        original.setLineNumber(999);
        original.setColumnNumber(888);

        Locator snapshot = event.getLocator();

        // Snapshot must retain the original values, not the mutated ones
        assertThat(snapshot.getPublicId(), is("public-id"));
        assertThat(snapshot.getSystemId(), is("system-id"));
        assertThat(snapshot.getLineNumber(), is(42));
        assertThat(snapshot.getColumnNumber(), is(7));
    }

    // ----------------------------------------------------------------------
    // Additional sanity check – getters never return mutable internal state
    // that can be used to modify the SaxEvent instance.
    // ----------------------------------------------------------------------

    @Test
    public void testGetLocatorReturnsIndependentObject() {
        LocatorImpl original = createSampleLocator();
        SaxEvent event = new SaxEvent("ns", "local", "qname", original);

        Locator retrieved = event.getLocator();

        // Modify the retrieved locator
        retrieved.setLineNumber(12345);
        retrieved.setPublicId("new-public-id");

        // The internal snapshot inside SaxEvent must stay unchanged
        Locator internal = event.getLocator();
        assertThat(internal.getLineNumber(), is(42));
        assertThat(internal.getPublicId(), is("public-id"));
    }
}
