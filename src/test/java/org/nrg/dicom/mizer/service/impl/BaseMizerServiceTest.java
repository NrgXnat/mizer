package org.nrg.dicom.mizer.service.impl;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.MizerService;
import org.nrg.dicom.mizer.service.MizerServiceConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Collection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Created by davidmaffitt on 4/10/17.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = MizerServiceConfig.class)
public class BaseMizerServiceTest {

    private final String filePath = "dicom/1.MR.head_DHead.4.1.20061214.091206.156000.1632817982.dcm.gz";

    @Autowired
    private MizerService service;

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


    private static final String S_USE_VAR = "(0008,103e) := studyDescription\nstudyDescription := project\n";

    private static final String S_INIT_VAR = "studyDescription := \"var init\"\n";


}