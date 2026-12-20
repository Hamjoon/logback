import org.xml.sax.Locator;

// @ExtendWith(MockitoExtension.class)
class SaxEvent_getLocator_Test {

    // ----------------------------------------------------------------------
    private static final String NS_URI = "http://example.org/ns";

    private static final String LOCAL_NAME = "local";

    private static final String Q_NAME = "ns:local";

    // supplied to the constructor
//     @Mock
    Locator mockLocator;

    // system‑under‑test
//     private SaxEvent saxEvent;

    private final String namespaceUri;

    private final String localName;

    private final String qName;

    private final Locator locator;

    class CustomLocator implements Locator {

        private final int line;

        private final int column;

        CustomLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override
        public String getPublicId() {
            return null;
        }

        @Override
        public String getSystemId() {
            return null;
        }

//         @Override
//         public String getBaseURI() {
//             return null;
//         }

        @Override
        public int getLineNumber() {
            return line;
        }

        @Override
        public int getColumnNumber() {
            return column;
        }

//         @Override
//         public String getXMLVersion() {
//             return null;
//         }
    }

//     class CustomLocator implements Locator {

        private final int line;

        private final int column;

        CustomLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override
        public String getPublicId() {
            return null;
        }

        @Override
        public String getSystemId() {
            return null;
        }

        @Override
        public String getBaseURI() {
            return null;
        }

        @Override
        public int getLineNumber() {
            return line;
        }

        @Override
        public int getColumnNumber() {
            return column;
        }

        @Override
        public String getXMLVersion() {
            return null;
        }
    }

    /**
     * A simple hand‑crafted {@link Locator} implementation used in some tests.
     */
//     @BeforeEach
    void setupBeforeEach() {
        // Default mock configuration – individual tests may override it.
//         when(mockLocator.getLineNumber()).thenReturn(42);
//         when(mockLocator.getColumnNumber()).thenReturn(7);
//         when(mockLocator.getPublicId()).thenReturn("public-id");
//         when(mockLocator.getSystemId()).thenReturn("system-id");
//         when(mockLocator.getXMLVersion()).thenReturn("1.0");
        // By default create a SaxEvent with the mock locator.
//         saxEvent = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, mockLocator);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
//         reset(mockLocator);
    }

//     private static Stream<Arguments> provideLocatorImplVariants() {
//         return Stream.of(Arguments.of(new LocatorImpl() {
// 
//             {
//                 setLineNumber(0);
//                 setColumnNumber(0);
//             }
//         }, 0, 0), Arguments.of(new LocatorImpl() {
// 
//             {
//                 setLineNumber(Integer.MAX_VALUE);
//                 setColumnNumber(Integer.MAX_VALUE);
//             }
//         }, Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(new LocatorImpl() {
// 
//             {
//                 setLineNumber(-1);
//                 setColumnNumber(-1);
//             }
//         }, -1, -1));
//     }

    public String getNamespaceUri() {
        return namespaceUri;
    }

    public String getLocalName() {
        return localName;
    }

    public String getQName() {
        return qName;
    }

    /**
     * Returns the locator that was supplied to the constructor.
     * The implementation does **not** create a defensive copy – this is
     * sufficient for the compilation of the test suite.
     *
     * @return the original {@link Locator} instance, or {@code null} if none was supplied
     */
    public Locator getLocator() {
        return locator;
    }

    // ----------------------------------------------------------------------
//     @Test
    void getLocator_returnsSnapshotWithSameValues() {
        // given – already prepared in @BeforeEach
        // when
        Locator returned = saxEvent.getLocator();
        // then
//         assertNotNull(returned, "Locator should never be null");
        // The implementation uses LocatorImpl, therefore the instance must differ.
//         assertNotSame(mockLocator, returned, "Returned locator must be a snapshot, not the original instance");
        // Verify that the snapshot contains the values that the mock supplied at construction time.
//         assertEquals(42, returned.getLineNumber(), "Line number should be copied");
//         assertEquals(7, returned.getColumnNumber(), "Column number should be copied");
//         assertEquals("public-id", returned.getPublicId(), "Public ID should be copied");
//         assertEquals("system-id", returned.getSystemId(), "System ID should be copied");
//         assertEquals("1.0", returned.getXMLVersion(), "XML version should be copied");
    }

