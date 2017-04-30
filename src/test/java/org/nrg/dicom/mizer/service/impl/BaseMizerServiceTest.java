package org.nrg.dicom.mizer.service.impl;

import org.apache.commons.io.FileUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectFactory;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerService;
import org.nrg.dicom.mizer.service.MizerServiceConfig;
import org.nrg.test.workers.resources.ResourceManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Created by davidmaffitt on 4/10/17.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = MizerServiceConfig.class)
public class BaseMizerServiceTest {

    private final File TEST_FILE = ResourceManager.getInstance().getTestResourceFile("dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm");

    @Autowired
    private MizerService service;

    @Autowired
    ApplicationContext applicationContext;

    @Test
    public void createService() {
        assertNotNull( service);
    }

    @Test
    public void serviceHasMultipleHandlers() {
        Collection<Mizer> mizers = service.getMizers();
        assertEquals( 2, mizers.size());
    }

    @Test
    @Ignore
    public void mizersAreInDescendingMaxVersionOrder() {

    }

    @Test
    public void anonOnCopyTestv4() {
        String project = "my_project";
        String subject = "my_subject";
        String session = "my_session";
        boolean record = false;
        long scriptId = 0l;

        String script = "- (0008,103e)\n";

        try (InputStream is = new ByteArrayInputStream(script.getBytes("UTF-8"))) {
            File anonTestFile = new File( "/tmp/anonTestFile");
            FileUtils.copyFile(TEST_FILE, anonTestFile);

            DicomObjectI pre_dobj = DicomObjectFactory.newInstance( anonTestFile);
            assertTrue( pre_dobj.contains( 0x0008103e));

            service.anonymize(anonTestFile, project, subject, session, record, scriptId, is);

            DicomObjectI post_dobj = DicomObjectFactory.newInstance( anonTestFile);
            assertFalse( post_dobj.contains( 0x0008103e));
        }
        catch( Exception e) {
            fail("Unexpected exception " + e);
        }
    }

    @Test
    public void anonOnCopyTestv6() {
        String project = "my_project";
        String subject = "my_subject";
        String session = "my_session";
        boolean record = false;
        long scriptId = 0l;

        String script = "version \"6.0\"\n- (0008,103e)\n";

        try (InputStream is = new ByteArrayInputStream(script.getBytes("UTF-8"))) {
            File anonTestFile = new File( "/tmp/anonTestFile");
            FileUtils.copyFile(TEST_FILE, anonTestFile);

            DicomObjectI pre_dobj = DicomObjectFactory.newInstance( anonTestFile);
            assertTrue( pre_dobj.contains( 0x0008103e));

            service.anonymize(anonTestFile, project, subject, session, record, scriptId, is);

            DicomObjectI post_dobj = DicomObjectFactory.newInstance( anonTestFile);
            assertFalse( post_dobj.contains( 0x0008103e));

        }
        catch( Exception e) {
            fail("Unexpected exception " + e);
        }
    }


    @Test
    public void multiContextAnonTestHappyPath() {
        try {
            MizerContextWithScript siteContext = new MizerContextWithScript();
            siteContext.setScript("(0010,0030) := \"DE4 site script\"\n");
            MizerContextWithScript projectContext = new MizerContextWithScript();
            projectContext.setScript("version \"6.0\"\n(0010,0040) := \"DE6 project script\"\n");

            File anonTestFile = new File( "/tmp/anonTestFile");
            FileUtils.copyFile(TEST_FILE, anonTestFile);

            DicomObjectI pre_dobj = DicomObjectFactory.newInstance( anonTestFile);
            assertTrue( "19751231".equals(pre_dobj.getString( 0x00100030)));
            assertTrue( "F".equals(pre_dobj.getString( 0x00100040)));

            service.anonymize(anonTestFile, new ArrayList<MizerContext>(Arrays.asList( siteContext, projectContext)));

            DicomObjectI post_dobj = DicomObjectFactory.newInstance( anonTestFile);
            assertTrue( "DE4 site script".equals(post_dobj.getString( 0x00100030)));
            assertTrue( "DE6 project script".equals(post_dobj.getString( 0x00100040)));

        }
        catch( Exception e) {
            fail("Unexpected exception " + e);
        }
    }

    @Test
    @Ignore
    public void rollbackOn2ndStepErrorTest() {
        File anonTestFile = new File( "/tmp/anonTestFile");
        DicomObjectI post_dobj;
        try {
            MizerContextWithScript siteContext = new MizerContextWithScript();
            siteContext.setScript("(0010,0030) := \"DE4 site script\"\n");
            MizerContextWithScript projectContext = new MizerContextWithScript();
            //syntax error to induce anon error
            projectContext.setScript("version \"6.0\"\n(0010,00gg) := \"DE6 project script\"\n");

            FileUtils.copyFile(TEST_FILE, anonTestFile);

            DicomObjectI pre_dobj = DicomObjectFactory.newInstance( anonTestFile);
            assertTrue( "19751231".equals(pre_dobj.getString( 0x00100030)));
            assertTrue( "F".equals(pre_dobj.getString( 0x00100040)));

            service.anonymize(anonTestFile, new ArrayList<MizerContext>(Arrays.asList( siteContext, projectContext)));

            fail("servicce.anonymize should have thrown an error.");
        }
        catch( Exception e) {
            try {
                post_dobj = DicomObjectFactory.newInstance(anonTestFile);
                assertTrue( "19751231".equals(post_dobj.getString( 0x00100030)));
                assertTrue( "F".equals(post_dobj.getString( 0x00100040)));
            }
            catch( IOException ioe) {
                fail("Unexpected excpetion: " + ioe);
            }
        }
    }

    private static final String S_USE_VAR = "(0008,103e) := studyDescription\nstudyDescription := project\n";

    private static final String S_INIT_VAR = "studyDescription := \"var init\"\n";

}
