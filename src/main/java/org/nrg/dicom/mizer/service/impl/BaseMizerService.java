package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.dicomedit.AnonException;
import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectFactory;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerException;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.MizerService;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.transaction.RollbackException;
import org.nrg.transaction.Run;
import org.nrg.transaction.TransactionException;
import org.nrg.transaction.operations.WorkOnCopyOp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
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

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final List<DEScript> scripts) throws MizerException {
        return new HashSet<Integer>() {{
            for (final DEScript script : scripts) {
                addAll(getScriptTags(script));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final DEScript script) throws MizerException {
        return findMizer(script).getScriptTags(script);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final List<DEScript> scripts) throws MizerException {
        return new HashSet<String>() {{
            for (final DEScript script : scripts) {
                addAll(getReferencedVariables(script));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final DEScript script) throws MizerException {
        return findMizer(script).getReferencedVariables(script);
    }

    @Override
    public void anonymize(DicomObjectI dobj, Properties anonContext) throws MizerException {

//        Mizer mizer = findMizer( dobj, anonContext);
//
//        if( mizer != null) {
//            mizer.anonymize( dobj, anonContext);
//        }
//        else {
//            String msg = MessageFormat.format("Failed to find Mizer to anonymize dicom object in context {0}", anonContext);
//            throw new AnonException( msg);
//        }
    }

    @Override
    public void anonymize(DicomObjectI dobj, Properties anonContext, String script) throws MizerException {

        try {
            DEScript deScript = new DEScript(script);
            Mizer mizer = findMizer( anonContext, deScript);

            if( mizer != null) {
                MizerContextWithScript mctx = new MizerContextWithScript();
                mctx.setScript( deScript);
                mctx.add(anonContext);
                mizer.anonymize( dobj, mctx);
            }
            else {
                String msg = MessageFormat.format("Failed to find Mizer to anonymize dicom object in context {0}", anonContext);
                throw new MizerException( msg);
            }
        }
        catch( AnonException e) {
            throw new MizerException(e);
        }
    }

    /**
     * Apply the script to the DICOM header.
     *
     * @param dicomFile The given dicom file on the filesystem
     * @param project   Project name
     * @param subject   Subject name
     * @param session   Session name
     * @param record    Boolean indicating if this edit be recorded in the DICOM header.
     * @param scriptId  Unique identifier of the script in the database. Only necessary if the "record" flag is true.
     * @param script    The anonymization script
     * @throws IOException              When an error occurs reading or writing to a file.
     * @throws IllegalArgumentException When an invalid argument is passed to the anonymizer.
     */
    // The dicom data is read from the given file, but the unchanged pixel data and
    // changed headers are written to a temporary file in the system's temp directory under
    // in the "anon_backup" directory. The given file is replaced with the
    // temporary file if the anonymization process is successful. The "anon_backup" directory
    // is left in place.
    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, boolean record, long scriptId, DEScript script) throws MizerException {

        try {
            Properties anonContext = null;
            Mizer mizer = findMizer( anonContext, script);

            MizerContextWithScript mizerContext= new MizerContextWithScript();
            mizerContext.setElement("project", project);
            mizerContext.setElement("subject", subject);
            mizerContext.setElement("session", session);
            mizerContext.setScript( script);

            AnonymizeCallOnFile acof = new AnonymizeCallOnFile(dicomFile, record, scriptId, mizer, mizerContext);
            File tmpdir = new File(System.getProperty("java.io.tmpdir"), "anon_backup");
            WorkOnCopyOp anonymizeOp = new WorkOnCopyOp(dicomFile, tmpdir, acof);
            Run.runTransaction(anonymizeOp);
        } catch (RollbackException | TransactionException e) {
            throw new MizerException( e);
        }
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, boolean record, long scriptId, InputStream scriptStream) throws MizerException {
        try {
            DEScript script = new DEScript(scriptStream);
            anonymize(dicomFile, project, subject, session, record, scriptId, script);
        }
        catch( AnonException e) {
            throw new MizerException(e);
        }
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, boolean record, long scriptId, String scriptString) throws MizerException {
        try {
            DEScript script = new DEScript(scriptString);
            anonymize(dicomFile, project, subject, session, record, scriptId, script);
        }
        catch( AnonException e) {
            throw new MizerException(e);
        }
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, InputStream script) throws MizerException {
        anonymize( dicomFile, project, subject, session, false, 0l, script);
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, DEScript script) throws MizerException {
        anonymize( dicomFile, project, subject, session, false, 0l, script);
    }

    @Override
    public void anonymize(org.dcm4che2.data.DicomObject dobj, String project, String subject, String session, String scriptString) throws MizerException {
        try {
            DicomObjectI doi = DicomObjectFactory.newInstance(dobj);
            Properties anonContext = new Properties();
            anonContext.put("project", project);
            anonContext.put("subject", subject);
            anonContext.put("session", session);
            anonymize(doi, anonContext, scriptString);
        }
        catch( IOException e) {
            throw new MizerException(e);
        }
    }

    @Override
    public void anonymize(final File dicomFile, final Properties context, final List<DEScript> scripts) throws MizerException {
        final String project = context.getProperty("project");
        final String subject = context.getProperty("subject");
        final String session = context.getProperty("session");
        for (final DEScript script : scripts) {
            anonymize(dicomFile, project, subject, session, script);
        }
    }

    /**
         * Find the first mizer that understands the anonymization context or throw error if none found.
         *
         * @param anonContext
         * @param script
         * @return the first mizer that understands the context or null if none found.
         * @throws MizerException if there are no matching Mizers.
         */
    protected Mizer findMizer( Properties anonContext, DEScript script) throws MizerException {
        for( Mizer m: mizers) {
            if( m.understands( script, anonContext)) {
                return m;
            }
        }
        String msg = "Failed to find matching anon handler.";
        throw new MizerException( msg);
    }

    protected Mizer findMizer( DEScript script) throws MizerException {
        for( Mizer m: mizers) {
            if( m.understands( script)) {
                return m;
            }
        }
        String msg = "Failed to find matching anon handler.";
        throw new MizerException( msg);
    }

}