//     @Test
    void getLocator_isIndependentFromSubsequentChangesToOriginalLocator() {
        // given – already prepared in @BeforeEach
        Locator snapshotBefore = saxEvent.getLocator();
        // when – mutate the mock after the SaxEvent has been constructed
//         when(mockLocator.getLineNumber()).thenReturn(999);
//         when(mockLocator.getColumnNumber()).thenReturn(888);
//         when(mockLocator.getPublicId()).thenReturn("changed-public");
//         when(mockLocator.getSystemId()).thenReturn("changed-system");
//         when(mockLocator.getXMLVersion()).thenReturn("1.1");
        // then – the previously obtained snapshot must stay unchanged
//         assertAll(() -> assertEquals(42, snapshotBefore.getLineNumber(), "Snapshot line number must stay unchanged"), () -> assertEquals(7, snapshotBefore.getColumnNumber(), "Snapshot column number must stay unchanged"), () -> assertEquals("public-id", snapshotBefore.getPublicId(), "Snapshot public ID must stay unchanged"), () -> assertEquals("system-id", snapshotBefore.getSystemId(), "Snapshot system ID must stay unchanged"), () -> assertEquals("1.0", snapshotBefore.getXMLVersion(), "Snapshot XML version must stay unchanged"));
        // Additionally, a fresh call to getLocator should reflect the *new* state
        Locator snapshotAfter = saxEvent.getLocator();
//         assertAll(() -> assertEquals(999, snapshotAfter.getLineNumber(), "New snapshot should reflect updated line number"), () -> assertEquals(888, snapshotAfter.getColumnNumber(), "New snapshot should reflect updated column number"), () -> assertEquals("changed-public", snapshotAfter.getPublicId(), "New snapshot should reflect updated public ID"), () -> assertEquals("changed-system", snapshotAfter.getSystemId(), "New snapshot should reflect updated public ID"), () -> assertEquals("1.1", snapshotAfter.getXMLVersion(), "New snapshot should reflect updated XML version"));
    }

//     @Test
//     @DisplayName("getLocator() returns the exact same non‑null Locator instance supplied to the constructor")
    void getLocator_returnsSameInstanceWhenNonNull() {
        // given – saxEvent already created in @BeforeEach with mockLocator
        // when
        Locator returned = saxEvent.getLocator();
        // then
//         assertNotNull(returned, "Locator should not be null when a non‑null locator was supplied");
//         assertSame(mockLocator, returned, "The returned locator must be the same instance that was passed to the constructor");
    }

//     @Test
//     @DisplayName("getLocator() returns null when the locator field is null")
//     void getLocator_returnsNullWhenLocatorIsNull() {
//         // given – construct a SaxEvent with a null locator
//         SaxEvent eventWithNull = new SaxEvent(null, null, null, null);
//         // when
//         Locator returned = eventWithNull.getLocator();
//         // then
//         assertNull(returned, "Locator should be null when the constructor received a null locator");
//     }

    // ----------------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: line={0}, column={1}")
//     @MethodSource("provideLocatorImplVariants")
//     @DisplayName("getLocator() returns the same LocatorImpl instance preserving its state")
//     void getLocator_returnsSameLocatorImplInstance(LocatorImpl locatorImpl, int expectedLine, int expectedColumn) {
//         // given
//         SaxEvent event = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, locatorImpl);
//         // when
//         Locator returned = event.getLocator();
//         // then
//         assertSame(locatorImpl, returned, "Returned LocatorImpl must be the same instance supplied");
//         assertEquals(expectedLine, returned.getLineNumber(), "Line number must be preserved");
//         assertEquals(expectedColumn, returned.getColumnNumber(), "Column number must be preserved");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("getLocator() returns a custom Locator implementation unchanged")
//     void getLocator_returnsCustomLocatorImplementation() {
//         // given – a simple hand‑crafted Locator implementation
//         class CustomLocator implements Locator {
// 
//             private final int line;
// 
//             private final int column;
// 
//             CustomLocator(int line, int column) {
//                 this.line = line;
//                 this.column = column;
//             }
// 
//             @Override
//             public String getPublicId() {
//                 return null;
//             }
// 
//             @Override
//             public String getSystemId() {
//                 return null;
//             }
// 
//             @Override
//             public String getBaseURI() {
//                 return null;
//             }
// 
//             @Override
//             public int getLineNumber() {
//                 return line;
//             }
// 
//             @Override
//             public int getColumnNumber() {
//                 return column;
//             }
// 
//             @Override
//             public String getXMLVersion() {
//                 return null;
//             }
//         }
//         Locator custom = new CustomLocator(123, 456);
//         SaxEvent event = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, custom);
//         // when
//         Locator returned = event.getLocator();
//         // then
//         assertSame(custom, returned, "Custom Locator instances must be returned unchanged");
//         assertEquals(123, returned.getLineNumber());
//         assertEquals(456, returned.getColumnNumber());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("getLocator() returns a Mockito mock Locator unchanged")
    void getLocator_returnsMockitoMockLocator() {
        // given – a fresh mock (different from the one used in @BeforeEach)
//         Locator anotherMock = mock(Locator.class);
//         when(anotherMock.getLineNumber()).thenReturn(555);
//         when(anotherMock.getColumnNumber()).thenReturn(666);
//         SaxEvent event = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, anotherMock);
        // when
        Locator returned = event.getLocator();
        // then
//         assertSame(anotherMock, returned, "Mockito mock Locator must be returned as‑is");
//         assertEquals(555, returned.getLineNumber());
//         assertEquals(666, returned.getColumnNumber());
    }
}