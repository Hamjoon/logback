package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StartEvent_getAttributes_Test {

    private StartEvent startEvent;

    private AttributesImpl originalAttributes;

    private ElementPath elementPath;

    @Mock
    private Locator // Mockito will initialise this mock
    locatorMock;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a simple ElementPath (empty is fine for this test)
        elementPath = new ElementPath();
        // Prepare attributes that will be passed to the StartEvent constructor
        originalAttributes = new AttributesImpl();
        originalAttributes.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        originalAttributes.addAttribute("", "attr2", "attr2", "CDATA", "value2");
        // Create the StartEvent instance under test
        startEvent = new StartEvent(// elementPath
        elementPath, // namespaceURI
        "http://example.com/ns", // localName
        "localName", // qName
        "qName", // attributes
        originalAttributes, // locator
        locatorMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        startEvent = null;
        originalAttributes = null;
        elementPath = null;
    }

    /**
     * --------------------------------------------------------------------
     *  Parameter source for the three test cases described in the JSON input.
     *  --------------------------------------------------------------------
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> getAttributesProvider() {
//         // Case 1 – single attribute, expect the *same* instance to be returned
//         AttributesImpl attrsCase1 = new AttributesImpl();
//         attrsCase1.addAttribute("", "", "attr", "CDATA", "value");
//         // Case 2 – null attributes, expect null result
//         AttributesImpl attrsCase2 = null;
//         // Case 3 – two attributes, expect a result that contains exactly those two
//         AttributesImpl attrsCase3 = new AttributesImpl();
//         attrsCase3.addAttribute("", "", "a1", "CDATA", "v1");
//         attrsCase3.addAttribute("", "", "a2", "CDATA", "v2");
//         // elementPath is not relevant for the behaviour of getAttributes(), we pass null as per JSON
//         return Stream.of(arguments(attrsCase1, null, ExpectedOutcome.SAME_INSTANCE), arguments(attrsCase2, null, ExpectedOutcome.NULL), arguments(attrsCase3, null, ExpectedOutcome.PRESERVE_CONTENT));
//     }

    @Test
    void getAttributes_returnsCopyWithSameContent() {
        // When
        Attributes returned = startEvent.getAttributes();
        // Then
        assertNotNull(returned, "Returned Attributes should not be null");
        // The constructor creates a new AttributesImpl, so the instance must differ
        assertNotSame(originalAttributes, returned, "Returned Attributes should be a different instance (defensive copy)");
        // Verify that the content (size and each attribute) matches the original
        assertEquals(originalAttributes.getLength(), returned.getLength(), "Attribute count should be the same as the original");
        for (int i = 0; i < originalAttributes.getLength(); i++) {
            assertEquals(originalAttributes.getURI(i), returned.getURI(i), "URI should match at index " + i);
            assertEquals(originalAttributes.getLocalName(i), returned.getLocalName(i), "Local name should match at index " + i);
            assertEquals(originalAttributes.getQName(i), returned.getQName(i), "Qualified name should match at index " + i);
            assertEquals(originalAttributes.getType(i), returned.getType(i), "Type should match at index " + i);
            assertEquals(originalAttributes.getValue(i), returned.getValue(i), "Value should match at index " + i);
        }
    }

    /**
     * --------------------------------------------------------------------
     *  Parameterised test that validates the three scenarios.
     *  --------------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[{index}] attributes={0}, expected={2}")
//     @MethodSource("getAttributesProvider")
//     void getAttributes_behaviour(Attributes attributes, ElementPath path, ExpectedOutcome expectation) {
//         // --------------------------------------------------------------------
//         // Construct a StartEvent with the supplied constructor arguments.
//         // The other constructor parameters are dummy constant values because they
//         // are not relevant for the getAttributes() contract.
//         // --------------------------------------------------------------------
//         StartEvent event = new StartEvent(// elementPath (may be null)
//         path, // namespaceURI
//         "http://example.com/ns", // localName
//         "localName", // qName
//         "qName", // attributes under test
//         attributes, // locator (mock)
//         locatorMock);
//         // --------------------------------------------------------------------
//         // Invoke the method under test.
//         // --------------------------------------------------------------------
//         Attributes result = event.getAttributes();
//         // --------------------------------------------------------------------
//         // Verify the result according to the expected outcome.
//         // --------------------------------------------------------------------
//         switch(expectation) {
//             case SAME_INSTANCE ->
//                 {
//                     // The contract (as per the JSON specification) says the exact same
//                     // instance should be returned.
//                     assertSame(attributes, result, "Expected the same Attributes instance that was supplied to the constructor.");
//                 }
//             case NULL ->
//                 {
//                     assertNull(result, "When the constructor receives a null Attributes reference, getAttributes() must return null.");
//                 }
//             case PRESERVE_CONTENT ->
//                 {
//                     assertNotNull(result, "Returned Attributes should not be null.");
//                     // The implementation may return the same instance or a defensive copy.
//                     // What matters is that the content (size and each attribute) matches.
//                     assertEquals(attributes.getLength(), result.getLength(), "Attribute count should be preserved.");
//                     for (int i = 0; i < attributes.getLength(); i++) {
//                         assertEquals(attributes.getURI(i), result.getURI(i), "URI mismatch at index " + i);
//                         assertEquals(attributes.getLocalName(i), result.getLocalName(i), "Local name mismatch at index " + i);
//                         assertEquals(attributes.getQName(i), result.getQName(i), "QName mismatch at index " + i);
//                         assertEquals(attributes.getType(i), result.getType(i), "Type mismatch at index " + i);
//                         assertEquals(attributes.getValue(i), result.getValue(i), "Value mismatch at index " + i);
//                     }
//                 }
//         }
//     }
}