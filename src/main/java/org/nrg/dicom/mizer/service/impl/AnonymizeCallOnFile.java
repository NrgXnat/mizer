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
import org.nrg.dicom.mizer.objects.DicomObjectFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.transaction.operations.CallOnFile;

import java.io.*;
import java.text.MessageFormat;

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
    final boolean  record;
    final Long     scriptId;
    final Mizer    mizer;
    final MizerContext mizerContext;

    AnonymizeCallOnFile(final File dicomFile, final boolean record, final Long scriptId, final Mizer mizer, final MizerContext mizerContext) throws MizerException {
        this.dicomFile = dicomFile;
        this.record = record;
        this.mizer = mizer;
        this.mizerContext = mizerContext;

        final long contextScriptId = mizerContext.getScriptId();
        if (scriptId == 0 && contextScriptId != 0) {
            this.scriptId = contextScriptId;
        } else if (scriptId != 0 && contextScriptId != 0 && scriptId != contextScriptId) {
            throw new MizerException(MessageFormat.format("Multiple values specified for script ID, parameter passed as {0}, script context passed as {1}", scriptId, contextScriptId));
        } else {
            this.scriptId = scriptId;
        }
    }

    // The dicom data is read from the given file, but the unchanged pixel data and
    // changed headers are written to a temporary file in the system's temp directory under
    // in the "anon_backup" directory. The given file is replaced with the
    // temporary file if the anonymization process is successful. The "anon_backup" directory
    // is left in place.
    @Override
    public Void call() throws Exception {

        try (final FileInputStream file = new FileInputStream(dicomFile);
             final BufferedInputStream buffer = new BufferedInputStream(file);
             final DicomInputStream dicom = new DicomInputStream(buffer);
             final FileOutputStream output = new FileOutputStream(this.getFile().getAbsolutePath());
             final DicomOutputStream dicomOutput = new DicomOutputStream(output)) {

            dicomOutput.setAutoFinish(false);

            final StopTagInputHandler handler = getStopTagInputHandler(0x7FE00010 - 1);
            if (null != handler) {
                dicom.setHandler(handler);
            }

            final DicomObjectI anonymized = mizer.anonymize(DicomObjectFactory.newInstance(dicom.readDicomObject()), mizerContext, scriptId);
            final DicomObject internal = anonymized.getDcm4che2Object();

            final String tsuid = internal.getString(Tag.TransferSyntaxUID, UID.ImplicitVRLittleEndian);
            if (internal.contains(Tag.FileMetaInformationVersion)) {
                dicomOutput.writeFileMetaInformation(internal);
            } else {
                final DicomObject fileMetaInformation = new BasicDicomObject();
                fileMetaInformation.initFileMetaInformation(internal.getString(Tag.SOPClassUID), internal.getString(Tag.SOPInstanceUID), tsuid);
                dicomOutput.writeFileMetaInformation(fileMetaInformation);
            }
            dicomOutput.writeDataset(internal, tsuid);
            buffer.reset();
            ByteStreams.copy(buffer, output);
        } catch (DicomCodingException e) {
            throw new IOException(e);
        }
        return null;
    }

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

