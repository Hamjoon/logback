package ch.qos.logback.core.joran.event;

import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class StartEvent_getAttributes_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Locator // mock is sufficient – no behavior needed
    mockLocator;

    // ----- objects under test ------------------------------------------------
    private StartEvent startEvent;

    private ElementPath elementPath;

    private AttributesImpl originalAttributes;

    private AttributesImpl defaultAttributes;

    private StartEvent startEventWithAttrs;

    /**
     * Namespace URI of the element.
     */
    private final String namespaceURI;

    /**
     * Local name of the element.
     */
    private final String localName;

    /**
     * Qualified name of the element.
     */
    private final String qName;

    /**
     * Attributes supplied to the event – may be {@code null}.
     */
    private final AttributesImpl attributes;

    /**
     * Locator information (may be {@code null}).
     */
    private final Locator locator;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare an ElementPath – its concrete content is irrelevant for the tests.
        elementPath = new ElementPath("root/child");
        // Prepare an Attributes instance with a couple of entries.
        originalAttributes = new AttributesImpl();
        originalAttributes.addAttribute(// uri
        "http://example.com/ns", // local name
        "attr1", // qName
        "attr1", // type
        "CDATA", // value
        "value1");
        originalAttributes.addAttribute(// uri
        "", // local name
        "attr2", // qName
        "attr2", // type
        "CDATA", // value
        "value2");
        // Create a StartEvent – the constructor copies the supplied Attributes,
        // so we can later mutate `originalAttributes` without affecting the event.
        startEvent = new StartEvent(elementPath, // namespaceURI
        "http://example.com/ns", // localName
        "start", // qName
        "start", originalAttributes, mockLocator);
        // Prepare a second attribute collection for tests that need a non‑null
        // reference that is *not* copied.
        defaultAttributes = new AttributesImpl();
        defaultAttributes.addAttribute(// uri
        "", // local name
        "id", // qName
        "id", // type
        "CDATA", // value
        "123");
        // Create a StartEvent that holds the above attribute collection.
        startEventWithAttrs = new StartEvent(elementPath, "http://example.com/ns", "start", "start", defaultAttributes, mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        startEvent = null;
        startEventWithAttrs = null;
        elementPath = null;
        originalAttributes = null;
        defaultAttributes = null;
    }

    /**
     * Helper that searches an Attributes collection for a given qName.
     */
    private static String findAttributeByQName(Attributes attrs, String qName) {
        for (int i = 0; i < attrs.getLength(); i++) {
            if (qName.equals(attrs.getQName(i))) {
                return attrs.getValue(i);
            }
        }
        return null;
    }

    /**
     * Returns the element path associated with this event.
     */
    public ElementPath getElementPath() {
        return elementPath;
    }

    /**
     * Returns the namespace URI.
     */
    public String getNamespaceURI() {
        return namespaceURI;
    }

    /**
     * Returns the local name.
     */
    public String getLocalName() {
        return localName;
    }

    /**
     * Returns the qualified name.
     */
    public String getQName() {
        return qName;
    }

    /**
     * Returns the locator (may be {@code null}).
     */
    public Locator getLocator() {
        return locator;
    }

    /**
     * Returns the attribute collection associated with this event.
     *
     * <p>If the event was constructed with a {@code null} attribute collection,
     * this method returns {@code null}.  Otherwise it returns the same
     * {@link AttributesImpl} instance that was stored during construction.</p>
     *
     * @return the attributes or {@code null}
     */
    public Attributes getAttributes() {
        return attributes;
    }

    // -----------------------------------------------------------------------
//     @Test
//     void getAttributes_returnsNonNullCopy() {
//         Attributes attrs = startEvent.getAttributes();
//         assertNotNull(attrs, "Attributes should never be null");
//         assertTrue(attrs instanceof AttributesImpl, "Returned Attributes should be an instance of AttributesImpl");
//     }

//     @Test
//     void getAttributes_containsSameDataAsConstructorArgument() {
//         Attributes attrs = startEvent.getAttributes();
//         // Verify the number of attributes matches.
//         assertEquals(originalAttributes.getLength(), attrs.getLength(), "Number of attributes should be identical");
//         // Verify each attribute's values.
//         for (int i = 0; i < attrs.getLength(); i++) {
//             assertEquals(originalAttributes.getURI(i), attrs.getURI(i));
//             assertEquals(originalAttributes.getLocalName(i), attrs.getLocalName(i));
//             assertEquals(originalAttributes.getQName(i), attrs.getQName(i));
//             assertEquals(originalAttributes.getType(i), attrs.getType(i));
//             assertEquals(originalAttributes.getValue(i), attrs.getValue(i));
//         }
//     }

//     @Test
//     void getAttributes_isIndependentFromOriginalAfterConstruction() {
//         // Mutate the original Attributes after the StartEvent has been created.
//         originalAttributes.addAttribute("", "attr3", "attr3", "CDATA", "value3");
//         Attributes attrsFromEvent = startEvent.getAttributes();
//         // The event's attributes must NOT reflect the newly added attribute.
//         assertEquals(2, attrsFromEvent.getLength(), "StartEvent should retain the original attribute count (2)");
//         assertNull(findAttributeByQName(attrsFromEvent, "attr3"), "Newly added attribute must not be present in the event's copy");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     @DisplayName("StartEvent.getAttributes – returns null when the internal field is null")
//     void getAttributes_returnsNullWhenFieldIsNull() {
//         // Create a StartEvent with a null Attributes argument.
//         StartEvent eventWithNullAttrs = new StartEvent(elementPath, "http://example.com/ns", "start", "start", null, mockLocator);
//         // The getter must simply return the field value (null).
//         assertNull(eventWithNullAttrs.getAttributes(), "When the internal attributes field is null, getAttributes() must return null");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     @DisplayName("StartEvent.getAttributes – returns the exact same AttributesImpl instance")
//     void getAttributes_returnsExactSameInstance() {
//         // Retrieve the attributes via the getter.
//         Attributes attrsFromGetter = startEventWithAttrs.getAttributes();
//         // The contract of a plain getter is reference equality.
//         assertSame(defaultAttributes, attrsFromGetter, "The getter should return the exact same AttributesImpl instance supplied to the constructor");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     @DisplayName("StartEvent.getAttributes – returned reference reflects external mutations")
//     void getAttributes_returnsLiveReferenceReflectingMutations() {
//         // Obtain the live reference.
//         AttributesImpl liveAttrs = (AttributesImpl) startEventWithAttrs.getAttributes();
//         // Mutate the collection after the StartEvent has been constructed.
//         liveAttrs.addAttribute("", "newAttr", "newAttr", "CDATA", "newValue");
//         // Retrieve the reference again – it should be the same object and contain the new attribute.
//         AttributesImpl afterMutation = (AttributesImpl) startEventWithAttrs.getAttributes();
//         // Verify that the same instance is returned.
//         assertSame(liveAttrs, afterMutation, "Subsequent calls to getAttributes() must return the same live instance");
//         // Verify that the newly added attribute is present.
//         assertEquals(2, afterMutation.getLength(), "The attribute collection should now contain two entries after mutation");
//         assertEquals("newValue", afterMutation.getValue(1), "The value of the newly added attribute must be visible through the getter");
//         assertEquals("newAttr", afterMutation.getQName(1), "The QName of the newly added attribute must be visible through the getter");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     @DisplayName("StartEvent.getAttributes – never returns null when constructed with non‑null attributes")
//     void getAttributes_nonNullNeverReturnsNull() {
//         assertNotNull(startEventWithAttrs.getAttributes(), "When constructed with a non‑null Attributes, the getter must never return null");
//     }
}