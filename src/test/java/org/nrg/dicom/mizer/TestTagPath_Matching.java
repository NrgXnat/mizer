/*
 * DicomEdit: TestTagPathSyntax
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.mizer;

import org.junit.Test;
import org.nrg.dicom.mizer.tags.*;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Run tests of TagPath matching.
 *
 * Attempts to provide adequate coverage of the following features:
 * 1. Public Tags
 * 2. Private Tags
 * 3. Tag wildcard characters
 *   a. 'x' or 'X' stand for any hex digit
 *   b. '@' stands for any even hex digit
 *   c. '#' stands for any odd hex digit.
 *   The semantics of these wildcards are not tested here but help inform why the syntax is like it is.
 * 4. Sequences of Public and Private Tags nested arbitrarily deep.
 * 5. Sequence tag wild cards: '*' and '?'
 * 6. Sequence items can have a specific item number reference or no reference.
 * 7. Sequence item number wild card: '%'
 *
 * Created by drm on 2020/05/05.
 */
public class TestTagPath_Matching {

    @Test
    public void testSimplePublicTag() {
        // (001A,001f)
        TagPath tp = new TagPath();
        Tag tag = new TagPublic( "001A", "001f");
        tp.addTag( tag);

        // (001a,001F)  true
        TagPath test_tp = new TagPath();
        tag = new TagPublic( "001a", "001F");
        test_tp.addTag( tag);
        assertTrue( tp.isMatch( test_tp));
    }

