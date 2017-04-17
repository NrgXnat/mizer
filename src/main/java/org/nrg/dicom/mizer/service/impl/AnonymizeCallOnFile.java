package org.nrg.dicom.mizer.service.impl;

import com.google.common.io.ByteStreams;
import org.dcm4che2.data.BasicDicomObject;
import org.dcm4che2.data.DicomObject;
import org.dcm4che2.data.Tag;
import org.dcm4che2.data.UID;
import org.dcm4che2.io.DicomCodingException;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che2.io.DicomOutputStream;
import org.dcm4che2.io.StopTagInputHandler;
import org.nrg.dcm.edit.ScriptApplicator;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.transaction.operations.CallOnFile;

import java.io.*;
import java.util.Properties;

/**
 * Apply the given script to the given dicom file on the filesystem.
 * From a PHI point-of-view all exceptions throws by this function
 * should be considered fatal.
 *
 * The dicom data is read from the given file, but the unchanged pixel data and
 * changed headers are written to a temporary file. The given file is replaced with the
 * temporary file if the anonymization process is successful.
 *
 * NOTE: The record and scriptId arguments indicate whether to record the application of this
 * script in the DICOM header and what the ID of the script is. For that reason if "record" is
 * false, the scriptId isn't checked and allowed to be null. If "record" is true, the "scriptId"
 * cannot be null and results in a runtime exception.
 *
 * This is really janky, but Java doesn't have pattern-matching on tuples and wrapping "record" and
 * "scriptId" into an object makes this function more opaque and harder to use.
 **/
public class AnonymizeCallOnFile extends CallOnFile<Void> {
    final File     dicomFile;
    final String   project;
    final String   subject;
    final String   session;
    final boolean  record;
    final Long     scriptId;
    final Mizer    mizer;

    AnonymizeCallOnFile(final File dicomFile, final String project, final String subject, final String session, final boolean record, final Long scriptId, final Mizer mizer) {
        this.dicomFile = dicomFile;
        this.project = project;
        this.subject = subject;
        this.session = session;
        this.record = record;
        this.scriptId = scriptId;
        this.mizer = mizer;
    }

    // The dicom data is read from the given file, but the unchanged pixel data and
    // changed headers are written to a temporary file in the system's temp directory under
    // in the "anon_backup" directory. The given file is replaced with the
    // temporary file if the anonymization process is successful. The "anon_backup" directory
    // is left in place.
    @Override
    public Void call() throws Exception {

        System.out.println("Called on dicom file: " + dicomFile);

//        final ScriptApplicator scriptApplicator = new ScriptApplicator(new BufferedInputStream(script));

        // Give the values in this session to the variables in the script.
//        setVariable(scriptApplicator, "project", project);
//        setVariable(scriptApplicator, "subject", subject);
//        setVariable(scriptApplicator, "session", session);
        Properties anonContext = new Properties();
        anonContext.put("project", project);
        anonContext.put("subject", subject);
        anonContext.put("session", session);

        try (final FileInputStream file = new FileInputStream(dicomFile);
             final BufferedInputStream buffer = new BufferedInputStream(file);
             final DicomInputStream dicom = new DicomInputStream(buffer);
             final FileOutputStream output = new FileOutputStream(this.getFile().getAbsolutePath());
             final DicomOutputStream dos = new DicomOutputStream(output)) {

            final StopTagInputHandler handler = getStopTagInputHandler(0x7FE00010 - 1);
            if (null != handler) {
                dicom.setHandler(handler);
            }

//            final DicomObject dicomObject = getDicomObject(scriptApplicator, dicom);
            DicomObject dicomObject = dicom.readDicomObject();

            DicomObjectI dobj = mizer.anonymize( new org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject( dicomObject), anonContext);
            dos.setAutoFinish(false);
            final String tsuid = dicomObject.getString(Tag.TransferSyntaxUID, UID.ImplicitVRLittleEndian);
            if (dicomObject.contains(Tag.FileMetaInformationVersion)) {
                dos.writeFileMetaInformation(dicomObject);
            } else {
                final DicomObject fmi = new BasicDicomObject();
                fmi.initFileMetaInformation(dicomObject.getString(Tag.SOPClassUID), dicomObject.getString(Tag.SOPInstanceUID), tsuid);
                dos.writeFileMetaInformation(fmi);
            }
            dos.writeDataset(dicomObject, tsuid);
            buffer.reset();
            ByteStreams.copy(buffer, output);
        } catch (DicomCodingException e) {
            throw new IOException(e);
        }
        return null;
    }

//    private DicomObject getDicomObject(final ScriptApplicator scriptApplicator, final DicomInputStream dicom) throws Exception {
//        final DicomObject dicomObject = dicom.readDicomObject();
//        scriptApplicator.apply(dicomFile, dicomObject);
//        if (record) {
//            if (scriptId == null) {
//                throw new IllegalArgumentException("\"record\" is true, but \"scriptId\" is null.");
//            } else {
//                return Anonymize.addRecord(dicomObject, scriptId);
//            }
//        }
//        return dicomObject;
//    }

    private static StopTagInputHandler getStopTagInputHandler(final long stopTag) {
        // Scanning Sequence is the largest internally required tag:
        // > SOP Class UID and all of File Metainformation Header
        final long ssqtag = 0xffffffffL & Tag.ScanningSequence;
        final long atop   = 0xffffffffL & stopTag;
        if (0xffffffffL == atop) {
            return null;
        } else if (atop > ssqtag) {
            return new StopTagInputHandler((int) (atop + 1));
        } else {
            return new StopTagInputHandler(Tag.ScanningSequence + 1);
        }
    }

}

