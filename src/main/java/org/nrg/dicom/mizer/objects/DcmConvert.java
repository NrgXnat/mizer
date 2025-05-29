package org.nrg.dicom.mizer.objects;

import org.dcm4che2.data.DicomObject;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.data.UID;
import org.dcm4che3.io.DicomOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public class DcmConvert {

    public static DicomObject toDcm4che2DicomObject(Attributes attrs) throws Exception {
        String sopClassUID = attrs.getString(Tag.SOPClassUID);
        String sopInstanceUID = attrs.getString(Tag.SOPInstanceUID);

        if (sopClassUID == null) {
            throw new IllegalArgumentException("Missing SOPClassUID");
        }
        if (sopInstanceUID == null) {
            throw new IllegalArgumentException("Missing SOPInstanceUID");
        }

        // Step 1: Serialize dcm4che3 Attributes into byte[]
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DicomOutputStream dos = new DicomOutputStream(baos, UID.ImplicitVRLittleEndian)) {
            dos.writeDataset(attrs.createFileMetaInformation(UID.ImplicitVRLittleEndian), attrs);
        }

        // Step 2: Read back as dcm4che2 DicomObject
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (DicomInputStream dis = new DicomInputStream(bais)) {
            return dis.readDicomObject();
        }
    }

    public static Attributes toDcm4che3Attributes(DicomObject dicomObject) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (org.dcm4che2.io.DicomOutputStream dos = new org.dcm4che2.io.DicomOutputStream(baos)) {
            dos.writeDicomFile(dicomObject);
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (org.dcm4che3.io.DicomInputStream dis = new org.dcm4che3.io.DicomInputStream(bais)) {
            return dis.readDataset(-1, -1);
        }
    }
}