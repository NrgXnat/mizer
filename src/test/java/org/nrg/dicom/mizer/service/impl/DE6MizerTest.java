package org.nrg.dicom.mizer.service.impl;

import org.dcm4che2.data.DicomElement;
import org.dcm4che2.data.Tag;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject;
import org.nrg.dicom.mizer.service.MizerException;

import java.io.IOException;
import java.util.Properties;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Created by davidmaffitt on 4/13/17.
 */
@SuppressWarnings("Duplicates")
public class DE6MizerTest extends BaseMizerTest {
    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void mizer6TestVariableUsedBeforeInitialized() throws MizerException {
        try {
            DicomObjectI dobj = new DicomObject( TEST_FILE);
            MizerContextWithScript ctx = new MizerContextWithScript();

            ctx.setElement( "project", "project");

            String scriptString  = "version \"6.0\"\n(0008,103e) := studyDescription\nstudyDescription := project\n";
            ctx.setScript( scriptString);

            thrown.expect(MizerException.class);
            thrown.expectMessage( "Missing value for script-required variable: studyDescription");

            DE6Mizer mizer = new DE6Mizer();
            assertTrue( mizer.understands(ctx));
            DicomObjectI dout = mizer.anonymize(dobj, ctx);
        } catch ( IOException  e) {
            e.printStackTrace();
        }
    }

    @Test
    public void mizer6TestVariableInitializedBeforeUsed() {
        try {
            DicomObjectI dobj = new DicomObject(TEST_FILE);
            MizerContextWithScript ctx = new MizerContextWithScript();

            ctx.setElement( "project", "project");

            String scriptString  = "version \"6.0\"\nstudyDescription := project\n(0008,103e) := studyDescription\n";
            ctx.setScript( scriptString);

            assertEquals( "t1_mpr_1mm_p2_pos50", dobj.getString(0x0008103e));

            DE6Mizer mizer = new DE6Mizer();
            assertTrue( mizer.understands(ctx));
            DicomObjectI dout = mizer.anonymize(dobj, ctx);

            assertEquals( "project", dobj.getString(0x0008103e));

        } catch ( IOException e) {
            fail( "Test setup failed: " + e);
        } catch ( MizerException ae) {
            fail( "Unexpected exception: " + ae);
        }
    }

    @Test
    public void mizer6UpdatesDeidentificationMethodCodeSequence() {
        try {
            final DicomObjectI dicomObject = new DicomObject(TEST_FILE);
            final MizerContextWithScript context = new MizerContextWithScript();

            context.setElement("project", PROJECT);
            context.setElement("subject", SUBJECT);
            context.setElement("session", SESSION);
            context.setScript(SET_STD_ATTRS_DE4);

            final DE4Mizer mizer = new DE4Mizer();
            assertTrue(mizer.understands(context));

            final DicomObjectI                  result        = mizer.anonymize(dicomObject, context, 1L);
            final org.dcm4che2.data.DicomObject dcm4cheObject = result.getDcm4che2Object();
            final DicomElement sequence                       = dcm4cheObject.get(Tag.DeidentificationMethodCodeSequence);

            assertEquals(PROJECT, dicomObject.getString(TAG_PROJECT));
            assertEquals(SUBJECT, dicomObject.getString(TAG_SUBJECT));
            assertEquals(SESSION, dicomObject.getString(TAG_SESSION));
        } catch ( IOException e) {
            fail( "Test setup failed: " + e);
        } catch ( MizerException ae) {
            fail( "Unexpected exception: " + ae);
        }
    }

    @Test
    public void understandsV6script() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            MizerContextWithScript ctx = new MizerContextWithScript();
            ctx.setScript("version \"6.0\"\n- (0008,103e)\n");
            assertTrue( mizer.understands( ctx));
        } catch ( MizerException  ae) {
            fail( "Unexpected exception: " + ae);
        }
    }

    @Test
    public void doesNotUnderstandsV4script() {
        DE6Mizer mizer = new DE6Mizer();

        try {
            MizerContextWithScript ctx = new MizerContextWithScript();
            ctx.setScript("- (0008,103e)\n");
            assertFalse( mizer.understands( ctx));
        } catch ( MizerException  ae) {
            fail( "Unexpected exception: " + ae);
        }
    }

    @Test
    public void doesNotUnderstandsV12script() {
        DE6Mizer mizer = new DE6Mizer();

        try {
            MizerContextWithScript ctx = new MizerContextWithScript();
            ctx.setScript("version \"12.0\"\n- (0008,103e)\n");
            assertFalse( mizer.understands( ctx));
        } catch ( MizerException  ae) {
            fail( "Unexpected exception: " + ae);
        }

    }

    @Test
    public void getReferencedTags() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            MizerContextWithScript ctx = new MizerContextWithScript();
            ctx.setScript("version \"6.0\"\n- (0008,103e)\n(0010,0010) := (0080,1000)");
            Set<Integer> tags = mizer.getScriptTags( ctx);
            assertTrue( tags.size() == 3);
            assertTrue( tags.contains(0x0008103e));
            assertTrue( tags.contains(0x00100010));
            assertTrue( tags.contains(0x00801000));
        } catch ( MizerException ae) {
            fail( "Unexpected exception: " + ae);
        }
    }

    @Test
    public void getReferencedVariablesWhenNone() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            MizerContextWithScript ctx = new MizerContextWithScript();
            ctx.setScript("version \"6.0\"\n- (0008,103e)\n(0010,0010) := (0080,1000)");
            Set<String> referencedVariables = mizer.getReferencedVariables(ctx);
            assertTrue( referencedVariables.size() == 0);
        } catch ( MizerException e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void getReferencedVariables() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            MizerContextWithScript ctx = new MizerContextWithScript();
            ctx.setScript("version \"6.0\"\n- (0008,103e)\n(0010,0010) := (0080,1000)\n(0010,0020) := project\nnewvar := (0020,000d)");
            Set<String> referencedVariables = mizer.getReferencedVariables(ctx);
            assertTrue( referencedVariables.size() == 2);
            assertTrue( referencedVariables.contains("project"));
            assertTrue( referencedVariables.contains("newvar"));
        } catch ( MizerException e) {
            fail( "Unexpected exception: " + e);
        }
    }

}
