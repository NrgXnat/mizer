package org.nrg.dicom.mizer.service.impl;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.DEScript;
import org.nrg.test.workers.resources.ResourceManager;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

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
    public void mizer6TestVariableUsedBeforeInitialized() throws AnonException {
        try {
            DicomObjectI dobj = new DicomObject( TEST_FILE);
            Properties anonContext = new Properties();
            anonContext.put( "project", "project");
            String scriptString  = "version \"6.0\"\n(0008,103e) := studyDescription\nstudyDescription := project\n";

            thrown.expect(AnonException.class);
            thrown.expectMessage( "Missing value for script-required variable: studyDescription");

            DE6Mizer mizer = new DE6Mizer();
            DEScript script = new DEScript(scriptString);
            assertTrue( mizer.understands(script));
            DicomObjectI dout = mizer.anonymize(dobj, anonContext);
        } catch ( IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void mizer6TestVariableInitializedBeforeUsed() {
        try {
            DicomObjectI dobj = new DicomObject(TEST_FILE);
            Properties anonContext = new Properties();
            anonContext.put( "project", "project");
            String scriptString  = "version \"6.0\"\nstudyDescription := project\n(0008,103e) := studyDescription\n";

            assertEquals( "t1_mpr_1mm_p2_pos50", dobj.getString(0x0008103e));

            DE6Mizer mizer = new DE6Mizer();
            DEScript script = new DEScript(scriptString);
            assertTrue( mizer.understands(script));
            DicomObjectI dout = mizer.anonymize(dobj, anonContext);

            assertEquals( "project", dobj.getString(0x0008103e));

        } catch ( IOException e) {
            fail( "Test setup failed: " + e);
        } catch ( AnonException ae) {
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
        } catch ( AnonException ae) {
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
        } catch ( AnonException ae) {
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
        } catch ( AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }

    }

}
