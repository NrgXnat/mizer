package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.MizerService;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.*;

/**
 * Basic Anonymization Service Provider
 *
 * Uses the first capable handler to process the request. Handlers are presented in descending max version order.
 * For example,
 * Mizer1 supports versions 4.0, Mizer2 supports versions '7.0, 6.0', Mizer3 supports versions 6.0. Search order will be
 * Mizer2, Mizer3, then Mizer1. Order is indeterminant if two handlers have the same max supported version.
 *
 */
@Service
public class BaseMizerService implements MizerService {

    private final List<Mizer> mizers;

    @Autowired
    public BaseMizerService( List<Mizer> mizers) {
        this.mizers = mizers;
        Collections.sort( this.mizers);
    }

    @Override
    public List<Mizer> getMizers() { return mizers;}

    @Override
    public void anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException {
        boolean match = false;
        for( Mizer mizer: mizers) {
            if( mizer.understands( anonContext)) {
                match = true;
                mizer.anonymize( dobj, anonContext);
                break;
            }
        }
        if( !match) {
            String msg = MessageFormat.format("Failed to find Mizer to anonymize dicom object in context {0}", anonContext);
            throw new AnonException( msg);
        }
    }

    @Override
    public void anonymize(DicomObjectI dobj, Properties anonContext, String script) throws AnonException {
        boolean match = false;
        for( Mizer mizer: mizers) {
            if( mizer.understands( script, anonContext)) {
                match = true;
                mizer.anonymize( dobj, anonContext, script);
                break;
            }
        }
        if( !match) {
            String msg = MessageFormat.format("Failed to find Mizer to anonymize dicom object in context {0}", anonContext);
            throw new AnonException( msg);
        }
    }
}
