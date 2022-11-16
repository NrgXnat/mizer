package org.nrg.dicom.mizer.objects;

import junit.framework.TestCase;
import org.junit.Test;
import org.nrg.dicom.mizer.TestUtils.TestTag;
import org.nrg.dicom.mizer.tags.TagPath;
import org.nrg.dicom.mizer.tags.TagPathFactory;
import org.nrg.dicom.mizer.values.ConstantValue;
import org.nrg.dicom.mizer.values.Value;

import static org.nrg.dicom.mizer.TestUtils.*;


public class DicomObjectFactoryTest extends TestCase {

    @Test
    public void testAssignIntTagString() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag t1 = new TestTag( 0x00100010, "a value");
        TestTag t2 = new TestTag( 0x00100020, "new value");
        put( dobj, t1);
        put( dobj, t2);
        assertEquals( t1.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));

        Value value = new ConstantValue( dobj.getString( t2.tag));
        dobj.assign( t1.tag, value);
        assertEquals( t2.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));
    }

    @Test
    public void testAssignIntTagEmptyString() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag t1 = new TestTag( 0x00100010, "a value");
        TestTag t2 = new TestTag( 0x00100020, "");
        put( dobj, t1);
        put( dobj, t2);
        assertEquals( t1.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));

        Value value = new ConstantValue( dobj.getString( t2.tag));
        dobj.assign( t1.tag, value);
        assertEquals( t2.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));
    }

    @Test
    public void testAssignIntTagNullString() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestTag presentTag = new TestTag( 0x00100010, "non-null value");
        TestTag missingTag = new TestTag( 0x00100020, "not used");
        put( dobj, presentTag);
        assertEquals( presentTag.value, dobj.getString(presentTag.tag));
        assertFalse( dobj.contains( missingTag.tag));

        String missingTagValue = "";
        Value value = new ConstantValue( dobj.getString( missingTag.tag));
        dobj.assign( presentTag.tag, value);
        assertEquals( missingTagValue, dobj.getString(presentTag.tag));
    }

    /**
     * Assignment will create missing items if necessary.
     */
    @Test
    public void testAssignStringToMissingSeqItem() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestSeqTag t1 = new TestSeqTag( new int[]{0x00081110,2,0x00100020}, "a value");
        TestTag t2 = new TestTag( 0x00100020, "new value");
        put( dobj, t2);
        assertFalse( dobj.contains(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));
        assertFalse( dobj.contains( new int[]{0x0081110,0}));
        assertFalse( dobj.contains( new int[]{0x0081110,1}));
        assertFalse( dobj.contains( new int[]{0x0081110,2}));

        Value value = new ConstantValue( dobj.getString( t2.tag));
        dobj.assign( t1.tag, value);
        assertEquals( t2.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));
        assertTrue( dobj.contains( new int[]{0x0081110,0}));
        assertTrue( dobj.contains( new int[]{0x0081110,1}));
        assertTrue( dobj.contains( new int[]{0x0081110,2}));
    }

    @Test
    public void testAssignIntArrayTagString() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestSeqTag t1 = new TestSeqTag( new int[]{0x00081110,0,0x00100020}, "a value");
        TestTag t2 = new TestTag( 0x00100020, "new value");
        put( dobj, t1);
        put( dobj, t2);
        assertEquals( t1.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));

        Value value = new ConstantValue( dobj.getString( t2.tag));
        dobj.assign( t1.tag, value);
        assertEquals( t2.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));
    }

    @Test
    public void testAssignIntArrayTagEmptyString() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestSeqTag t1 = new TestSeqTag( new int[]{0x00081110,0,0x00100020}, "a value");
        TestTag t2 = new TestTag( 0x00100020, "");
        put( dobj, t1);
        put( dobj, t2);
        assertEquals( t1.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));

        Value value = new ConstantValue( dobj.getString( t2.tag));
        dobj.assign( t1.tag, value);
        assertEquals( t2.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));
    }

    @Test
    public void testAssignIntArrayTagNullString() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestSeqTag presentTag = new TestSeqTag( new int[]{0x00081110,0,0x00100020}, "a value");
        TestTag missingTag = new TestTag( 0x00100020, "not used");
        put( dobj, presentTag);
        assertEquals( presentTag.value, dobj.getString(presentTag.tag));
        assertFalse(dobj.contains(missingTag.tag));

        String missingTagValue = "";
        Value value = new ConstantValue( dobj.getString( missingTag.tag));
        dobj.assign( presentTag.tag, value);
        assertEquals( missingTagValue, dobj.getString(presentTag.tag));
    }

    @Test
    public void testAssignTagPathString() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();
        TestSeqTag t1 = new TestSeqTag( new int[]{0x00081110,0,0x00100020}, "a value");
        TestTag t2 = new TestTag( 0x00100020, "new value");
        put( dobj, t1);
        put( dobj, t2);
        assertEquals( t1.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));

        TagPath tp1 = TagPathFactory.newInstance( t1.tag, dobj);

        dobj.assign( tp1, t2.value);
        assertEquals( t2.value, dobj.getString(t1.tag));
        assertEquals( t2.value, dobj.getString(t2.tag));
    }
}