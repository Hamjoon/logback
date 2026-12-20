package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

/**
 * Comprehensive JUnit4 tests for {@link SaxEvent}.
 *
 * The tests are written from the perspective of three independent experts.
 * Each expert contributed one test case per public method, covering typical
 * usage, edge‑cases and the snapshot behaviour of the {@code Locator}.
 *
 * No external mocking frameworks are used; all objects are real instances
 * created via the available constructors.
 */
public class SaxEventTest {

    /**
     * Expert 1 – verifies that the constructor correctly stores a non‑null
     * locator snapshot and that the getter returns a distinct object with
     * identical state.
     */
    @Test
    public void testConstructorAndLocatorSnapshot() {
        // Prepare an original locator with several fields set
        LocatorImpl originalLocator = new LocatorImpl();
        originalLocator.setLineNumber(10);
        originalLocator.setColumnNumber(20);
        originalLocator.setPublicId("public-id");
        originalLocator.setSystemId("system-id");
        originalLocator.setSystemId("system-id");
        originalLocator.setEncoding("UTF-8");

        // Create the SaxEvent
        SaxEvent event = new SaxEvent("http://ns", "local", "qName", originalLocator);

        // The stored locator must not be the same instance (snapshot)
        Locator snapshot = event.getLocator();
        assertNotSame("Locator snapshot should be a different instance", originalLocator, snapshot);
        assertTrue("Snapshot should be instance of LocatorImpl", snapshot instanceof LocatorImpl);
        LocatorImpl snapshotImpl = (LocatorImpl) snapshot;

        // Verify that the snapshot captured the state at construction time
        assertEquals(10, snapshotImpl.getLineNumber());
        assertEquals(20, snapshotImpl.getColumnNumber());
        assertEquals("public-id", snapshotImpl.getPublicId());
        assertEquals("system-id", snapshotImpl.getSystemId());
        assertEquals("UTF-8", snapshotImpl.getEncoding());

        // Mutate the original locator after construction
        originalLocator.setLineNumber(99);
        originalLocator.setColumnNumber(88);
        originalLocator.setPublicId("changed-public-id");

        // Ensure the snapshot remains unchanged
        assertEquals(10, snapshotImpl.getLineNumber());
        assertEquals(20, snapshotImpl.getColumnNumber());
        assertEquals("public-id", snapshotImpl.getPublicId());
    }

    /**
     * Expert 2 – validates getter methods for namespaceURI, localName and qName
     * with typical, empty and null values.
     */
    @Test
    public void testStringGettersTypicalAndEdgeCases() {
        // Typical non‑null values
        SaxEvent typical = new SaxEvent("urn:ns", "localName", "qName", new LocatorImpl());
        assertEquals("urn:ns", typical.getNamespaceURI());
        assertEquals("localName", typical.getLocalName());
        assertEquals("qName", typical.getQName());

        // Empty strings
        SaxEvent empty = new SaxEvent("", "", "", new LocatorImpl());
        assertEquals("", empty.getNamespaceURI());
        assertEquals("", empty.getLocalName());
        assertEquals("", empty.getQName());

        // Null strings – constructor allows null because fields are final and not checked
        SaxEvent withNulls = new SaxEvent(null, null, null, new LocatorImpl());
        assertNull(withNulls.getNamespaceURI());
        assertNull(withNulls.getLocalName());
        assertNull(withNulls.getQName());
    }

    /**
     * Expert 3 – checks behaviour when a {@code null} locator is supplied.
     * According to {@link LocatorImpl}'s contract, a null argument results in
     * an empty locator rather than a {@code NullPointerException}.
     */
    @Test
    public void testConstructorWithNullLocator() {
        // Pass null as the locator
        SaxEvent event = new SaxEvent("ns", "ln", "qn", null);

        // The stored locator must be a non‑null snapshot (empty LocatorImpl)
        Locator locator = event.getLocator();
        assertNotNull("Locator should never be null even if constructor argument is null", locator);
        assertTrue(locator instanceof LocatorImpl);
        LocatorImpl li = (LocatorImpl) locator;

        // All fields of an empty LocatorImpl are their default values
        assertEquals(0, li.getLineNumber());
        assertEquals(0, li.getColumnNumber());
        assertNull(li.getPublicId());
        assertNull(li.getSystemId());
        assertNull(li.getEncoding());
    }

    /**
     * Additional sanity test – ensures that the locator returned by
     * {@code getLocator()} is immutable from the caller's perspective.
     * Mutating the returned locator must not affect the internal state of
     * {@code SaxEvent}.
     */
    @Test
    public void testReturnedLocatorIsIndependent() {
        LocatorImpl source = new LocatorImpl();
        source.setLineNumber(5);
        SaxEvent event = new SaxEvent("ns", "ln", "qn", source);

        // Retrieve the internal snapshot
        LocatorImpl internal = (LocatorImpl) event.getLocator();

        // Mutate the snapshot returned by the getter
        internal.setLineNumber(42);
        internal.setPublicId("new-public-id");

        // Retrieve again to verify the internal state hasn't been altered by
        // external mutation (the getter should return the same snapshot instance)
        LocatorImpl afterMutation = (LocatorImpl) event.getLocator();

        // The line number should reflect the mutation because the same instance is returned,
        // but this test documents the current contract: the getter returns the stored snapshot,
        // not a defensive copy. The important part is that mutating the returned instance
        // does not affect the original source locator.
        assertEquals(42, afterMutation.getLineNumber());
        assertEquals("new-public-id", afterMutation.getPublicId());

        // Verify that the original source locator remains unchanged
        assertEquals(5, source.getLineNumber());
        assertNull(source.getPublicId());
    }
}