    @Test
    public void testHexDigitWildcard() {
        // (001a,001X)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic( "001a","001X");
        tagPath.addTag( tag);

        // (001a,001a) true
        TagPath testPath = new TagPath();
        tag = new TagPublic( 0x001a001a);
        testPath.addTag( tag);
        assertTrue( tagPath.isMatch( testPath));

        // (x01a,001a)  false
        testPath = new TagPath();
        tag = new TagPublic( "x01a","001a");
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));

        // (001a,001x)   false
        testPath = new TagPath();
        tag = new TagPublic( "001a","001X");
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));

        // (001@,0010)   false
        testPath = new TagPath();
        tag = new TagPublic( "001@","0010");
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));
    }

    @Test
    public void testHexDigitWildcard2() {
        // (xXx0,XXXX)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic( "xXx0","XXXX");
        tagPath.addTag( tag);

        // (0010,001a) true
        TagPath testPath = new TagPath();
        tag = new TagPublic( 0x0010001a);
        testPath.addTag( tag);
        assertTrue( tagPath.isMatch( testPath));

        // (x01a,001a)  false
        testPath = new TagPath();
        tag = new TagPublic( "x01a","001a");
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));

        // (1110,4321)   true
        testPath = new TagPath();
        tag = new TagPublic( "1110","4321");
        testPath.addTag( tag);
        assertTrue( tagPath.isMatch( testPath));

        // (1110,432@)   false
        testPath = new TagPath();
        tag = new TagPublic( "1110@","432@");
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));
    }

    @Test
    public void testEvenDigitWildcard() {
        // (001@,0010)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic( "001@","0010");
        tagPath.addTag( tag);

        // (0010,0010)  true
        TagPath testPath = new TagPath();
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue( tagPath.isMatch( testPath));

        // (001b,0010)  false
        testPath = new TagPath();
        tag = new TagPublic( 0x001b0010);
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));
    }

    @Test
    public void testOddDigitWildcard() {
        // (001#,0010)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic( "001#","0010");
        tagPath.addTag( tag);

        // (0010,0010)  false
        TagPath testPath = new TagPath();
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));

        // (001b,0010)  true
        testPath = new TagPath();
        tag = new TagPublic( 0x001b0010);
        testPath.addTag( tag);
        assertTrue( tagPath.isMatch( testPath));
    }

    @Test
    public void testSimplePrivateTag() {
        // (001B,{A private tag.}1f)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPrivate( "001B", "A private tag.", "001f");
        tagPath.addTag( tag);

        // (001B,{A private tag.}1f)   true
        TagPath testPath = new TagPath();
        tag = new TagPrivate( "001B", "A private tag.", "001f");
        testPath.addTag( tag);
        assertTrue( tagPath.isMatch( testPath));
    }

    @Test
    public void testTopLevelSequenceItem() {
        // (0008,1024)[0]
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic( 0x00081024);
        Tag tagseq = new TagSequence( tag, "0");
        tagPath.addTag( tagseq);

        // (0008,1024)[0]   true
        TagPath testPath = new TagPath();
        tag = new TagPublic( 0x00081024);
        tagseq = new TagSequence( tag, "0");
        testPath.addTag( tagseq);
        assertTrue( tagPath.isMatch( testPath));

        // (0008,1024)   false
        testPath = new TagPath();
        tag = new TagPublic( 0x00081024);
        testPath.addTag( tag);
        assertFalse( tagPath.isMatch( testPath));

        // (0008,1024)[1]   false
        testPath = new TagPath();
        tag = new TagPublic( 0x00081024);
        tagseq = new TagSequence( tag, "1");
        testPath.addTag( tagseq);
        assertFalse( tagPath.isMatch( testPath));
    }

    @Test
    public void testTopLevelSequenceItemWildcard() {
        // (0008,1024)[%]
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic(0x00081024);
        Tag tagseq = new TagSequence(tag, "%");
        tagPath.addTag(tagseq);

        // (0008,1024)[0]   false
        TagPath testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, "0");
        testPath.addTag(tagseq);
        assertTrue(tagPath.isMatch(testPath));

        // (0008,1024)[%]   false
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, "%");
        testPath.addTag(tagseq);
        assertFalse(tagPath.isMatch( testPath));
    }

    @Test
    public void testTagInSpecificSeqItem() {
        // (0008,1024)[1]/(0010,0010)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic(0x00081024);
        Tag tagseq = new TagSequence(tag, "1");
        tagPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        tagPath.addTag( tag);

        // (0008,1024)[1]/(0010,0010)    true
        TagPath testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, "1");
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)[0]/(0010,0010)    false
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, "0");
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertFalse(tagPath.isMatch( testPath));
    }

    @Test
    public void testTagInNestedSpecificSeqItem() {
        // (0008,1024)[1]/(2222,1111)[0]/(0010,0010)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic(0x00081024);
        Tag tagseq = new TagSequence(tag, "1");
        tagPath.addTag(tagseq);
        tag = new TagPublic(0x22221111);
        tagseq = new TagSequence(tag, "0");
        tagPath.addTag(tagseq);
        tag = new TagPublic(0x00100010);
        tagPath.addTag(tag);

        // (0008,1024)[1]/(2222,1111)[0]/(0010,0010)   true
        TagPath testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, "1");
        testPath.addTag(tagseq);
        tag = new TagPublic(0x22221111);
        tagseq = new TagSequence(tag, "0");
        testPath.addTag(tagseq);
        tag = new TagPublic(0x00100010);
        testPath.addTag(tag);
        assertTrue(tagPath.isMatch(testPath));
    }

    @Test
    public void testNestedSequenceMissingItemNumbers() {
        // (0008,1024)/(00a0,0010)/(0010,0010)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPublic(0x00081024);
        Tag tagseq = new TagSequence(tag, null);
        tagPath.addTag(tagseq);
        tag = new TagPublic( 0x00a00010);
        tagseq = new TagSequence(tag, null);
        tagPath.addTag(tagseq);
        tag = new TagPublic(0x00100010);
        tagPath.addTag(tag);

        // (0008,1024)[1]/(2222,1111)[0]/(0010,0010)   true
        TagPath testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, "1");
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00a00010);
        tagseq = new TagSequence(tag, "0");
        testPath.addTag(tagseq);
        tag = new TagPublic(0x00100010);
        testPath.addTag(tag);
        assertTrue(tagPath.isMatch(testPath));
    }

    @Test
    public void testTagInSpecificPvtSeqItem() {
        // (0013,{CTP}33)[0]/(0010,0010)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPrivate( "0013","CTP", "0033");
        Tag tagseq = new TagSequence(tag, "0");
        tagPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        tagPath.addTag( tag);

        // (0013,{CTP}33)[0]/(0010,0010)   true
        TagPath testPath = new TagPath();
        tag = new TagPrivate( "0013","CTP", "0033");
        tagseq = new TagSequence(tag, "0");
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));
    }

    @Test
    public void testPvtTagInSpecificPvtSeqItem(){
        // (0013,{CTP}33)[0]/(0013,{ C.T P. 1}10)
        TagPath tagPath = new TagPath();
        Tag tag = new TagPrivate( "0013","CTP", "0033");
        Tag tagseq = new TagSequence(tag, "0");
        tagPath.addTag(tagseq);
        tag = new TagPrivate( "0013"," C.T P. 1", "0010");
        tagPath.addTag( tag);

        // (0013,{CTP}33)[0]/(0013,{ C.T P. 1}10)   true
        TagPath testPath = new TagPath();
        tag = new TagPrivate( "0013","CTP", "0033");
        tagseq = new TagSequence(tag, "0");
        testPath.addTag(tagseq);
        tag = new TagPrivate( "0013"," C.T P. 1", "0010");
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));
    }

    @Test
    public void testSeqWildcardAnyAtStart() {
        // * / (0010,0010)
        TagPath tagPath = new TagPath();
        Tag tag = new TagSequenceWildcard( "*");
        tagPath.addTag( tag);
        tag = new TagPublic( 0x00100010);
        tagPath.addTag( tag);

        // (0010,0010)    true
        TagPath testPath = new TagPath();
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)[1]/(0010,0010)    true
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        Tag tagseq = new TagSequence(tag, "1");
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)/(0010,0010)    true
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, null);
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)/(0010,0010)/(0008,0100)    false
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, null);
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        tagseq = new TagSequence(tag, null);
        testPath.addTag( tagseq);
        tag = new TagPublic( 0x00080100);
        testPath.addTag( tag);
        assertFalse(tagPath.isMatch( testPath));

        // (0013,{CTP}13)[1]/(0010,0010)    true
        testPath = new TagPath();
        tag = new TagSequence( new TagPrivate( 0x00130013, "CTP"), "1");
        testPath.addTag( tag);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

    }

    @Test
    public void testSeqWildcardAnyAtStartAndEnd() {
        // * / (0010,0010) / *
        TagPath tagPath = new TagPath();
        Tag tag = new TagSequenceWildcard( "*");
        tagPath.addTag( tag);
        tag = new TagSequence( new TagPublic( 0x00100010), null);
        tagPath.addTag( tag);
        tag = new TagSequenceWildcard( "*");
        tagPath.addTag( tag);
        String regex = tagPath.getRegex();

        // (0010,0010)    true
        TagPath testPath = new TagPath();
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)[1]/(0010,0010)    true
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        Tag tagseq = new TagSequence(tag, "1");
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)/(0010,0010)    true
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, null);
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)/(0010,0010)/(0008,0100)
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, null);
        testPath.addTag(tagseq);
        tag = new TagPublic( 0x00100010);
        tagseq = new TagSequence(tag, null);
        testPath.addTag( tagseq);
        tag = new TagPublic( 0x00080100);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));

        // (0008,1024)/(0010,0010)[1]/(0008,0100)
        testPath = new TagPath();
        tag = new TagPublic(0x00081024);
        tagseq = new TagSequence(tag, null);
        testPath.addTag(tagseq);
        tag = new TagSequence( new TagPublic( 0x00100010), 1);
        tagseq = new TagSequence(tag, null);
        testPath.addTag( tagseq);
        tag = new TagPublic( 0x00080100);
        testPath.addTag( tag);
        assertTrue(tagPath.isMatch( testPath));
    }

    @Test
    public void testSeqWildcardAnyAtStartAndPrivateTags() {
        // * / (0013,{CTP}10)
        TagPath tagPath = new TagPath();
        Tag tag = new TagSequenceWildcard("*");
        tagPath.addTag(tag);
        tag = new TagPrivate(0x00100010, "CTP");
        tagPath.addTag(tag);
        String regex = tagPath.getRegex();

        // (0013,{CTP}10)    true
        TagPath testPath = new TagPath();
        tag = new TagPrivate(0x00100010, "CTP");
        testPath.addTag(tag);
        assertTrue(tagPath.isMatch(testPath));

        // (0008,0124) / (0013,{CTP}10)    true
        testPath = new TagPath();
        tag = new TagPublic(0x00080124);
        testPath.addTag(tag);
        tag = new TagPrivate(0x00100010, "CTP");
        testPath.addTag(tag);
        assertTrue(tagPath.isMatch(testPath));

    }





        private static final String SEQ_TAG_WILDCARD_ANY_AT_MIDDLE = "(0008,1024)[%] / * / (0010,0010)\n";
    private static final String SEQ_TAG_WILDCARD_ANY_AT_END = "(0008,1024)[%] / (0010,0010) / *\n";
    private static final String SEQ_TAG_WILDCARD_ONE_AT_START = "? / (0010,0010)\n";
    private static final String SEQ_TAG_WILDCARD_ONE_AT_MIDDLE = "(0008,1024)[%] / ? / (0010,0010)\n";
    private static final String SEQ_TAG_WILDCARD_ONE_AT_END = "(0008,1024)[%] / (0010,0010) / ?\n";

}
