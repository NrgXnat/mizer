package org.nrg.dicom.mizer.service.impl;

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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
    public Set<Integer> getScriptTags(final List<MizerContext> contexts) throws MizerException {
        return new HashSet<Integer>() {{
            for (final MizerContext context : contexts) {
                addAll(getScriptTags(context));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(MizerContext context) throws MizerException {
        return findMizer(context).getScriptTags(context);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final List<MizerContext> contexts) throws MizerException {
        return new HashSet<String>() {{
            for (final MizerContext context : contexts) {
                addAll(getReferencedVariables(context));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final MizerContext context) throws MizerException {
        return findMizer(context).getReferencedVariables(context);
    }

    @Override
    public void anonymize(DicomObjectI dobj, MizerContext context) throws MizerException {
        Mizer mizer = findMizer( context);

        if( mizer != null) {
            mizer.anonymize( dobj, context);
        }
        else {
            String msg = MessageFormat.format("Failed to find Mizer to anonymize dicom object in context {0}", context);
            throw new MizerException( msg);
        }
    }

    @Override
    public void anonymize(DicomObjectI dobj, List<MizerContext> contexts) throws MizerException {
        for (final MizerContext context : contexts) {
            anonymize(dobj, context);
        }
    }

    @Override
    public void anonymize(DicomObjectI dobj, Properties anonContext) throws MizerException {
        MizerContext context = new MizerContextBase();
        context.add( anonContext);
        anonymize( dobj, context);
    }

    @Override
    public void anonymize(DicomObjectI dobj, Properties anonContext, String script) throws MizerException {
        MizerContextWithScript mctx = new MizerContextWithScript();
        mctx.setScript( script);
        mctx.add( anonContext);
        anonymize( dobj, mctx);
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

    /**
     * Anonymize the DICOM File, rollback if error occurs.
     *
     * This is the lowest level function of this type.  Others are convenience methods that call this one.
     *
     * @param dicomFile The given dicom file on the filesystem
     * @param record    Boolean indicating if this edit be recorded in the DICOM header.
     * @param scriptId  Unique identifier of the script in the database. Only necessary if the "record" flag is true.
     * @param context   {@link MizerContext} additional context.
     * @throws MizerException When an error occurs evaluating the script.
     */
    // The dicom data is read from the given file, but the unchanged pixel data and
    // changed headers are written to a temporary file in the system's temp directory under
    // in the "anon_backup" directory. The given file is replaced with the
    // temporary file if the anonymization process is successful. The "anon_backup" directory
    // is left in place.
    public void anonymize(File dicomFile, boolean record, long scriptId, MizerContext context) throws MizerException {

        try {
            Mizer mizer = findMizer( context);

            AnonymizeCallOnFile acof = new AnonymizeCallOnFile(dicomFile, record, scriptId, mizer, context);
            File tmpdir = new File(System.getProperty("java.io.tmpdir"), "anon_backup");
            WorkOnCopyOp anonymizeOp = new WorkOnCopyOp(dicomFile, tmpdir, acof);
            Run.runTransaction(anonymizeOp);
        } catch (RollbackException | TransactionException e) {
            throw new MizerException( e);
        }
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, boolean record, long scriptId, List<String> script) throws MizerException {

        MizerContextWithScript mizerContext= new MizerContextWithScript();
        mizerContext.setElement("project", project);
        mizerContext.setElement("subject", subject);
        mizerContext.setElement("session", session);
        mizerContext.setScript( script);

        Mizer mizer = findMizer( mizerContext);
        anonymize( dicomFile, record, scriptId, mizerContext);
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, boolean record, long scriptId, InputStream scriptStream) throws MizerException {
        MizerContextWithScript mizerContext= new MizerContextWithScript();
        mizerContext.setElement("project", project);
        mizerContext.setElement("subject", subject);
        mizerContext.setElement("session", session);
        mizerContext.setScript( scriptStream);

        Mizer mizer = findMizer( mizerContext);
        anonymize( dicomFile, record, scriptId, mizerContext);
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, boolean record, long scriptId, String scriptString) throws MizerException {
        MizerContextWithScript mizerContext= new MizerContextWithScript();
        mizerContext.setElement("project", project);
        mizerContext.setElement("subject", subject);
        mizerContext.setElement("session", session);
        mizerContext.setScript( scriptString);

        Mizer mizer = findMizer( mizerContext);
        anonymize( dicomFile, record, scriptId, mizerContext);
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, InputStream script) throws MizerException {
        anonymize( dicomFile, project, subject, session, false, 0l, script);
    }

    @Override
    public void anonymize(File dicomFile, String project, String subject, String session, List<String> script) throws MizerException {
        anonymize( dicomFile, project, subject, session, false, 0l, script);
    }

    @Override
    public void anonymize(File dicomFile, List<MizerContext> contexts) throws MizerException {
        for( MizerContext context: contexts) {
            anonymize(dicomFile, false, 0l, context);
        }
    }

    /**
     * Find the first mizer that understands the anonymization context or throw error if none found.
     *
     * @param context {@link MizerContext}
     * @return the first mizer that understands the context or null if none found.
     * @throws MizerException if there are no matching Mizers.
     */
    protected Mizer findMizer( MizerContext context) throws MizerException {
        for( Mizer m: mizers) {
            if( m.understands( context)) {
                return m;
            }
        }
        if (context instanceof MizerContextWithScript) {
            final Matcher matcher = INVALID_VERSION_FORMAT.matcher(((MizerContextWithScript) context).getScriptAsString());
            if (matcher.find()) {
                throw new MizerException(String.format(INVALID_VERSION_MESSAGE, matcher.group("expression")));
            }
        }
        throw new MizerException("The Mizer service failed to find a Mizer implementation that knows how to handle your script");
    }

    private static final Pattern INVALID_VERSION_FORMAT = Pattern.compile("^.*(?<expression>version\\s*[:]?=\\s*\"[\\d.]+\").*$", Pattern.MULTILINE);
    private static final String INVALID_VERSION_MESSAGE = "The Mizer service failed to find a Mizer implementation that knows how to handle your"
                                                          + "script, but also found what appears to be a malformed version declaration. The "
                                                          + "version declaration should be use the format 'version \"X.Y\"', where X.Y is a valid "
                                                          + "version such as \"6.1\". The statement in your script is: %s";
}
