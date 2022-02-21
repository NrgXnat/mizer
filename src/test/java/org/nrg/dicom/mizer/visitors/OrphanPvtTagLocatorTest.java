package org.nrg.dicom.mizer.visitors;

import junit.framework.TestCase;
import org.junit.Test;
import org.nrg.dicom.mizer.TestUtils;
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class OrphanPvtTagLocatorTest extends TestCase {
    @Test
    public void testEmpty() {
        TestUtils.TestTag pb1 = new TestUtils.TestTag(0x00090012, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x00091200, "pb1_1");
        TestUtils.TestSeqTag pb2 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00230020}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00232015}, "pb2_1");
        TestUtils.TestSeqTag pb3 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00230020}, "pb3");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.value);
        dobj.putString( pb1_1.tag, pb1_1.value);
        dobj.putString( pb2.tag, pb2.value);
        dobj.putString( pb2_1.tag, pb2_1.value);
        dobj.putString( pb3.tag, pb3.value);

        OrphanPvtTagLocator locator = new OrphanPvtTagLocator();

        List<List<Integer>> orphanTagArrays = locator.getOrphanPvtTags( dobj);

        assertTrue( orphanTagArrays.isEmpty());
    }

    @Test
    public void testOneOrphanInSeq() {
        TestUtils.TestTag pb1 = new TestUtils.TestTag(0x00090012, "pb1");
        TestUtils.TestTag pb1_1 = new TestUtils.TestTag(0x00091200, "pb1_1");
        TestUtils.TestSeqTag pb2 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00230020}, "pb2");
        TestUtils.TestSeqTag pb2_1 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00232015}, "pb2_1");
//        TestUtils.TestSeqTag pb3 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00230020}, "pb3");
        TestUtils.TestSeqTag pb3_1 = new TestUtils.TestSeqTag( new int[] {0x00091200,0,0x00232015,0,0x00232000}, "pb3_1");

        DicomObjectI dobj = DicomObjectFactory.newInstance();

        dobj.putString( pb1.tag, pb1.value);
        dobj.putString( pb1_1.tag, pb1_1.value);
        dobj.putString( pb2.tag, pb2.value);
        dobj.putString( pb2_1.tag, pb2_1.value);
        dobj.putString( pb3_1.tag, pb3_1.value);

        OrphanPvtTagLocator locator = new OrphanPvtTagLocator();

        List<List<Integer>> orphanTagArrays = locator.getOrphanPvtTags( dobj);

        assertTrue( orphanTagArrays.contains( Arrays.stream(pb3_1.tag).boxed().collect(Collectors.toList())));
    }

}