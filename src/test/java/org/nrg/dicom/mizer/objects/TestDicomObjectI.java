package org.nrg.dicom.mizer.objects;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.nrg.dicom.mizer.TestUtils.put;

import static org.nrg.dicom.mizer.TestUtils.*;

public class TestDicomObjectI {

    /**
     * DicomObjectI.getString( int tag)
     * returns multi-valued tags as single string with sub-values separated by '\'
     * returns missing tags as null.
     */
    @Test
    public void testGetString() {
        TestTag t1 = new TestTag(0x00100010, "t1");
        TestTag t2 = new TestTag(0x0010002, "t1\\t2");
        TestTag empty = new TestTag(0x00100021, "");
        TestTag missing = new TestTag(0x00101001, "");
        TestTag unknownVR = new TestTag(0x00300102, "unknown");
        TestTag missing_unknownVR = new TestTag(0x00300103, "");
        TestTag empty_unknownVR = new TestTag(0x00300104, "");

        DicomObjectI dobj = DicomObjectFactory.newInstance();
        put(dobj, t1);
        put(dobj, t2);
        put(dobj, empty);
        put(dobj, unknownVR);
        put(dobj, empty_unknownVR);

        assertTrue( dobj.contains( t1.tag));
        assertTrue( dobj.contains( t2.tag));
        assertTrue( dobj.contains( empty.tag));
        assertFalse( dobj.contains( missing.tag));
        assertTrue( dobj.contains( unknownVR.tag));
        assertFalse( dobj.contains( missing_unknownVR.tag));
        assertTrue( dobj.contains( empty_unknownVR.tag));

        String s = dobj.getString(empty.tag);
        String s2 = dobj.getString(missing.tag);
        String un = dobj.getString(unknownVR.tag);
        String missing_un = dobj.getString(missing_unknownVR.tag);
        String empty_un = dobj.getString(empty_unknownVR.tag);

        assertEquals( t1.initialValue, dobj.getString(t1.tag));
        assertEquals( t2.initialValue, dobj.getString(t2.tag));
        assertEquals( empty.initialValue, dobj.getString(empty.tag));
        assertNull( dobj.getString(missing.tag));
        assertTrue(StringUtils.isEmpty( dobj.getString(empty.tag)));
        assertTrue(StringUtils.isBlank( dobj.getString(empty.tag)));
        assertTrue(StringUtils.isEmpty( dobj.getString(missing.tag)));
        assertTrue(StringUtils.isBlank( dobj.getString(missing.tag)));
        assertEquals( unknownVR.initialValue, dobj.getString(unknownVR.tag));
        assertNull( dobj.getString(missing_unknownVR.tag));
    }
}
