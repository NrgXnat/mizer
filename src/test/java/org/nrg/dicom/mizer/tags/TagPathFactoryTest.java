package org.nrg.dicom.mizer.tags;

import junit.framework.TestCase;
import org.junit.Test;
import org.nrg.dicom.mizer.TestUtils.TestTag;
import org.nrg.dicom.mizer.TestUtils.TestSeqTag;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import static org.junit.Assert.assertArrayEquals;
import static org.nrg.dicom.mizer.TestUtils.put;

public class TagPathFactoryTest extends TestCase {

    @Test
    public void testSimpleTag() {
        TestTag t = new TestTag( 0x00100010, "");
        TagPath tagPath = TagPathFactory.newInstance( t.tag, null);
        assertArrayEquals( new int[]{t.tag}, tagPath.getTagsAsArray());
    }

    @Test
    public void testSeqItemTag() {
        TestSeqTag t = new TestSeqTag( new int[]{0x00081110,2}, "");
        TagPath tagPath = TagPathFactory.newInstance( t.tag, null);
        assertArrayEquals( t.tag, tagPath.getTagsAsArray());
    }

    @Test
    public void testSeqTag() {
        TestSeqTag t = new TestSeqTag( new int[]{0x00081110,1,00100033}, "");
        TagPath tagPath = TagPathFactory.newInstance( t.tag, null);
        assertArrayEquals( t.tag, tagPath.getTagsAsArray());
    }

    @Test
    public void testPvtCreatorIDTag() {
        TestTag t = new TestTag( 0x00090010, "CreatorID");
        TagPath tagPath = TagPathFactory.newInstance( t.tag, null);
        assertArrayEquals( new int[]{t.tag}, tagPath.getTagsAsArray());
    }

    @Test
    public void testPvtTag() {
        TestTag t = new TestTag( 0x00091100, "");
        TagPath tagPath = TagPathFactory.newInstance( t.tag, null);
        assertArrayEquals( new int[]{t.tag}, tagPath.getTagsAsArray());
    }

    @Test
    public void testPvtCreatorIDTagResolved() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag t1 = new TestTag( 0x00090010, "CreatorID1");
        TestTag t2 = new TestTag( 0x00090011, "CreatorID2");
        put( dobj, t1);
        put( dobj, t2);

        assertTrue( dobj.contains( t1.tag));

        TagPath tagPath = TagPathFactory.newInstance( t1.tag, dobj);
        assertArrayEquals( new int[]{t1.tag}, tagPath.getTagsAsArray());
    }

    @Test
    public void testPvtTagResolved() {
        DicomObjectI dobj = DicomObjectFactory.newInstance();

        TestTag pc1 = new TestTag( 0x00090010, "CreatorID1");
        TestTag pc2 = new TestTag( 0x00090011, "CreatorID2");
        TestTag pc2_1 = new TestTag( 0x00091101, "pvt value");
        put( dobj, pc1);
        put( dobj, pc2);
        put( dobj, pc2_1);

        assertTrue( dobj.contains( pc1.tag));
        assertTrue( dobj.contains( pc2.tag));
        assertTrue( dobj.contains( pc2_1.tag));

        TagPath tagPath = TagPathFactory.newInstance( pc2_1.tag, dobj);
        assertArrayEquals( new int[]{pc2_1.tag}, tagPath.getTagsAsArray());
    }


}