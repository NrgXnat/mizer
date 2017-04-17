package org.nrg.dicom.mizer.service.impl;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.DEScript;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.junit.Assert.assertFalse;

/**
 * Created by davidmaffitt on 4/13/17.
 */
public class DE4MizerTest {
    private static final String S_USE_VAR = "(0008,103e) := studyDescription\nstudyDescription := project\n";

    private static final String S_INIT_VAR = "studyDescription := \"var init\"\n";

    private final String filePath = "dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz";

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void mizer4TestVariableUsedBeforeInitialized() throws AnonException {
        try {
            File f = new File( this.getClass().getClassLoader().getResource( filePath).toURI());
            DicomObjectI dobj = new DicomObject( f);
            Properties anonContext = new Properties();
            anonContext.put( "project", "project");
            DEScript script  = new DEScript("(0008,103e) := studyDescription\nstudyDescription := subject\n");

            thrown.expect(AnonException.class);
            thrown.expectMessage( "Missing value for script-required variable: subject");

            DE4Mizer mizer = new DE4Mizer();
            assertTrue( mizer.understands(script));
            DicomObjectI dout = mizer.anonymize(dobj, anonContext);
        } catch ( URISyntaxException | IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void mizer4TestVariableInitializedBeforeUsed() {
        try {
            File f = new File( this.getClass().getClassLoader().getResource( filePath).toURI());
            DicomObjectI dobj = new DicomObject( f);
            Properties anonContext = new Properties();
            anonContext.put( "project", "project");
            DEScript script  = new DEScript("studyDescription := project\n(0008,103e) := studyDescription\n");

            assertEquals( "t1_mpr_1mm_p2_pos50", dobj.getString(0x0008103e));

            DE4Mizer mizer = new DE4Mizer();
            assertTrue( mizer.understands( script));
            DicomObjectI dout = mizer.anonymize(dobj, anonContext);

            assertEquals( "project", dobj.getString(0x0008103e));

        } catch ( URISyntaxException | IOException e) {
            fail( "Test setup failed: " + e);
        } catch ( AnonException ae) {
            fail( "Unexpected excepttion: " + ae);
        }
    }

    @Test
    public void understandsV4script() {
        DE4Mizer mizer = new DE4Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script  = new DEScript("- (0008,103e)\n");
            assertTrue( mizer.understands( script, anonContext));
        } catch ( AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }

    }

    @Test
    public void doesNotUnderstandsV6script() {
        DE4Mizer mizer = new DE4Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script  = new DEScript("version \"6.0\"\n- (0008,103e)\n");
            assertFalse( mizer.understands( script, anonContext));
        } catch ( AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }

    }

    @Test
    public void doesNotUnderstandsV12script() {
        DE4Mizer mizer = new DE4Mizer();
        Properties anonContext = new Properties();

        try {
            DEScript script  = new DEScript("version \"12.0\"\n- (0008,103e)\n");
            assertFalse( mizer.understands( script, anonContext));
        } catch ( AnonException ae) {
            fail( "Unexpected exception: " + ae);
        }
    }

}