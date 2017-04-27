package org.nrg.dicom.mizer.service.impl;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.nrg.dicom.dicomedit.AnonException;
import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerException;
import org.nrg.test.workers.resources.ResourceManager;

import java.io.File;
import java.io.IOException;
import java.util.Properties;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Created by davidmaffitt on 4/13/17.
 */
public class DE6MizerTest {
    private static final String S_USE_VAR = "(0008,103e) := studyDescription\nstudyDescription := project\n";

    private static final String S_INIT_VAR = "studyDescription := \"var init\"\n";

    private final File TEST_FILE = ResourceManager.getInstance().getTestResourceFile("dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm");

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void mizer6TestVariableUsedBeforeInitialized() throws MizerException {
        try {
            DicomObjectI dobj = new DicomObject( TEST_FILE);
            MizerContextWithScript ctx = new MizerContextWithScript();

            ctx.setElement( "project", "project");

            String scriptString  = "version \"6.0\"\n(0008,103e) := studyDescription\nstudyDescription := project\n";
            DEScript script = new DEScript(scriptString);
            ctx.setScript( script);

            thrown.expect(MizerException.class);
            thrown.expectMessage( "Missing value for script-required variable: studyDescription");

            DE6Mizer mizer = new DE6Mizer();
            assertTrue( mizer.understands(script));
            DicomObjectI dout = mizer.anonymize(dobj, ctx);
        } catch ( IOException | AnonException e) {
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
            DEScript script = new DEScript(scriptString);
            ctx.setScript( script);

            assertEquals( "t1_mpr_1mm_p2_pos50", dobj.getString(0x0008103e));

            DE6Mizer mizer = new DE6Mizer();
            assertTrue( mizer.understands(script));
            DicomObjectI dout = mizer.anonymize(dobj, ctx);

            assertEquals( "project", dobj.getString(0x0008103e));

        } catch ( IOException | AnonException e) {
            fail( "Test setup failed: " + e);
        } catch ( MizerException ae) {
            fail( "Unexpected excepttion: " + ae);
        }
    }

    @Test
    public void understandsV6script() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script = new DEScript("version \"6.0\"\n- (0008,103e)\n");
            assertTrue( mizer.understands( script, anonContext));
        } catch ( MizerException | AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }

    }

    @Test
    public void doesNotUnderstandsV4script() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script = new DEScript("- (0008,103e)\n");
            assertFalse( mizer.understands( script, anonContext));
        } catch ( MizerException | AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }

    }

    @Test
    public void doesNotUnderstandsV12script() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script = new DEScript("version \"12.0\"\n- (0008,103e)\n");
            assertFalse( mizer.understands( script, anonContext));
        } catch ( MizerException | AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }

    }

    @Test
    public void getReferencedTags() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script  = new DEScript("version \"6.0\"\n- (0008,103e)\n(0010,0010) := (0080,1000)");
            Set<Integer> tags = mizer.getScriptTags( script);
            assertTrue( tags.size() == 3);
            assertTrue( tags.contains(0x0008103e));
            assertTrue( tags.contains(0x00100010));
            assertTrue( tags.contains(0x00801000));
        } catch ( AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }
    }

    @Test
    public void getReferencedVariablesWhenNone() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script  = new DEScript("version \"6.0\"\n- (0008,103e)\n(0010,0010) := (0080,1000)");
            Set<String> referencedVariables = mizer.getReferencedVariables(script);
            assertTrue( referencedVariables.size() == 0);
        } catch ( MizerException | AnonException e) {
            fail( "Unexpected exception: " + e);
        }
    }

    @Test
    public void getReferencedVariables() {
        DE6Mizer mizer = new DE6Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script  = new DEScript("version \"6.0\"\n- (0008,103e)\n(0010,0010) := (0080,1000)\n(0010,0020) := project\nnewvar := (0020,000d)");
            Set<String> referencedVariables = mizer.getReferencedVariables(script);
            assertTrue( referencedVariables.size() == 2);
            assertTrue( referencedVariables.contains("project"));
            assertTrue( referencedVariables.contains("newvar"));
        } catch ( MizerException | AnonException e) {
            fail( "Unexpected exception: " + e);
        }
    }

}
