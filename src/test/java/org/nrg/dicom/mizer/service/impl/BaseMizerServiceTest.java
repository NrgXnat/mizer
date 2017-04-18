package org.nrg.dicom.mizer.service.impl;

import org.apache.commons.io.FileUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectFactory;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.MizerService;
import org.nrg.dicom.mizer.service.MizerServiceConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Collection;

import static org.junit.Assert.*;

/**
 * Created by davidmaffitt on 4/10/17.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = MizerServiceConfig.class)
public class BaseMizerServiceTest {

//    private final String filePath = "dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz";
    private final String filePath = "dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm";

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
            File f = applicationContext.getResource( filePath).getFile();
            File anonTestFile = new File( "/tmp/anonTestFile");
            FileUtils.copyFile( f, anonTestFile);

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
            File f = applicationContext.getResource( filePath).getFile();
            File anonTestFile = new File( "/tmp/anonTestFile");
            FileUtils.copyFile( f, anonTestFile);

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

    private static final String S_USE_VAR = "(0008,103e) := studyDescription\nstudyDescription := project\n";

    private static final String S_INIT_VAR = "studyDescription := \"var init\"\n";

}